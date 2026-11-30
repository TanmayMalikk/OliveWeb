// @vitest-environment happy-dom
import { act, cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { installDomMocks } from "../../test-utils/domTestHarness";
import OliveCrossing from "./OliveCrossing";
import { advanceCrossing, moveCrossing } from "./olive-crossing";

vi.mock("../../services/CoverStateStore", () => ({
  readCover: vi.fn(async (_key, fallback) => fallback),
  writeCover: vi.fn(async () => {}),
}));

vi.mock("./olive-crossing", async (importOriginal) => {
  const engine = await importOriginal<typeof import("./olive-crossing")>();
  return {
    ...engine,
    advanceCrossing: vi.fn(engine.advanceCrossing),
    moveCrossing: vi.fn(engine.moveCrossing),
  };
});

describe("Olive Crossing animation and game-over feedback", () => {
  const frames = new Map<number, FrameRequestCallback>();
  let frameSequence = 0;

  function frame(time: number) {
    const callbacks = [...frames.values()];
    frames.clear();
    callbacks.forEach((callback) => callback(time));
  }

  function start() {
    render(<OliveCrossing />);
    fireEvent.click(screen.getByRole("button", { name: "Start Olive Crossing" }));
    act(() => frame(100));
  }

  beforeEach(() => {
    installDomMocks();
    vi.stubGlobal("requestAnimationFrame", (callback: FrameRequestCallback) => {
      const id = ++frameSequence;
      frames.set(id, callback);
      return id;
    });
    vi.stubGlobal("cancelAnimationFrame", (id: number) => frames.delete(id));
  });

  afterEach(() => {
    cleanup();
    frames.clear();
    vi.resetAllMocks();
    vi.unstubAllGlobals();
  });

  it.each([
    { reason: "water", headline: "Splash! Watch the current", detail: /lily pads and drifting logs/ },
    { reason: "train", headline: "Mind the express train", detail: /rails rumble/ },
  ] as const)("explains $reason collisions and stops scheduling frames", ({ reason, headline, detail }) => {
    vi.mocked(advanceCrossing)
      .mockImplementationOnce((world) => world)
      .mockImplementationOnce((world) => ({ ...world, over: true, deathReason: reason }));
    start();
    act(() => frame(150));
    expect(screen.getByText(headline)).toBeTruthy();
    expect(screen.getByText(detail)).toBeTruthy();
    expect(frames.size).toBe(0);
  });

  it("ends a run after lingering and lets the player restart", () => {
    vi.mocked(advanceCrossing).mockImplementation((world) => world);
    vi.mocked(moveCrossing).mockImplementationOnce((world) => ({
      ...world, playerRow: world.playerRow - 1, score: 1,
    }));
    start();
    fireEvent.click(screen.getByRole("button", { name: "Move up" }));
    act(() => {
      for (let index = 1; index <= 242; index++) frame(100 + index * 50);
    });
    expect(screen.getByText("Swooped by the orchard hawk")).toBeTruthy();
    expect(screen.getByText(/lingering draws the orchard hawk/)).toBeTruthy();
    expect(frames.size).toBe(0);

    fireEvent.click(screen.getByRole("button", { name: "Play Olive Crossing again" }));
    expect(screen.queryByText("Swooped by the orchard hawk")).toBeNull();
    expect(frames.size).toBeGreaterThan(0);
  });
});
