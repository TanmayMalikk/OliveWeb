// @vitest-environment happy-dom
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import {
  clearDocumentPreviewCache,
  getCachedDocumentPreview,
  loadDocumentPreview,
  loadDocumentPreviewById,
} from "./DocumentPreviewCache";
import type { BrowserDocument } from "./MediaService";

const media = vi.hoisted(() => ({ loadById: vi.fn(), open: vi.fn() }));
vi.mock("./MediaService", () => ({
  loadBrowserDocumentById: media.loadById,
  openBrowserDocument: media.open,
}));

const owner = { uid: "preview-owner", username: "preview_owner", role: "USER" as const };
const other = { uid: "preview-other", username: "preview_other", role: "USER" as const };

function pdf(id: string): BrowserDocument {
  return {
    id,
    ownerUid: owner.uid,
    name: `${id}.pdf`,
    mimeType: "application/pdf",
    ciphertextSize: 120,
    ciphertextSha256: "a".repeat(64),
    createdAt: 1000,
    evidence: false,
    approved: true,
    approvalMessage: "",
    key: {} as CryptoKey,
  };
}

function deferred<T>() {
  let resolve!: (value: T) => void;
  let reject!: (failure: Error) => void;
  const promise = new Promise<T>((resolvePromise, rejectPromise) => {
    resolve = resolvePromise;
    reject = rejectPromise;
  });
  return { promise, resolve, reject };
}

describe("document preview isolation", () => {
  beforeEach(() => {
    vi.resetAllMocks();
    vi.spyOn(URL, "revokeObjectURL").mockImplementation(() => {});
  });

  afterEach(() => {
    clearDocumentPreviewCache();
    vi.restoreAllMocks();
  });

  it("retains only 48 previews and revokes evicted object URLs", async () => {
    media.open.mockImplementation(async ({ id }: BrowserDocument) => `blob:${id}`);
    for (let index = 0; index < 49; index++) {
      await loadDocumentPreview(owner, pdf(`entry-${index}`));
    }
    expect(getCachedDocumentPreview(owner.uid, "entry-0")).toBeUndefined();
    expect(getCachedDocumentPreview(owner.uid, "entry-1")?.url).toBe("blob:entry-1");
    expect(getCachedDocumentPreview(owner.uid, "entry-48")?.url).toBe("blob:entry-48");
    expect(URL.revokeObjectURL).toHaveBeenCalledExactlyOnceWith("blob:entry-0");

    clearDocumentPreviewCache();
    expect(URL.revokeObjectURL).toHaveBeenCalledTimes(49);
    expect(getCachedDocumentPreview(owner.uid, "entry-48")).toBeUndefined();
  });

  it("coalesces simultaneous requests for one account but keeps accounts separate", async () => {
    const first = deferred<BrowserDocument>();
    media.loadById.mockImplementationOnce(() => first.promise).mockResolvedValueOnce(pdf("shared"));
    media.open.mockResolvedValueOnce("blob:other").mockResolvedValueOnce("blob:owner");

    const ownerRequest = loadDocumentPreviewById(owner, "shared");
    const repeatedRequest = loadDocumentPreviewById(owner, "shared");
    const otherPreview = await loadDocumentPreviewById(other, "shared");
    first.resolve(pdf("shared"));
    const ownerPreview = await ownerRequest;

    expect(await repeatedRequest).toBe(ownerPreview);
    expect(ownerPreview?.url).toBe("blob:owner");
    expect(otherPreview?.url).toBe("blob:other");
    expect(media.loadById.mock.calls).toEqual([[owner, "shared"], [other, "shared"]]);
  });

  it("discards stale metadata and revokes decrypted previews after locking", async () => {
    const metadata = deferred<BrowserDocument>();
    const content = deferred<string>();
    media.loadById.mockReturnValueOnce(metadata.promise);
    media.open.mockReturnValueOnce(content.promise);
    const lookup = loadDocumentPreviewById(owner, "metadata");
    const opened = loadDocumentPreview(owner, pdf("decrypted"));

    expect(media.open).toHaveBeenCalledTimes(1);
    clearDocumentPreviewCache();
    metadata.resolve(pdf("metadata"));
    content.resolve("blob:decrypted");

    expect(await lookup).toBeNull();
    expect(await opened).toBeNull();
    expect(media.open).toHaveBeenCalledTimes(1);
    expect(URL.revokeObjectURL).toHaveBeenCalledExactlyOnceWith("blob:decrypted");
    expect(getCachedDocumentPreview(owner.uid, "decrypted")).toBeUndefined();
  });

  it("caps a text preview and releases its temporary URL even if reading fails", async () => {
    const fetchText = vi.spyOn(globalThis, "fetch")
      .mockResolvedValueOnce(new Response("a".repeat(600)))
      .mockRejectedValueOnce(new Error("Unreadable blob"));
    try {
      media.open.mockResolvedValueOnce("blob:long").mockResolvedValueOnce("blob:broken");
      const note = (id: string) => ({ ...pdf(id), name: `${id}.txt`, mimeType: "application/octet-stream" });
      expect((await loadDocumentPreview(owner, note("long")))?.text).toHaveLength(480);
      expect(await loadDocumentPreview(owner, note("broken"))).toBeNull();
      expect(getCachedDocumentPreview(owner.uid, "broken")).toBeUndefined();
      expect(vi.mocked(URL.revokeObjectURL).mock.calls).toEqual([["blob:long"], ["blob:broken"]]);
    } finally {
      fetchText.mockRestore();
    }
  });

  it("queues the fourth request and resumes it when a download fails", async () => {
    const downloads = Array.from({ length: 4 }, () => deferred<string>());
    downloads.forEach(({ promise }) => media.open.mockReturnValueOnce(promise));
    const previews = downloads.map((_, index) => loadDocumentPreview(owner, pdf(`queued-${index}`)));
    expect(media.open).toHaveBeenCalledTimes(3);

    downloads[0].reject(new Error("Download unavailable"));
    expect(await previews[0]).toBeNull();
    expect(media.open).toHaveBeenNthCalledWith(4, expect.objectContaining({ id: "queued-3" }));

    downloads.slice(1).forEach((download, index) => download.resolve(`blob:queued-${index + 1}`));
    await expect(Promise.all(previews.slice(1))).resolves.toMatchObject([
      { url: "blob:queued-1" }, { url: "blob:queued-2" }, { url: "blob:queued-3" },
    ]);
  });
});

it("removes the decrypted video URL if a browser cannot decode a preview frame", async () => {
  const video = document.createElement("video");
  const createVideo = vi.spyOn(document, "createElement").mockReturnValueOnce(video);
  const releaseUrl = vi.spyOn(URL, "revokeObjectURL").mockImplementation(() => {});
  const unload = vi.spyOn(video, "load").mockImplementation(() => {});
  try {
    media.open.mockResolvedValueOnce("blob:video-preview");
    const preview = loadDocumentPreview(owner, { ...pdf("video"), name: "video.mp4", mimeType: "video/mp4" });
    await vi.waitFor(() => expect(video.src).toBe("blob:video-preview"));
    video.dispatchEvent(new Event("error"));
    await expect(preview).resolves.toEqual({
      kind: "video",
      document: expect.objectContaining({ id: "video" }),
      url: undefined,
    });
    expect(releaseUrl).toHaveBeenCalledExactlyOnceWith("blob:video-preview");
    expect(video.hasAttribute("src")).toBe(false);
    expect(unload).toHaveBeenCalledOnce();
  } finally {
    clearDocumentPreviewCache();
    createVideo.mockRestore();
    releaseUrl.mockRestore();
    unload.mockRestore();
  }
});
