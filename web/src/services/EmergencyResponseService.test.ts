import { beforeEach, expect, it, vi } from "vitest";
import { emptyProfile, type Entry } from "../domain/DomainModels";
import { buildEmergencyReportPdf } from "./EmergencyReportPdf";
import {
  parseAdminLiveLocation,
  parseEmergencyReport,
  setEmergencyResolved,
  submitEmergencyAlert,
} from "./EmergencyResponseService";

const mocks = vi.hoisted(() => ({
  callable: vi.fn(),
  rtdbSet: vi.fn(),
  uploadEmergencyReportPdf: vi.fn(),
}));
vi.mock("./AccountService", () => ({
  firebase: async () => ({ db: {}, rtdb: {}, functions: {} }),
}));
vi.mock("./MediaService", () => ({
  loadBrowserDocumentById: vi.fn(),
  openBrowserDocument: vi.fn(),
  uploadEmergencyReportPdf: (...args: unknown[]) => mocks.uploadEmergencyReportPdf(...args),
}));
vi.mock("firebase/firestore", () => ({
  collection: vi.fn(),
  onSnapshot: vi.fn(),
}));
vi.mock("firebase/database", () => ({
  ref: (_rtdb: unknown, path: string) => ({ path }),
  onValue: vi.fn(),
  set: (...args: unknown[]) => mocks.rtdbSet(...args),
}));
vi.mock("firebase/functions", () => ({
  httpsCallable: (_functions: unknown, name: string) => (payload: unknown) => mocks.callable(name, payload),
}));

beforeEach(() => {
  vi.resetAllMocks();
});

it("parses Firestore emergency reports with optional resolved timestamps", () => {
  expect(parseEmergencyReport("em-1", {
    ownerUid: "user-1",
    ownerName: "alice",
    createdAt: { toMillis: () => 1_700_000_000_000 },
    mediaId: "pdf-1",
    status: "ready",
  })).toEqual({
    id: "em-1",
    ownerUid: "user-1",
    ownerName: "alice",
    createdAt: 1_700_000_000_000,
    mediaId: "pdf-1",
    status: "ready",
    resolvedAt: 0,
    resolvedBy: "",
  });

  expect(parseEmergencyReport("em-bad", { ownerUid: "" })).toBeNull();
});

it("validates coordinates on admin live location points", () => {
  expect(parseAdminLiveLocation("user-1", {
    name: "Alice",
    latitude: 53.5461,
    longitude: -113.4938,
    accuracy: 12,
    updatedAt: 1_700_000_000_000,
    active: true,
  })).toEqual({
    uid: "user-1",
    name: "Alice",
    latitude: 53.5461,
    longitude: -113.4938,
    accuracy: 12,
    updatedAt: 1_700_000_000_000,
    active: true,
  });

  expect(parseAdminLiveLocation("user-bad", {
    latitude: 95,
    longitude: -113,
    updatedAt: 1000,
  })).toBeNull();
});

it("calls emergencyResolve and emergencyReopen callables", async () => {
  mocks.callable.mockResolvedValue({ data: { resolved: true } });
  await setEmergencyResolved("em-1", true);
  await setEmergencyResolved("em-1", false);
  expect(mocks.callable.mock.calls).toEqual([
    ["emergencyResolve", { id: "em-1" }],
    ["emergencyReopen", { id: "em-1" }],
  ]);
});

it("builds a valid PDF 1.4 emergency report with profile, location, and incidents", () => {
  const profile = {
    ...emptyProfile("alice_user", "USER"),
    fullName: "Alice Rivera",
    dob: "1994-05-12",
    phone: "555-0101",
    region: "Edmonton",
  };
  const incident: Entry = {
    id: "inc-1",
    timestamp: 1_700_000_000_000,
    updatedAt: 1_700_000_000_000,
    kind: "Incident",
    title: "Doorstep encounter",
    body: "Documented outside apartment building.",
    incidentLocation: "Jasper Ave",
    pinned: false,
    edits: [],
  };
  const bytes = buildEmergencyReportPdf(profile, [incident], {
    latitude: 53.5461,
    longitude: -113.4938,
    accuracy: 10,
    timestamp: 1_700_000_000_000,
  });
  const text = new TextDecoder().decode(bytes);
  expect(text.startsWith("%PDF-1.4")).toBe(true);
  expect(text.trimEnd().endsWith("%%EOF")).toBe(true);
  expect(text).toContain("Alice Rivera");
  expect(text).toContain("53.54610, -113.49380");
  expect(text).toContain("Doorstep encounter");
});

it("submits emergency alerts in cloud and local modes with location and PDF upload", async () => {
  const profile = {
    ...emptyProfile("alice_user", "USER"),
    fullName: "Alice Rivera",
  };
  const identity = { uid: "user-1", username: "alice_user", role: "USER" as const };
  const recipients = [{ uid: "admin-1", publicKey: "pk" }];

  mocks.callable
    .mockResolvedValueOnce({ data: { id: "em-id", recipients } })
    .mockResolvedValueOnce({ data: { queued: true } });
  mocks.rtdbSet.mockResolvedValue(undefined);
  mocks.uploadEmergencyReportPdf.mockResolvedValue({ mediaId: "media-1", jobId: "job-1" });

  Object.defineProperty(globalThis, "navigator", {
    configurable: true,
    value: {
      geolocation: {
        getCurrentPosition: (success: (pos: unknown) => void) =>
          success({
            coords: { latitude: 53.5461, longitude: -113.4938, accuracy: 8 },
            timestamp: 1_700_000_000_000,
          }),
      },
    },
  });

  const cloudResult = await submitEmergencyAlert({
    identity,
    profile,
    entries: [],
    cloudMode: true,
  });
  expect(cloudResult.locationShared).toBe(true);
  expect(cloudResult.pdfAttached).toBe(true);
  expect(mocks.callable.mock.calls[0]?.[0]).toBe("emergencyStart");
  expect(mocks.rtdbSet).toHaveBeenCalledWith(
    { path: "adminLiveLocations/user-1" },
    expect.objectContaining({
      name: "Alice Rivera",
      latitude: 53.5461,
      longitude: -113.4938,
      active: true,
    }),
  );
  expect(mocks.uploadEmergencyReportPdf).toHaveBeenCalled();
  expect(mocks.callable.mock.calls[1]).toEqual([
    "emergencyAttachUpload",
    { id: cloudResult.emergencyId, jobId: "job-1" },
  ]);

  mocks.callable.mockReset();
  const localResult = await submitEmergencyAlert({
    identity,
    profile,
    entries: [],
    cloudMode: false,
  });
  expect(localResult.pdfAttached).toBe(false);
  expect(localResult.locationShared).toBe(true);
  expect(mocks.callable).not.toHaveBeenCalled();
});
