import { describe, expect, it, vi } from "vitest";
import { changePasswordWithRecovery, RECOVERY_PENDING_MESSAGE, PASSWORD_UPDATE_UNCERTAIN_MESSAGE } from "./PasswordChangeCoordinator";

function fixture() {
  const order: string[] = [];
  const commit = vi.fn(async () => { order.push("commit"); });
  const abort = vi.fn(async () => { order.push("abort"); });
  const prepare = vi.fn(async () => { order.push("prepare"); return { commit, abort }; });
  const changeSignInPassword = vi.fn(async () => { order.push("firebase"); });
  const saveLocalPassword = vi.fn(async () => { order.push("cache"); });
  return { order, commit, abort, prepare, changeSignInPassword, saveLocalPassword };
}

describe("single account password synchronization", () => {
  it("stages recovery before touching Firebase and reports success only after finalization", async () => {
    const f = fixture();
    await changePasswordWithRecovery(f);
    expect(f.order).toEqual(["prepare", "firebase", "commit", "cache"]);
  });

  it("leaves the sign-in password untouched if recovery cannot be prepared", async () => {
    const f = fixture();
    f.prepare.mockRejectedValue(new Error("Recovery unavailable"));
    await expect(changePasswordWithRecovery(f)).rejects.toThrow("Recovery unavailable");
    expect(f.changeSignInPassword).not.toHaveBeenCalled();
  });

  it("discards the stage on a definitive Firebase rejection", async () => {
    const f = fixture();
    f.changeSignInPassword.mockRejectedValue(Object.assign(new Error("Rejected"), { code: "auth/weak-password" }));
    await expect(changePasswordWithRecovery(f)).rejects.toThrow("Rejected");
    expect(f.abort).toHaveBeenCalledOnce();
    expect(f.commit).not.toHaveBeenCalled();
  });

  it("retains recovery for either password after an ambiguous Firebase transport failure", async () => {
    const f = fixture();
    f.changeSignInPassword.mockRejectedValue(Object.assign(new Error("Disconnected"), { code: "auth/network-request-failed" }));
    await expect(changePasswordWithRecovery(f)).rejects.toThrow(PASSWORD_UPDATE_UNCERTAIN_MESSAGE);
    expect(f.abort).not.toHaveBeenCalled();
    expect(f.commit).not.toHaveBeenCalled();
  });

  it("retries a lost finalization response without changing Firebase again", async () => {
    const f = fixture();
    f.commit.mockRejectedValueOnce(new Error("Lost response"));
    await changePasswordWithRecovery(f);
    expect(f.commit).toHaveBeenCalledTimes(2);
    expect(f.changeSignInPassword).toHaveBeenCalledOnce();
  });

  it("preserves the new local credential and clearly reports pending recovery after both retries fail", async () => {
    const f = fixture();
    f.commit.mockRejectedValue(new Error("Offline"));
    await expect(changePasswordWithRecovery(f)).rejects.toThrow(RECOVERY_PENDING_MESSAGE);
    expect(f.saveLocalPassword).toHaveBeenCalledOnce();
    expect(f.abort).not.toHaveBeenCalled();
  });

  it("does not imply the old password still works when refreshing the local cache fails", async () => {
    const f = fixture();
    f.saveLocalPassword.mockRejectedValue(new Error("Storage full"));
    await expect(changePasswordWithRecovery(f)).rejects.toThrow("account password changed");
    expect(f.commit).toHaveBeenCalledOnce();
  });
});
