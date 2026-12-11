// Web visitors: defines site routes, response headers, and API endpoints.
import { existsSync } from "node:fs";
import { resolve } from "node:path";
import express from "express";
import { contentSecurityPolicy, devGuideContentSecurityPolicy, publicPageNonce } from "./pageSecurity.mjs";
import siteConfig from "../site.config.json" with { type: "json" };

// The developer guide is served at /dev. A production build copies it to dist/dev; otherwise it is read
// straight from the repository so development and tests work without a build.
const devGuideDirectory = [
  resolve(import.meta.dirname, "../dist/dev"),
  resolve(import.meta.dirname, "../../website/dev-guide"),
].find((directory) => existsSync(resolve(directory, "index.html")));
const isDevGuidePath = (path) => path === "/dev" || path.startsWith("/dev/");

const ANDROID_STORAGE_PREFIX =
  "/v0/b/olive-21239.firebasestorage.app/o/public%2Fandroid%2F";
const ANDROID_RELEASE_MANIFEST_URL = `https://firebasestorage.googleapis.com${ANDROID_STORAGE_PREFIX}latest.json?alt=media`;

// Accepts only a manifest that describes an Olive APK in the public release folder, with a valid size and SHA-256.
export function validateAndroidRelease(value) {
  if (!value || value.packageName !== "com.olive.app") return null;
  if (!Number.isSafeInteger(value.versionCode) || value.versionCode < 1)
    return null;
  if (typeof value.versionName !== "string" || !value.versionName.trim())
    return null;
  if (
    value.minimumSupportedVersionCode !== undefined &&
    (!Number.isSafeInteger(value.minimumSupportedVersionCode) ||
      value.minimumSupportedVersionCode < 1 ||
      value.minimumSupportedVersionCode > value.versionCode)
  )
    return null;
  if (!Number.isSafeInteger(value.sizeBytes) || value.sizeBytes < 1)
    return null;
  if (!/^[a-f0-9]{64}$/.test(value.sha256 ?? "")) return null;
  let apk;
  try {
    apk = new URL(value.apkUrl);
  } catch {
    return null;
  }
  if (
    apk.protocol !== "https:" ||
    apk.hostname !== "firebasestorage.googleapis.com" ||
    !apk.pathname.startsWith(ANDROID_STORAGE_PREFIX) ||
    !apk.pathname.toLowerCase().includes(".apk")
  )
    return null;
  return {
    packageName: value.packageName,
    versionCode: value.versionCode,
    versionName: value.versionName.trim(),
    minimumSupportedVersionCode: Number.isSafeInteger(
      value.minimumSupportedVersionCode,
    )
      ? value.minimumSupportedVersionCode
      : 1,
    apkUrl: apk.href,
    sha256: value.sha256,
    sizeBytes: value.sizeBytes,
    publishedAt: typeof value.publishedAt === "string" ? value.publishedAt : "",
    mandatory: value.mandatory === true,
    releaseNotes: Array.isArray(value.releaseNotes)
      ? value.releaseNotes
          .filter((note) => typeof note === "string")
          .slice(0, 20)
      : [],
  };
}

async function latestAndroidRelease() {
  const endpoint =
    process.env.ANDROID_RELEASE_MANIFEST_URL || ANDROID_RELEASE_MANIFEST_URL;
  const response = await fetch(endpoint, {
    signal: AbortSignal.timeout(5000),
    headers: { Accept: "application/json" },
  });
  if (!response.ok)
    throw new Error(`Release storage returned ${response.status}`);
  const release = validateAndroidRelease(await response.json());
  if (!release) throw new Error("Release storage returned an invalid manifest");
  return release;
}

export function createServerApp({ development = false } = {}) {
  const app = express();
  app.disable("x-powered-by");
  app.use((req, res, next) => {
    const headers = {
      "X-Content-Type-Options": "nosniff",
      "Referrer-Policy": "no-referrer",
      "Permissions-Policy": "camera=(), microphone=(self), geolocation=(self)",
      "Strict-Transport-Security": "max-age=31536000; includeSubDomains",
    };
    if (!development) {
      headers["X-Frame-Options"] = "DENY";
      headers["Cross-Origin-Opener-Policy"] = "same-origin";
    }
    res.set(headers);
    if (isDevGuidePath(req.path)) {
      res.set("X-Robots-Tag", "noindex, nofollow");
      if (!development) res.set("Content-Security-Policy", devGuideContentSecurityPolicy());
    } else if (!development) {
      res.locals.publicAdNonce = publicPageNonce(req.path);
      res.set("Content-Security-Policy", contentSecurityPolicy(res.locals.publicAdNonce));
    }
    next();
  });
  app.use("/api", (_req, res, next) => {
    res.setHeader("Cache-Control", "no-store");
    next();
  });
  app.get("/api/health", (_req, res) => res.json({ ok: true }));
  app.get("/api/android/releases/latest", async (_req, res) => {
    try {
      res.setHeader("Cache-Control", "public, max-age=60, stale-if-error=300");
      return res.json(await latestAndroidRelease());
    } catch {
      return res
        .status(503)
        .json({ error: "The Android release is temporarily unavailable." });
    }
  });
  app.get("/download/android", async (_req, res) => {
    try {
      const release = await latestAndroidRelease();
      res.setHeader("Cache-Control", "no-store");
      return res.redirect(302, release.apkUrl);
    } catch {
      return res
        .status(503)
        .type("text/plain")
        .send("APK download is temporarily unavailable.");
    }
  });
  app.get(
    [
      "/manifest.webmanifest",
      "/:slug/manifest.webmanifest",
      "/cover/:slug/manifest.webmanifest",
    ],
    (req, res) => {
      res.setHeader("Cache-Control", "no-cache");
      const site = siteConfig.webCover;
      if (req.params.slug && ![site.slug, "daily-digest", "fitness"].includes(req.params.slug))
        return res.status(404).end();
      const start = "/";
      const icon = site.slug;
      res.type("application/manifest+json").json({
        id: start,
        name: site.name,
        short_name: site.name,
        start_url: start,
        scope: "/",
        display: "standalone",
        background_color: "#f7f7ef",
        theme_color: "#f7f7ef",
        icons: [
          {
            src: `/icons/${icon}-192.png`,
            sizes: "192x192",
            type: "image/png",
            purpose: "any",
          },
          {
            src: `/icons/${icon}-512.png`,
            sizes: "512x512",
            type: "image/png",
            purpose: "any",
          },
          {
            src: `/icons/${icon}-512.png`,
            sizes: "512x512",
            type: "image/png",
            purpose: "maskable",
          },
        ],
      });
    },
  );
  const requests = new Map();
  app.use("/api", (req, res, next) => {
    const key = req.ip;
    const now = Date.now();
    const value = requests.get(key);
    const current =
      value && now - value.since < 60000 ? value : { since: now, count: 0 };
    current.count++;
    requests.set(key, current);
    if (requests.size > 10000) requests.clear();
    if (current.count > 90)
      return res
        .status(429)
        .json({ error: "Please wait before refreshing again." });
    next();
  });
  // Incident notes use this route for address suggestions without exposing the Geoapify key to browsers.
  app.get("/api/locations", async (req, res) => {
    const key = process.env.GEOAPIFY_API_KEY?.trim();
    if (!key) {
      return res.status(503).json({
        error: "Address suggestions are not configured on this server.",
      });
    }
    const latitude = Number(req.query.latitude);
    const longitude = Number(req.query.longitude);
    const hasCoordinates =
      Number.isFinite(latitude) &&
      Number.isFinite(longitude) &&
      latitude >= -90 &&
      latitude <= 90 &&
      longitude >= -180 &&
      longitude <= 180;
    const query = String(req.query.q ?? "")
      .trim()
      .slice(0, 200);
    if (!hasCoordinates && query.length < 2) {
      return res
        .status(400)
        .json({ error: "Enter at least two address characters." });
    }
    const endpoint = hasCoordinates
      ? new URL("https://api.geoapify.com/v1/geocode/reverse")
      : new URL("https://api.geoapify.com/v1/geocode/autocomplete");
    if (hasCoordinates) {
      endpoint.searchParams.set("lat", String(latitude));
      endpoint.searchParams.set("lon", String(longitude));
    } else {
      endpoint.searchParams.set("text", query);
      endpoint.searchParams.set("limit", "5");
      endpoint.searchParams.set("filter", "countrycode:ca");
    }
    endpoint.searchParams.set("apiKey", key);
    try {
      const response = await fetch(endpoint, {
        signal: AbortSignal.timeout(5000),
        headers: { Accept: "application/json" },
      });
      if (!response.ok) throw new Error(`Geoapify returned ${response.status}`);
      const payload = await response.json();
      const locations = (payload.features ?? [])
        .slice(0, 5)
        .map((feature) => ({
          label: String(
            feature.properties?.formatted ?? "Selected map location",
          ),
          latitude: Number(
            feature.properties?.lat ?? feature.geometry?.coordinates?.[1],
          ),
          longitude: Number(
            feature.properties?.lon ?? feature.geometry?.coordinates?.[0],
          ),
        }))
        .filter(
          (location) =>
            location.label &&
            Number.isFinite(location.latitude) &&
            Number.isFinite(location.longitude),
        );
      return res.json({ locations });
    } catch {
      return res.status(502).json({
        error: "Address suggestions are temporarily unavailable.",
      });
    }
  });
  if (devGuideDirectory) app.use("/dev", express.static(devGuideDirectory, { maxAge: "5m" }));
  app.use("/dev", (_req, res) => res.status(404).type("text/plain").send("Not found"));
  return app;
}
