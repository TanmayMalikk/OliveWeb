import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { resolve } from "node:path";

const server = vi.hoisted(() => ({
  app: { use: vi.fn(), listen: vi.fn() },
  productionHttp: { once: vi.fn(), off: vi.fn() },
  http: { listen: vi.fn(), close: vi.fn() },
  vite: { middlewares: vi.fn(), close: vi.fn() },
  startVite: vi.fn(),
  createApp: vi.fn(),
  staticFiles: vi.fn(),
  readFile: vi.fn(),
  fileExists: vi.fn(),
  loadEnv: vi.fn(),
  renderHtml: vi.fn(),
}));

vi.mock("node:http", () => ({ createServer: () => server.http }));
vi.mock("vite", () => ({ createServer: server.startVite }));
vi.mock("express", () => ({ default: { static: server.staticFiles } }));
vi.mock("node:fs/promises", () => ({ readFile: server.readFile }));
vi.mock("node:fs", () => ({ existsSync: server.fileExists }));
vi.mock("./httpApp.mjs", () => ({ createServerApp: server.createApp }));
vi.mock("./pageSecurity.mjs", () => ({ renderPageHtml: server.renderHtml }));
vi.mock("../scripts/deploy-notify.mjs", () => ({
  notifyServerLive: vi.fn(),
  notifyServerFailure: vi.fn(),
}));

describe("website server entry points", () => {
  beforeEach(() => {
    vi.resetModules();
    vi.resetAllMocks();
    vi.stubEnv("PORT", undefined);
    vi.stubEnv("HOST", undefined);
    vi.stubEnv("DEFAULT_APP_PORT", undefined);
    vi.stubEnv("NGINX_PORT", undefined);
    vi.spyOn(process, "loadEnvFile").mockImplementation(server.loadEnv);
    vi.spyOn(console, "log").mockImplementation(() => {});
    server.createApp.mockReturnValue(server.app);
    server.startVite.mockResolvedValue(server.vite);
    server.readFile.mockResolvedValue("<html>app shell</html>");
    server.renderHtml.mockReturnValue("<html>rendered app</html>");
    server.app.listen.mockReturnValue(server.productionHttp);
    server.http.listen.mockImplementation((_port, _host, started) => started());
  });

  afterEach(() => {
    vi.unstubAllEnvs();
    vi.restoreAllMocks();
  });

  it("serves private routes without caching and applies cache rules for build assets and the download QR", async () => {
    server.fileExists.mockReturnValue(true);
    await import("./productionServer.mjs");
    expect(server.loadEnv.mock.calls).toEqual([
      [resolve(import.meta.dirname, "../.env.local")],
      [resolve(import.meta.dirname, "../.env")],
    ]);
    expect(server.app.listen).toHaveBeenCalledExactlyOnceWith(4173, "0.0.0.0", expect.any(Function));
    expect(server.productionHttp.once).toHaveBeenCalledExactlyOnceWith("error", expect.any(Function));
    server.app.listen.mock.calls[0][2]();
    expect(server.productionHttp.off).toHaveBeenCalledExactlyOnceWith("error", server.productionHttp.once.mock.calls[0][1]);

    const [, staticOptions] = server.staticFiles.mock.calls[0];
    expect(staticOptions.index).toBe(false);
    const headers = { setHeader: vi.fn() };
    staticOptions.setHeaders(headers, "C:\\dist\\assets\\index-abc.js");
    staticOptions.setHeaders(headers, "/site/android-download-qr.svg");
    staticOptions.setHeaders(headers, "/site/favicon.ico");
    expect(headers.setHeader.mock.calls).toEqual([
      ["Cache-Control", "public, max-age=31536000, immutable"],
      ["Cache-Control", "no-cache, no-store, must-revalidate"],
    ]);

    const [browserRoute] = server.app.use.mock.calls[1];
    const next = vi.fn();
    const response = { locals: { publicAdNonce: undefined }, setHeader: vi.fn(), type: vi.fn(), send: vi.fn() };
    response.type.mockReturnValue(response);
    browserRoute({ method: "POST", path: "/get" }, response, next);
    browserRoute({ method: "GET", path: "/api/health" }, response, next);
    expect(next).toHaveBeenCalledTimes(2);
    expect(response.send).not.toHaveBeenCalled();

    browserRoute({ method: "GET", path: "/admin" }, response, next);
    expect(response.setHeader).toHaveBeenCalledExactlyOnceWith("Cache-Control", "no-store");
    expect(server.renderHtml).toHaveBeenCalledExactlyOnceWith("<html>app shell</html>", undefined);
    expect(response.send).toHaveBeenCalledExactlyOnceWith("<html>rendered app</html>");
  });

  it.each([
    { host: "127.0.0.1", port: 5173, headless: false },
    { host: "0.0.0.0", port: 3000, headless: true },
  ])("uses the correct Vite server settings for $host:$port", async ({ host, port, headless }) => {
    if (headless) {
      vi.stubEnv("PORT", "8000");
      vi.stubEnv("NGINX_PORT", "8000");
      vi.stubEnv("DEFAULT_APP_PORT", "3000");
    }
    const oldSignals = new Set([...process.listeners("SIGINT"), ...process.listeners("SIGTERM")]);
    const exit = vi.spyOn(process, "exit").mockImplementation(() => {});
    server.http.close.mockImplementation((complete) => complete());
    try {
      await import("./developmentServer.mjs");
      const config = server.startVite.mock.calls[0][0];
      expect(config.server).toMatchObject(headless ? { hmr: false } : { ws: { server: server.http } });
      expect(server.app.use).toHaveBeenCalledExactlyOnceWith(server.vite.middlewares);
      expect(server.http.listen).toHaveBeenCalledExactlyOnceWith(port, host, expect.any(Function));
      const stop = process.listeners("SIGTERM").find((listener) => !oldSignals.has(listener));
      expect(stop).toBeTypeOf("function");
      await stop();
      expect(server.vite.close).toHaveBeenCalledTimes(1);
      expect(server.http.close).toHaveBeenCalledTimes(1);
      expect(exit).toHaveBeenCalledExactlyOnceWith(0);
    } finally {
      for (const signal of ["SIGINT", "SIGTERM"]) {
        for (const listener of process.listeners(signal)) {
          if (!oldSignals.has(listener)) process.removeListener(signal, listener);
        }
      }
    }
  });
});
