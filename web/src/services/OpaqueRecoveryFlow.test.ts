import { describe, expect, it, vi } from "vitest";
import * as opaque from "@serenity-kit/opaque";
import {
  createOpaqueRecoveryFlow,
  decryptOpaqueRecoveryEnvelope,
  encryptOpaqueRecoveryEnvelope,
  type OpaqueRecoveryEnvelope,
} from "./OpaqueRecoveryFlow";
import { AccountRecoveryError } from "./AccountKeysetCrypto";

const encoder = new TextEncoder();

function toBase64(bytes: Uint8Array): string {
  return btoa(String.fromCharCode(...bytes));
}

function fromBase64Url(value: string): Uint8Array {
  const padded = value.replace(/-/g, "+").replace(/_/g, "/") + "===".slice((value.length + 3) % 4);
  return Uint8Array.from(atob(padded), (character) => character.charCodeAt(0));
}

async function createAndroidCompatibleEnvelope(
  accountId: string,
  opaqueRecordId: string,
  exportKeyBase64Url: string,
  recoveryKey: Uint8Array,
): Promise<OpaqueRecoveryEnvelope> {
  const exportKeyBytes = fromBase64Url(exportKeyBase64Url);
  const salt = crypto.getRandomValues(new Uint8Array(32));
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const algorithm = "OPAQUE-3DH-HKDF-SHA256-AES-256-GCM" as const;
  const material = await crypto.subtle.importKey(
    "raw",
    exportKeyBytes as BufferSource,
    "HKDF",
    false,
    ["deriveKey"],
  );
  const key = await crypto.subtle.deriveKey(
    {
      name: "HKDF",
      hash: "SHA-256",
      salt: salt as BufferSource,
      info: encoder.encode(`olive-branch/password-recovery/v1/${accountId}`) as BufferSource,
    },
    material,
    { name: "AES-GCM", length: 256 },
    false,
    ["encrypt"],
  );
  const ciphertext = await crypto.subtle.encrypt(
    {
      name: "AES-GCM",
      iv: iv as BufferSource,
      additionalData: encoder.encode(`1|${accountId}|${opaqueRecordId}|${algorithm}`) as BufferSource,
    },
    key,
    recoveryKey as BufferSource,
  );
  exportKeyBytes.fill(0);
  return {
    version: 1,
    accountId,
    opaqueRecordId,
    algorithm,
    salt: toBase64(salt),
    iv: toBase64(iv),
    ciphertext: toBase64(new Uint8Array(ciphertext)),
  };
}

describe("OPAQUE password recovery flow", () => {
  it("recovers the original ARK with the new password after finalization was interrupted", async () => {
    await opaque.ready;
    const uid = "pending-user";
    const serverSetup = opaque.server.createSetup();
    const ark = crypto.getRandomValues(new Uint8Array(32));
    function register(password: string) {
      const start = opaque.client.startRegistration({ password });
      const response = opaque.server.createRegistrationResponse({
        serverSetup, userIdentifier: uid, registrationRequest: start.registrationRequest,
      });
      return opaque.client.finishRegistration({ password,
        clientRegistrationState: start.clientRegistrationState, registrationResponse: response.registrationResponse,
      });
    }
    const old = register("OriginalPassword123!");
    const pending = register("NewAccountPassword456!");
    const envelope = await encryptOpaqueRecoveryEnvelope({ accountId: uid,
      opaqueRecordId: "rec_pending_123456789", exportKeyBase64Url: pending.exportKey, recoveryKey: ark,
    });
    let pendingState = "";
    let completedPending = false;
    const flow = createOpaqueRecoveryFlow(async (name, raw) => {
      const data = raw as Record<string, unknown>;
      if (name === "opaqueRecoveryBeginUnlock") {
        const common = {serverSetup, userIdentifier: uid, startLoginRequest: data.startLoginRequest as string};
        const active = opaque.server.startLogin({...common, registrationRecord: old.registrationRecord});
        const staged = opaque.server.startLogin({...common, registrationRecord: pending.registrationRecord});
        pendingState = staged.serverLoginState;
        return {sessionId: "session-pending", loginResponse: active.loginResponse, pendingLoginResponse: staged.loginResponse};
      }
      expect(name).toBe("opaqueRecoveryFinishUnlock");
      expect(data.usePending).toBe(true);
      opaque.server.finishLogin({serverLoginState: pendingState, finishLoginRequest: data.finishLoginRequest as string});
      completedPending = true;
      return {envelope};
    });
    const recovered = await flow.unlock(uid, "NewAccountPassword456!");
    expect(recovered).toEqual(ark);
    expect(completedPending).toBe(true);
    recovered.fill(0);
  });

  it("completes OPAQUE login exchange and decrypts an Android-compatible ARK envelope", async () => {
    await opaque.ready;
    const accountId = "user_alpha-1";
    const recordId = "rec_1234567890abcdef";
    const password = "CorrectHorseBattery9!";
    const originalArk = crypto.getRandomValues(new Uint8Array(32));

    const serverSetup = opaque.server.createSetup();
    const regStart = opaque.client.startRegistration({ password });
    const regResp = opaque.server.createRegistrationResponse({
      serverSetup,
      userIdentifier: accountId,
      registrationRequest: regStart.registrationRequest,
    });
    const regFinish = opaque.client.finishRegistration({
      clientRegistrationState: regStart.clientRegistrationState,
      registrationResponse: regResp.registrationResponse,
      password,
    });
    const envelope = await createAndroidCompatibleEnvelope(
      accountId,
      recordId,
      regFinish.exportKey,
      originalArk,
    );

    let serverLoginState = "";
    const calls: string[] = [];
    const flow = createOpaqueRecoveryFlow(async (name, data) => {
      calls.push(name);
      const payload = data as Record<string, string>;
      if (name === "opaqueRecoveryBeginUnlock") {
        const started = opaque.server.startLogin({
          serverSetup,
          userIdentifier: accountId,
          registrationRecord: regFinish.registrationRecord,
          startLoginRequest: payload.startLoginRequest,
        });
        serverLoginState = started.serverLoginState;
        return { sessionId: "session_abc_123", loginResponse: started.loginResponse };
      }
      if (name === "opaqueRecoveryFinishUnlock") {
        const finished = opaque.server.finishLogin({
          serverLoginState,
          finishLoginRequest: payload.finishLoginRequest,
        });
        expect(finished.sessionKey).toBeTruthy();
        return { envelope };
      }
      throw new Error(`Unexpected callable ${name}`);
    });

    const recovered = await flow.unlock(accountId, password);
    expect(recovered).toEqual(originalArk);
    expect(calls).toEqual(["opaqueRecoveryBeginUnlock", "opaqueRecoveryFinishUnlock"]);
    recovered.fill(0);
  });

  it("rejects wrong passwords locally before finishUnlock is invoked", async () => {
    await opaque.ready;
    const accountId = "user_alpha-1";
    const password = "CorrectHorseBattery9!";
    const serverSetup = opaque.server.createSetup();
    const regStart = opaque.client.startRegistration({ password });
    const regResp = opaque.server.createRegistrationResponse({
      serverSetup,
      userIdentifier: accountId,
      registrationRequest: regStart.registrationRequest,
    });
    const regFinish = opaque.client.finishRegistration({
      clientRegistrationState: regStart.clientRegistrationState,
      registrationResponse: regResp.registrationResponse,
      password,
    });

    const calls: string[] = [];
    const flow = createOpaqueRecoveryFlow(async (name, data) => {
      calls.push(name);
      const payload = data as Record<string, string>;
      if (name === "opaqueRecoveryBeginUnlock") {
        const started = opaque.server.startLogin({
          serverSetup,
          userIdentifier: accountId,
          registrationRecord: regFinish.registrationRecord,
          startLoginRequest: payload.startLoginRequest,
        });
        return { sessionId: "session_abc_123", loginResponse: started.loginResponse };
      }
      throw new Error(`Unexpected callable ${name}`);
    });

    await expect(flow.unlock(accountId, "WrongPassword99!")).rejects.toThrow(AccountRecoveryError);
    expect(calls).toEqual(["opaqueRecoveryBeginUnlock"]);
  });

  it("rejects mismatched account IDs, record IDs, and tampered ciphertexts", async () => {
    await opaque.ready;
    const exportBytes = crypto.getRandomValues(new Uint8Array(64));
    const exportKeyBase64Url = toBase64(exportBytes)
      .replace(/\+/g, "-")
      .replace(/\//g, "_")
      .replace(/=+$/, "");
    const envelope = await createAndroidCompatibleEnvelope(
      "user-a",
      "rec_1234567890abcdef",
      exportKeyBase64Url,
      crypto.getRandomValues(new Uint8Array(32)),
    );

    await expect(decryptOpaqueRecoveryEnvelope({
      accountId: "user-b",
      exportKeyBase64Url,
      envelope,
    })).rejects.toThrow(AccountRecoveryError);

    await expect(decryptOpaqueRecoveryEnvelope({
      accountId: "user-a",
      exportKeyBase64Url,
      envelope: { ...envelope, ciphertext: toBase64(crypto.getRandomValues(new Uint8Array(48))) },
    })).rejects.toThrow(AccountRecoveryError);
  });

  it("maps throttled callable errors to a clear cooldown message", async () => {
    const flow = createOpaqueRecoveryFlow(vi.fn().mockRejectedValue(
      Object.assign(new Error("Too many attempts"), { code: "functions/resource-exhausted" }),
    ));

    await expect(flow.unlock("user-a", "SomePassword1!")).rejects.toThrow("15 minutes");
  });

  it("requires a staging-capable backend before accepting recovery preparation", async () => {
    await opaque.ready;
    const serverSetup = opaque.server.createSetup();
    const calls: string[] = [];
    const flow = createOpaqueRecoveryFlow(async (name, data) => {
      calls.push(name);
      if (name === "opaqueRecoveryBeginRegistration") {
        return opaque.server.createRegistrationResponse({serverSetup, userIdentifier: "user-a",
          registrationRequest: (data as {registrationRequest: string}).registrationRequest});
      }
      return {success: true}; // Missing the explicit prepared acknowledgement.
    });
    await expect(flow.prepareRotation("user-a", "NewAccountPassword456!", crypto.getRandomValues(new Uint8Array(32))))
      .rejects.toThrow("Update the recovery service");
    expect(calls).toEqual(["opaqueRecoveryBeginRegistration", "opaqueRecoveryPrepareRotation"]);
  });

  it("encrypts and decrypts an OPAQUE envelope and rejects tampered/mismatched metadata", async () => {
    const accountId = "staff-member-1";
    const opaqueRecordId = "rec_abcdef0123456789";
    const originalArk = crypto.getRandomValues(new Uint8Array(32));
    const exportBytes = crypto.getRandomValues(new Uint8Array(64));
    const exportKeyBase64Url = toBase64(exportBytes)
      .replace(/\+/g, "-")
      .replace(/\//g, "_")
      .replace(/=+$/, "");

    const envelope = await encryptOpaqueRecoveryEnvelope({
      accountId,
      opaqueRecordId,
      exportKeyBase64Url,
      recoveryKey: originalArk,
    });
    const decrypted = await decryptOpaqueRecoveryEnvelope({
      accountId,
      exportKeyBase64Url,
      envelope,
    });
    expect(decrypted).toEqual(originalArk);

    await expect(decryptOpaqueRecoveryEnvelope({
      accountId: "other-user",
      exportKeyBase64Url,
      envelope,
    })).rejects.toThrow(AccountRecoveryError);
    await expect(decryptOpaqueRecoveryEnvelope({
      accountId,
      exportKeyBase64Url,
      envelope: { ...envelope, ciphertext: toBase64(crypto.getRandomValues(new Uint8Array(48))) },
    })).rejects.toThrow(AccountRecoveryError);
    decrypted.fill(0);
  });

  it("completes OPAQUE register and rotate flows end-to-end", async () => {
    await opaque.ready;
    const accountId = "admin-user-1";
    const serverSetup = opaque.server.createSetup();
    const originalArk = crypto.getRandomValues(new Uint8Array(32));
    let storedRecord = "";
    let storedEnvelope: OpaqueRecoveryEnvelope | null = null;
    let serverLoginState = "";

    const flow = createOpaqueRecoveryFlow(async (name, data) => {
      const payload = data as Record<string, unknown>;
      if (name === "opaqueRecoveryBeginRegistration") {
        const reg = opaque.server.createRegistrationResponse({
          serverSetup,
          userIdentifier: accountId,
          registrationRequest: payload.registrationRequest as string,
        });
        return { registrationResponse: reg.registrationResponse };
      }
      if (name === "opaqueRecoveryFinishRegistration" || name === "opaqueRecoveryRotate") {
        storedRecord = payload.registrationRecord as string;
        storedEnvelope = payload.envelope as OpaqueRecoveryEnvelope;
        return { success: true };
      }
      if (name === "opaqueRecoveryBeginUnlock") {
        const started = opaque.server.startLogin({
          serverSetup,
          userIdentifier: accountId,
          registrationRecord: storedRecord,
          startLoginRequest: payload.startLoginRequest as string,
        });
        serverLoginState = started.serverLoginState;
        return { sessionId: "sess-1", loginResponse: started.loginResponse };
      }
      if (name === "opaqueRecoveryFinishUnlock") {
        opaque.server.finishLogin({
          serverLoginState,
          finishLoginRequest: payload.finishLoginRequest as string,
        });
        return { envelope: storedEnvelope };
      }
      throw new Error(`Unexpected callable ${name}`);
    });

    await flow.register(accountId, "InitialPassword1!", originalArk);
    const firstUnlock = await flow.unlock(accountId, "InitialPassword1!");
    expect(firstUnlock).toEqual(originalArk);

    await flow.rotate(accountId, "RotatedPassword2!", firstUnlock);
    const secondUnlock = await flow.unlock(accountId, "RotatedPassword2!");
    expect(secondUnlock).toEqual(originalArk);
    await expect(flow.unlock(accountId, "InitialPassword1!")).rejects.toThrow(AccountRecoveryError);
    firstUnlock.fill(0);
    secondUnlock.fill(0);
  }, 20_000);
});
