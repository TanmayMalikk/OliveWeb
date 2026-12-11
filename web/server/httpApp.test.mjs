import { once } from "node:events";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { createServerApp } from "./httpApp.mjs";

const localFetch = globalThis.fetch;
const upstream = vi.fn();
let server;
let origin;

beforeEach(async () => {
  vi.resetAllMocks();
  vi.stubEnv("GEOAPIFY_API_KEY", "test-map-key");
  vi.stubGlobal("fetch", upstream);
  server = createServerApp().listen(0, "127.0.0.1");
  await once(server, "listening");
  origin = `http://127.0.0.1:${server.address().port}`;
});

afterEach(async () => {
  vi.unstubAllGlobals();
  vi.unstubAllEnvs();
  if (server) await new Promise((resolve, reject) => server.close(error => error ? reject(error) : resolve()));
});

const get = (path) => localFetch(origin + path, { redirect: "manual" });

it("serves one install identity on supported aliases and rejects unknown covers", async () => {
  const home = await get("/manifest.webmanifest");
  const alias = await get("/cover/fitness/manifest.webmanifest");
  expect(home.headers.get("content-type")).toContain("application/manifest+json");
  expect(home.headers.get("content-security-policy")).toContain("default-src 'self'");
  const manifest = await home.json();
  expect(manifest).toMatchObject({ id: "/", scope: "/", start_url: "/", display: "standalone" });
  expect(await alias.json()).toEqual(manifest);
  expect((await get("/unrecognized/manifest.webmanifest")).status).toBe(404);
  expect(await (await get("/api/health")).json()).toEqual({ ok: true });
});

it("normalizes address suggestions, drops invalid results and reverse geocodes a pin", async () => {
  expect((await get("/api/locations?q=x")).status).toBe(400);
  expect(upstream).not.toHaveBeenCalled();
  const features = [
    { properties: { formatted: "Fixture address", lat: 53.5, lon: -113.5 } },
    { geometry: { coordinates: [-114, 51] } },
    { properties: { formatted: "Invalid", lat: "unknown", lon: -113.5 } },
  ];
  upstream.mockResolvedValueOnce(Response.json({ features }));
  expect(await (await get("/api/locations?q=Edmonton")).json()).toEqual({ locations: [
    { label: "Fixture address", latitude: 53.5, longitude: -113.5 },
    { label: "Selected map location", latitude: 51, longitude: -114 },
  ] });
  const [suggestion] = upstream.mock.calls[0];
  expect(suggestion.pathname).toBe("/v1/geocode/autocomplete");
  expect(suggestion.searchParams.get("filter")).toBe("countrycode:ca");
  upstream.mockResolvedValueOnce(Response.json({}));
  expect(await (await get("/api/locations?latitude=53.5&longitude=-113.5")).json()).toEqual({ locations: [] });
  const [reverse] = upstream.mock.calls[1];
  expect(reverse.pathname).toBe("/v1/geocode/reverse");
  expect(reverse.searchParams.get("lat")).toBe("53.5");
  expect(reverse.searchParams.get("lon")).toBe("-113.5");
  upstream.mockResolvedValueOnce(new Response(null, { status: 500 }));
  expect((await get("/api/locations?q=Edmonton")).status).toBe(502);
});

it("returns service unavailable for address search without a key", async () => {
  vi.stubEnv("GEOAPIFY_API_KEY", "");
  expect((await get("/api/locations?q=Edmonton")).status).toBe(503);
  expect(upstream).not.toHaveBeenCalled();
});

it("serves the release manifest and redirects downloads only to a validated APK", async () => {
  const apkUrl = "https://firebasestorage.googleapis.com/v0/b/olive-21239.firebasestorage.app/o/public%2Fandroid%2Ffixture.apk";
  const manifest = { packageName: "com.olive.app", versionCode: 123, versionName: " 1.2.3 ",
    sizeBytes: 900, sha256: "b".repeat(64), releaseNotes: ["Fixture", 42] };
  upstream.mockImplementation(async () => Response.json({ ...manifest, apkUrl }));
  expect(await (await get("/api/android/releases/latest")).json()).toMatchObject({
    apkUrl, versionName: "1.2.3", releaseNotes: ["Fixture"], minimumSupportedVersionCode: 1,
  });
  const download = await get("/download/android");
  expect(download.status).toBe(302);
  expect(download.headers.get("location")).toBe(apkUrl);
  upstream.mockResolvedValueOnce(Response.json({ ...manifest, apkUrl: "https://example.test/unsigned.apk" }));
  const rejected = await get("/download/android");
  expect(rejected.status).toBe(503);
  expect(rejected.headers.get("location")).toBeNull();
  upstream.mockResolvedValueOnce(new Response(null, { status: 404 }));
  expect((await get("/api/android/releases/latest")).status).toBe(503);
});

it("serves the developer guide at /dev with its own policy and keeps it out of search engines", async () => {
  const page = await get("/dev/");
  expect(page.status).toBe(200);
  expect(page.headers.get("content-type")).toContain("text/html");
  expect(page.headers.get("x-robots-tag")).toContain("noindex");
  const policy = page.headers.get("content-security-policy");
  expect(policy).toContain("script-src 'self' https://cdn.jsdelivr.net");
  expect(policy).not.toContain("unsafe-eval");
  expect(policy).toContain("frame-ancestors 'none'");
  expect((await get("/dev")).status).toBe(301);
  const data = await get("/dev/docs/1-start-here/1.1-overview.md");
  expect(data.status).toBe(200);
  expect((await get("/dev/docs/missing.md")).status).toBe(404);
  // The main site keeps its strict policy and does not allow the guide's script host.
  expect((await get("/manifest.webmanifest")).headers.get("content-security-policy")).not.toContain("cdn.jsdelivr.net");
});
