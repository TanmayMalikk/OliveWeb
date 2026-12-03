// Web safe-app users: lists and decrypts documents authorized for the signed-in account.
import {
  collection,
  doc,
  getDoc,
  getDocFromServer,
  getDocs,
  onSnapshot,
  query,
  where,
  type DocumentData,
} from "firebase/firestore";
import { accountKeysetSession, firebase } from "./AccountService";
import {
  encryptChatMessage,
  messageDevice,
  type Conversation,
  register,
  unwrapRoomKeyBytes,
} from "./MessagingService";
import { importKey } from "./EncryptionService";
import { authorizeMessagingPeer } from "./FriendInviteService";
import {
  accountKeysetWrappers,
  type AccountWrappedKey,
} from "./AccountKeysetCrypto";
import type { Identity } from "../domain/DomainModels";

type StoredMedia = {
  owner_id?: unknown;
  object_key?: unknown;
  encrypted_metadata?: unknown;
  wrapped_keys?: unknown;
  device_wrapped_keys?: unknown;
  account_wrapped_keys?: unknown;
  allowed_users?: unknown;
  ciphertext_size?: unknown;
  ciphertext_sha256?: unknown;
  encryption_version?: unknown;
  created_at?: { toMillis?: () => number };
  evidence?: unknown;
};

export type BrowserDocument = {
  id: string;
  name: string;
  mimeType: string;
  ownerUid: string;
  createdAt: number;
  approved: boolean;
  approvalMessage: string;
  ciphertextSize: number;
  ciphertextSha256: string;
  key?: CryptoKey;
  evidence: boolean;
  tags?: string[];
  chatOnly?: boolean;
};

// Turns stored Base64 text back into bytes before a file is decrypted.
const fromBase64 = (value: string) =>
  Uint8Array.from(atob(value), (character) => character.charCodeAt(0));

// Turns binary data into Base64 without adding line breaks.
const toBase64 = (value: Uint8Array) =>
  btoa(Array.from(value, (byte) => String.fromCharCode(byte)).join(""));

// Adds the Android-readable OLVM header to a browser-encrypted file.
async function encryptMediaFile(file: File, rawKey: Uint8Array) {
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const body = new Uint8Array(
    await crypto.subtle.encrypt(
      { name: "AES-GCM", iv, tagLength: 128 },
      await importKey(rawKey),
      await file.arrayBuffer(),
    ),
  );
  const result = new Uint8Array(6 + iv.length + body.length);
  result.set([0x4f, 0x4c, 0x56, 0x4d, 1, iv.length]);
  result.set(iv, 6);
  result.set(body, 6 + iv.length);
  return result;
}

// Wraps the file key for the owner's registered RSA key using Android's version 2 OAEP settings.
async function wrapForPublicKey(
  rawKey: Uint8Array,
  publicKeyText: string,
  hash: "SHA-1" | "SHA-256",
) {
  const publicKey = await crypto.subtle.importKey(
    "spki",
    fromBase64(publicKeyText),
    { name: "RSA-OAEP", hash },
    false,
    ["encrypt"],
  );
  const keyBytes = rawKey.slice().buffer as ArrayBuffer;
  return toBase64(
    new Uint8Array(
      await crypto.subtle.encrypt({ name: "RSA-OAEP" }, publicKey, keyBytes),
    ),
  );
}

// Sends encrypted bytes to R2 using one short-lived ticket per upload part.
async function callProtectedMedia(name: string, payload: Record<string, unknown>) {
  const { auth, functions } = await firebase();
  const { httpsCallable } = await import("firebase/functions");
  try {
    return (await httpsCallable(functions, name)(payload))?.data;
  } catch (error) {
    const code = (error as { code?: unknown })?.code;
    if (code === "functions/unauthenticated" && auth?.currentUser) {
      throw new Error(
        "App Check verification failed (401). Confirm Firebase App Check is enabled for this domain and reload.",
      );
    }
    throw error;
  }
}

async function uploadCiphertext(
  jobId: string,
  ciphertext: Uint8Array,
  encryptedMetadata: string,
  wrappedKeys: Record<string, string>,
  deviceWrappedKeys: Record<string, string>,
  accountWrappedKeys: Record<string, AccountWrappedKey>,
  uid: string,
  report: (fraction: number) => void,
) {
  let mediaId = "";
  try {
    const created = (await callProtectedMedia("mediaCreateUpload", {
      jobId,
      ciphertextSize: ciphertext.byteLength,
      ciphertextSha256: await checksum(ciphertext),
      encryptedMetadata,
      wrappedKeys,
      deviceWrappedKeys,
      accountWrappedKeys,
      allowedUsers: [uid],
      encryptionVersion: 2,
    })) as {
      mediaId: string;
      mode: "SINGLE" | "MULTIPART";
      partSize: number;
    };
    mediaId = created.mediaId;
    const partSize =
      created.mode === "SINGLE" ? ciphertext.byteLength : created.partSize;
    const parts: { partNumber: number; etag: string }[] = [];
    const count = Math.ceil(ciphertext.byteLength / partSize);
    for (let index = 0; index < count; index++) {
      const partNumber = index + 1;
      const ticket = (await callProtectedMedia("mediaUploadPartTicket", {
        jobId,
        partNumber,
      })) as {
        url: string;
        headers?: Record<string, string>;
      };
      const start = index * partSize;
      let response: Response;
      try {
        response = await fetch(ticket.url, {
          method: "PUT",
          headers: ticket.headers,
          body: ciphertext.slice(
            start,
            Math.min(start + partSize, ciphertext.byteLength),
          ),
        });
      } catch (error) {
        const detail = error instanceof Error ? ` (${error.message})` : "";
        throw new Error(
          `The encrypted storage upload could not be reached${detail}. Check the R2 bucket CORS policy for this website origin, PUT requests, and the signed upload headers.`,
        );
      }
      if (!response.ok)
        throw new Error(`Encrypted upload failed (HTTP ${response.status}).`);
      if (created.mode === "MULTIPART") {
        const etag = response.headers.get("ETag");
        if (!etag)
          throw new Error(
            "Storage did not return the upload part receipt. Check the R2 CORS settings.",
          );
        parts.push({ partNumber, etag });
      }
      report((index + 1) / count);
    }
    await callProtectedMedia("mediaCompleteUpload", { jobId, parts });
    return mediaId;
  } catch (error) {
    if (mediaId)
      await callProtectedMedia("mediaAbortUpload", { jobId }).catch(() => undefined);
    throw error;
  }
}

// Encrypts and saves one phone-or-web file to the same account vault as Android uploads.
export async function uploadBrowserDocument(
  file: File,
  identity: Identity,
  report: (fraction: number) => void = () => undefined,
  options: { chatOnly?: boolean } = {},
) {
  if (!file.size || file.size > 248 * 1024 * 1024)
    throw new Error("Choose a file smaller than 248 MB.");
  await register(identity);

  const rawKey = crypto.getRandomValues(new Uint8Array(32));
  try {
    const ciphertext = await encryptMediaFile(file, rawKey);
    const metadata = new TextEncoder().encode(
      JSON.stringify({
        name: file.name.slice(0, 160) || "Document",
        mimeType: (file.type || "application/octet-stream").slice(0, 120),
        kind: file.type.startsWith("video/")
          ? "VIDEO"
          : file.type.startsWith("image/")
            ? "IMAGE"
            : file.type.startsWith("audio/") ? "AUDIO" : "DOCUMENT",
        ocrReview: options.chatOnly ? "NOT_APPLICABLE" : "NOT_RUN",
        ...(options.chatOnly ? { chatOnly: true } : {}),
      }),
    );
    const metadataIv = crypto.getRandomValues(new Uint8Array(12));
    const encryptedMetadata = toBase64(
      new Uint8Array([
        ...metadataIv,
        ...new Uint8Array(
          await crypto.subtle.encrypt(
            { name: "AES-GCM", iv: metadataIv },
            await importKey(rawKey),
            metadata,
          ),
        ),
      ]),
    );
    const keys = await wrapForDocumentRecipient(rawKey, identity);
    return await uploadCiphertext(
      crypto.randomUUID(),
      ciphertext,
      encryptedMetadata,
      { [identity.uid]: keys.accountKey },
      keys.deviceKeys,
      { [identity.uid]: keys.accountKeysetKey },
      identity.uid,
      report,
    );
  } finally {
    rawKey.fill(0);
  }
}

export interface EmergencyAdminRecipient {
  uid: string;
  accountKeyset?: {
    keyId: string;
    epoch: number;
    algorithm: string;
    publicKey: string;
  } | null;
  publicKey?: string;
  devices?: Array<{
    deviceId: string;
    publicKey: string;
    mgf1Digest?: string;
  }>;
}

// Encrypts and uploads an emergency report PDF wrapped for both the user and authorized administrators.
export async function uploadEmergencyReportPdf(
  file: File,
  identity: Identity,
  adminRecipients: EmergencyAdminRecipient[],
): Promise<{ mediaId: string; jobId: string }> {
  if (!file.size || file.size > 248 * 1024 * 1024) {
    throw new Error("Choose a file smaller than 248 MB.");
  }
  await register(identity);

  const rawKey = crypto.getRandomValues(new Uint8Array(32));
  try {
    const ciphertext = await encryptMediaFile(file, rawKey);
    const metadata = new TextEncoder().encode(
      JSON.stringify({
        name: file.name.slice(0, 160) || "emergency-report.pdf",
        mimeType: "application/pdf",
        kind: "DOCUMENT",
        ocrReview: "NOT_APPLICABLE",
      }),
    );
    const metadataIv = crypto.getRandomValues(new Uint8Array(12));
    const encryptedMetadata = toBase64(
      new Uint8Array([
        ...metadataIv,
        ...new Uint8Array(
          await crypto.subtle.encrypt(
            { name: "AES-GCM", iv: metadataIv },
            await importKey(rawKey),
            metadata,
          ),
        ),
      ]),
    );

    const ownerKeys = await wrapForDocumentRecipient(rawKey, identity);
    const wrappedKeys: Record<string, string> = { [identity.uid]: ownerKeys.accountKey };
    const deviceWrappedKeys: Record<string, string> = { ...ownerKeys.deviceKeys };
    const accountWrappedKeys: Record<string, AccountWrappedKey> = {
      [identity.uid]: ownerKeys.accountKeysetKey,
    };

    for (const recipient of adminRecipients) {
      if (!recipient?.uid || recipient.uid === identity.uid) continue;
      if (
        recipient.accountKeyset &&
        recipient.accountKeyset.algorithm === "RSA-OAEP-256" &&
        recipient.accountKeyset.epoch >= 1 &&
        recipient.accountKeyset.keyId &&
        recipient.accountKeyset.publicKey
      ) {
        try {
          accountWrappedKeys[recipient.uid] = await accountKeysetWrappers.wrap(
            recipient.uid,
            rawKey,
            {
              ownerUid: recipient.uid,
              keyId: recipient.accountKeyset.keyId,
              epoch: recipient.accountKeyset.epoch,
              algorithm: recipient.accountKeyset.algorithm,
              publicKey: recipient.accountKeyset.publicKey,
            },
          );
        } catch {
          // Ignore invalid admin account keyset wrapper.
        }
      }
      if (typeof recipient.publicKey === "string" && recipient.publicKey) {
        const primaryDevice = recipient.devices?.find((d) => d.publicKey === recipient.publicKey);
        const hash = primaryDevice?.mgf1Digest === "SHA-256" ? "SHA-256" : "SHA-1";
        try {
          wrappedKeys[recipient.uid] = await wrapForPublicKey(rawKey, recipient.publicKey, hash);
        } catch {
          // Ignore invalid admin primary key.
        }
      }
      for (const device of recipient.devices ?? []) {
        if (!device?.deviceId || !device?.publicKey) continue;
        const hash = device.mgf1Digest === "SHA-256" ? "SHA-256" : "SHA-1";
        try {
          deviceWrappedKeys[`${recipient.uid}--${device.deviceId}`] = await wrapForPublicKey(
            rawKey,
            device.publicKey,
            hash,
          );
        } catch {
          // Ignore invalid admin device key.
        }
      }
    }

    const jobId = crypto.randomUUID();
    const mediaId = await uploadCiphertext(
      jobId,
      ciphertext,
      encryptedMetadata,
      wrappedKeys,
      deviceWrappedKeys,
      accountWrappedKeys,
      identity.uid,
      () => undefined,
    );
    return { mediaId, jobId };
  } finally {
    rawKey.fill(0);
  }
}

async function wrapForDocumentRecipient(raw: Uint8Array, { uid, username }: { uid: string; username: string }) {
  await authorizeMessagingPeer(username);
  const { db } = await firebase();
  const directory = doc(db, "messageDirectory", username.toLowerCase());
  const [account, devices, accountKeyset] = await Promise.all([
    getDoc(directory),
    getDocs(collection(directory, "devices")),
    getDoc(doc(db, "accountKeyDirectories", uid)),
  ]);
  const publicKey = account.get("publicKey");
  if (account.get("uid") !== uid || typeof publicKey !== "string" || !publicKey) {
    throw new Error("The recipient's encryption identity is unavailable.");
  }
  const approvedDevices = devices.docs.map((device) => device.data()).filter((device) =>
    device.uid === uid && typeof device.publicKey === "string" && typeof device.deviceId === "string",
  );
  const deviceKeys = Object.fromEntries(await Promise.all(approvedDevices.map(async (device) => [
    `${uid}--${device.deviceId}`,
    await wrapForPublicKey(raw, device.publicKey, device.mgf1Digest === "SHA-256" ? "SHA-256" : "SHA-1"),
  ])));
  const accountDevice = approvedDevices.find((device) => device.publicKey === publicKey);
  const accountKey = await wrapForPublicKey(raw, publicKey, accountDevice?.mgf1Digest === "SHA-256" ? "SHA-256" : "SHA-1");
  if (accountKeyset.get("ownerUid") !== uid) {
    throw new Error("The recipient must enable encrypted account recovery before files can be shared.");
  }
  const keyId = accountKeyset.get("keyId");
  const epoch = accountKeyset.get("epoch");
  const algorithm = accountKeyset.get("algorithm");
  const accountPublicKey = accountKeyset.get("publicKey");
  if (typeof keyId !== "string" || !Number.isSafeInteger(epoch) || epoch < 1 ||
      algorithm !== "RSA-OAEP-256" || typeof accountPublicKey !== "string" || !accountPublicKey) {
    throw new Error("The recipient's account recovery key is invalid.");
  }
  const accountKeysetKey = await accountKeysetWrappers.wrap(uid, raw, {
    ownerUid: uid,
    keyId,
    epoch,
    algorithm,
    publicKey: accountPublicKey,
  });
  return { accountKey, deviceKeys, accountKeysetKey };
}

async function unwrapBrowserDocumentKey(uid: string, deviceId: string, value: StoredMedia) {
  const deviceKeys = value.device_wrapped_keys as Record<string, unknown> | undefined;
  const accountKeys = value.wrapped_keys as Record<string, unknown> | undefined;
  const candidates = new Set([deviceKeys?.[`${uid}--${deviceId}`], accountKeys?.[uid]]);
  for (const wrapped of candidates) {
    if (typeof wrapped !== "string" || !wrapped) continue;
    const raw = await unwrapRoomKeyBytes(uid, wrapped).catch(() => null);
    if (raw) return raw;
  }
  return null;
}

function accountWrappedKey(uid: string, value: StoredMedia): AccountWrappedKey | null {
  const wrapper = (value.account_wrapped_keys as Record<string, unknown> | undefined)?.[uid];
  return accountKeysetWrappers.parse(wrapper);
}

async function unwrapAccountDocumentKey(uid: string, value: StoredMedia) {
  const wrapper = accountWrappedKey(uid, value);
  return accountKeysetWrappers.unwrap(uid, wrapper, accountKeysetSession.current(uid));
}

async function resolveDocumentKey(identity: Identity, deviceId: string, value: StoredMedia) {
  const local = await unwrapBrowserDocumentKey(identity.uid, deviceId, value);
  if (local) return local;
  const recovered = await unwrapAccountDocumentKey(identity.uid, value);
  if (recovered) return recovered;
  throw new Error("The account does not have a usable document key.");
}

// Builds one idempotent chat delivery for an uploaded recording.
export async function prepareVoiceMessage(
  mediaId: string,
  conversation: Conversation,
  roomKey: CryptoKey,
) {
  return {
    mediaId,
    conversationId: conversation.id,
    messageId: crypto.randomUUID(),
    ciphertext: await encryptChatMessage(`SHARED_VOICE:${mediaId}`, roomKey),
    clientSentAt: Date.now(),
  };
}

export async function publishVoiceMessage(
  message: Awaited<ReturnType<typeof prepareVoiceMessage>>,
  identity: Identity,
) {
  const { db, functions } = await firebase();
  const [file, chat, device] = await Promise.all([
    getDocFromServer(doc(db, "files", message.mediaId)),
    getDocFromServer(doc(db, "conversations", message.conversationId)),
    messageDevice(identity.uid),
  ]);
  const value = file.data() as StoredMedia | undefined;
  const participants = chat.data() as Conversation | undefined;
  if (!value || value.owner_id !== identity.uid || !participants?.participantIds.includes(identity.uid)) {
    throw new Error("This voice message is no longer available to send.");
  }
  const recipientUids = participants.participantIds.filter((uid) => uid !== identity.uid);
  const raw = await resolveDocumentKey(identity, device.deviceId, value);
  try {
    const recipients = await Promise.all(recipientUids.map(async (uid) => ({
      uid,
      ...await wrapForDocumentRecipient(raw, { uid, username: participants.participantUsernames[uid] ?? "" }),
    })));
    const ownerKey = (value.wrapped_keys as Record<string, string>)[identity.uid];
    const wrappedKeys = Object.fromEntries([
      [identity.uid, ownerKey],
      ...recipients.map(({ uid, accountKey }) => [uid, accountKey]),
    ]);
    const deviceWrappedKeys = Object.assign({}, ...recipients.map(({ deviceKeys }) => deviceKeys));
    const ownerAccountWrapper = accountWrappedKey(identity.uid, value);
    const ownerAccountKeyset = ownerAccountWrapper ??
      (await wrapForDocumentRecipient(raw, identity)).accountKeysetKey;
    const accountWrappedKeys: Record<string, AccountWrappedKey> = Object.fromEntries([
      [identity.uid, ownerAccountKeyset],
      ...recipients.map(({ uid, accountKeysetKey }) => [uid, accountKeysetKey]),
    ]);
    const { httpsCallable } = await import("firebase/functions");
    await httpsCallable(functions, "mediaShareInChat")({
      ...message, recipientUids, wrappedKeys, deviceWrappedKeys, accountWrappedKeys,
    });
  } finally {
    raw.fill(0);
  }
}

export async function openVoiceMessage(mediaId: string, identity: Identity) {
  const { db } = await firebase();
  const row = await getDocFromServer(doc(db, "files", mediaId));
  if (!row.exists()) throw new Error("This voice message is unavailable.");
  const [recording] = await resolveBrowserDocuments(identity, [row]);
  if (!recording.mimeType.startsWith("audio/")) throw new Error("This recording could not be opened.");
  return openBrowserDocument(recording);
}

// Wrap an attached document for the selected plan readers using their published device keys.
export async function shareBrowserPlanDocument(
  mediaId: string,
  identity: Identity,
  recipients: { uid: string; username: string }[],
) {
  if (!recipients.length) return;
  const { db, functions } = await firebase();
  const row = await getDoc(doc(db, "files", mediaId));
  const value = row.data() as StoredMedia | undefined;
  if (!value || value.owner_id !== identity.uid) throw new Error("Only the document owner can share it.");
  const ownerKey = (value.wrapped_keys as Record<string, string>)?.[identity.uid];
  if (!ownerKey) throw new Error("Upload an encrypted copy before attaching this document.");
  const wrappedKeys: Record<string, string> = { [identity.uid]: ownerKey };
  const deviceWrappedKeys: Record<string, string> = {};
  const existingDevices = (value.device_wrapped_keys as Record<string, string>) ?? {};
  const device = await messageDevice(identity.uid);
  const raw = await resolveDocumentKey(identity, device.deviceId, value);
  try {
    const accountWrappedKeys: Record<string, AccountWrappedKey> = {};
    const ownerAccountWrapper = accountWrappedKey(identity.uid, value);
    accountWrappedKeys[identity.uid] = ownerAccountWrapper ??
      (await wrapForDocumentRecipient(raw, identity)).accountKeysetKey;
    const results = await Promise.allSettled(recipients.map(async (recipient) => ({
      recipient, keys: await wrapForDocumentRecipient(raw, recipient),
    })));
    for (const result of results) {
      if (result.status !== "fulfilled") continue;
      const { recipient, keys } = result.value;
      if ((value.allowed_users as string[])?.includes(recipient.uid) &&
          Object.keys(keys.deviceKeys).every((key) => existingDevices[key])) continue;
      wrappedKeys[recipient.uid] = keys.accountKey;
      Object.assign(deviceWrappedKeys, keys.deviceKeys);
      accountWrappedKeys[recipient.uid] = keys.accountKeysetKey;
    }
    if (Object.keys(wrappedKeys).length > 1) {
      const { httpsCallable } = await import("firebase/functions");
      await httpsCallable(functions, "mediaUpdateAccess")({
        mediaId, wrappedKeys, deviceWrappedKeys, accountWrappedKeys, forPlan: true,
      });
    }
    if (results.some((result) => result.status === "rejected")) {
      throw new Error("A plan recipient must sign in on their device before they can open the attachment.");
    }
  } finally {
    raw.fill(0);
  }
}

export async function observeDocumentRecipientDevices(
  recipients: { username: string }[],
  onChange: () => void,
) {
  const { db } = await firebase();
  const listeners = recipients.map(({ username }) =>
    onSnapshot(collection(db, "messageDirectory", username, "devices"), () => onChange(), () => undefined),
  );
  return () => listeners.forEach((stop) => stop());
}

// Returns a lowercase SHA-256 checksum for the encrypted file.
async function checksum(bytes: Uint8Array) {
  const input = bytes.slice().buffer as ArrayBuffer;
  return [...new Uint8Array(await crypto.subtle.digest("SHA-256", input))]
    .map((byte) => byte.toString(16).padStart(2, "0"))
    .join("");
}

// Decrypts the file name, type, and other private document details.
async function decryptMetadata(value: string, key: CryptoKey) {
  const payload = fromBase64(value);
  if (payload.length < 29)
    throw new Error("Encrypted document metadata is invalid.");
  const plain = await crypto.subtle.decrypt(
    { name: "AES-GCM", iv: payload.slice(0, 12), tagLength: 128 },
    key,
    payload.slice(12),
  );
  return JSON.parse(new TextDecoder().decode(plain)) as {
    name?: unknown;
    mimeType?: unknown;
    tags?: unknown;
    chatOnly?: unknown;
  };
}

// Excludes chat-only uploads (such as voice messages) from Document Storage lists while preserving direct chat playback.
function isChatOnlyMedia(
  document: Pick<BrowserDocument, "chatOnly" | "name" | "mimeType">,
): boolean {
  if (document.chatOnly === true) return true;
  const mimeType = document.mimeType.split(";", 1)[0].trim().toLowerCase();
  const name = document.name.trim().toLowerCase();
  return (
    mimeType.startsWith("audio/") &&
    (name === "voice message" || name.startsWith("voice message."))
  );
}

// Lists documents this signed-in account is allowed to open.
export async function listBrowserDocuments(
  identity: Identity,
): Promise<BrowserDocument[]> {
  const { db } = await firebase();
  const snapshot = await getDocs(
    query(
      collection(db, "files"),
      where("allowed_users", "array-contains", identity.uid),
    ),
  );
  return (await resolveBrowserDocuments(identity, snapshot.docs)).filter(
    (document) => !isChatOnlyMedia(document),
  );
}

// Web safe-app documents: keeps phone and browser uploads visible as soon as Firestore records them.
export async function observeBrowserDocuments(
  identity: Identity,
  onUpdate: (documents: BrowserDocument[]) => void,
  onError: (error: Error) => void,
) {
  void register(identity).catch(() => undefined);
  const { db } = await firebase();
  const documentsQuery = query(
    collection(db, "files"),
    where("allowed_users", "array-contains", identity.uid),
  );
  let revision = 0;
  const unsubscribe = onSnapshot(
    documentsQuery,
    (snapshot) => {
      const current = ++revision;
      void resolveBrowserDocuments(identity, snapshot.docs)
        .then((documents) => {
          if (current === revision) {
            onUpdate(documents.filter((document) => !isChatOnlyMedia(document)));
          }
        })
        .catch((error) => {
          if (current === revision) onError(error instanceof Error ? error : new Error(String(error)));
        });
    },
    onError,
  );
  return () => {
    revision++;
    unsubscribe();
  };
}

async function resolveBrowserDocuments(
  identity: Identity,
  rows: Array<{ id: string; data: () => DocumentData }>,
): Promise<BrowserDocument[]> {
  const device = await messageDevice(identity.uid);
  return Promise.all(
    rows.map(async (row) => {
      const value = row.data() as StoredMedia;
      const encryptedMetadata = value.encrypted_metadata;
      const encryptedStorage = typeof value.object_key === "string" && Boolean(value.object_key);
      let key: CryptoKey | undefined;
      let name = "Encrypted document";
      let mimeType = "application/octet-stream";
      let tags: string[] = [];
      let chatOnly = false;
      // New uploads keep their private details in one encrypted metadata value.
      if (encryptedStorage && typeof encryptedMetadata === "string") {
        try {
          const raw = await resolveDocumentKey(identity, device.deviceId, value);
          try {
            key = await importKey(raw);
          } finally {
            raw.fill(0);
          }
          const metadata = await decryptMetadata(encryptedMetadata, key);
          if (typeof metadata.name === "string" && metadata.name.trim())
            name = metadata.name;
          if (typeof metadata.mimeType === "string" && metadata.mimeType.trim())
            mimeType = metadata.mimeType;
          if (Array.isArray(metadata.tags))
            tags = metadata.tags.filter((tag): tag is string => typeof tag === "string");
          if (metadata.chatOnly === true) chatOnly = true;
        } catch {
          key = undefined;
        }
      }
      return {
        id: row.id,
        name,
        mimeType,
        ownerUid: typeof value.owner_id === "string" ? value.owner_id : "",
        createdAt: value.created_at?.toMillis?.() ?? 0,
        approved: Boolean(key),
        approvalMessage: key
          ? ""
          : encryptedStorage
            ? accountWrappedKey(identity.uid, value)
              ? "Unlock account recovery on this browser, then refresh."
              : "The owner needs to open Documents once on a device that can already open this older file."
            : "This older file uses Android-only storage. Open it on Android and upload a new copy to use it on the web.",
        ciphertextSize:
          typeof value.ciphertext_size === "number" ? value.ciphertext_size : 0,
        ciphertextSha256:
          typeof value.ciphertext_sha256 === "string"
            ? value.ciphertext_sha256
            : "",
        key,
        evidence: value.evidence === true,
        tags,
        chatOnly,
      };
    }),
  ).then((rows) => rows.sort((a, b) => b.createdAt - a.createdAt));
}

// Documents: loads a single authorized document (such as an emergency report PDF) directly by ID.
export async function loadBrowserDocumentById(
  identity: Identity,
  mediaId: string,
): Promise<BrowserDocument> {
  const cleanId = mediaId.trim();
  if (!cleanId) throw new Error("Emergency report file was not found.");
  await register(identity);
  const { db } = await firebase();
  const snapshot = await getDocFromServer(doc(db, "files", cleanId));
  if (!snapshot.exists()) throw new Error("Emergency report file was not found.");
  const [resolved] = await resolveBrowserDocuments(identity, [snapshot]);
  return resolved;
}

// Documents: saves the Evidence toggle for the owner without opening the encrypted file.
export async function setBrowserDocumentEvidence(mediaId: string, evidence: boolean) {
  await callProtectedMedia("mediaUpdateEvidence", { mediaId, evidence });
}

// Formats a checksum as lowercase hexadecimal for integrity checks.
function hexadecimal(bytes: Uint8Array) {
  return [...bytes]
    .map((value) => value.toString(16).padStart(2, "0"))
    .join("");
}

/** Downloads ciphertext directly from R2, verifies it, and decrypts only inside this browser. */
export async function openBrowserDocument(document: BrowserDocument) {
  if (!document.key) throw new Error(document.approvalMessage);
  const ticket = (await callProtectedMedia("mediaDownloadTicket", {
    mediaId: document.id,
  })) as {
    url?: unknown;
    headers?: unknown;
  };
  if (typeof ticket.url !== "string" || !ticket.url.startsWith("https://"))
    throw new Error("The encrypted download ticket is invalid.");
  const response = await fetch(ticket.url, {
    headers: ticket.headers as HeadersInit | undefined,
  }).catch(() => {
    throw new Error("The browser could not reach encrypted storage. Check your connection and the website's storage access settings.");
  });
  if (!response.ok)
    throw new Error(`Cloud download failed (${response.status}).`);
  const encrypted = new Uint8Array(await response.arrayBuffer());
  if (encrypted.length !== document.ciphertextSize)
    throw new Error("The encrypted file size does not match.");
  const digest = new Uint8Array(
    await crypto.subtle.digest("SHA-256", encrypted),
  );
  if (hexadecimal(digest) !== document.ciphertextSha256)
    throw new Error("The encrypted file failed its integrity check.");
  if (
    new TextDecoder().decode(encrypted.slice(0, 4)) !== "OLVM" ||
    encrypted[4] !== 1
  )
    throw new Error("This encrypted file format is not supported.");
  const ivLength = encrypted[5];
  if (ivLength !== 12 || encrypted.length <= 6 + ivLength + 16)
    throw new Error("The encrypted file header is invalid.");
  const plain = await crypto.subtle.decrypt(
    { name: "AES-GCM", iv: encrypted.slice(6, 6 + ivLength), tagLength: 128 },
    document.key,
    encrypted.slice(6 + ivLength),
  );
  const mimeType = document.mimeType.toLowerCase().split(";", 1)[0].trim();
  // Frame only a PDF with a matching header. Text is displayed as text in the private viewer.
  if (mimeType === "application/pdf" &&
      new TextDecoder().decode(plain.slice(0, 5)) !== "%PDF-") {
    throw new Error("The decrypted file is missing its PDF header.");
  }
  return URL.createObjectURL(new Blob([plain], { type: mimeType }));
}
