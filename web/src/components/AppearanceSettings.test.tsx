// @vitest-environment happy-dom
import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import ThemeToggle, {
  PULL_CHAIN_MAX_ANGLE_DEG,
  PULL_CHAIN_MAX_PX,
  PULL_CHAIN_THRESHOLD_PX,
  ThemePullChain,
  applyAppearance,
  dampedPullOffset,
  initializeAppearance,
  readAppearance,
  resolvePullChainVector,
} from "./AppearanceSettings";

beforeEach(() => {
  localStorage.clear();
  document.documentElement.removeAttribute("data-theme");
  document.documentElement.removeAttribute("data-appearance");
});
afterEach(cleanup);

it("toggles between light and dark mode independently and persists to localStorage", () => {
  vi.stubGlobal("matchMedia", vi.fn(() => ({ matches: true, addEventListener: vi.fn(), removeEventListener: vi.fn() })));
  applyAppearance();
  expect(readAppearance()).toBe("SYSTEM");
  expect(document.documentElement.dataset.theme).toBe("dark");

  const view = render(<ThemeToggle />);
  const meta = document.createElement("meta");
  meta.name = "theme-color";
  meta.content = "#0f120f";
  document.head.appendChild(meta);

  fireEvent.click(screen.getByRole("button", { name: "Switch to light mode" }));
  expect(readAppearance()).toBe("LIGHT");
  expect(document.documentElement.dataset.theme).toBe("light");
  expect(meta.getAttribute("content")).toBe("#f5f6ee");

  view.unmount();
  render(<ThemeToggle />);
  fireEvent.click(screen.getByRole("button", { name: "Switch to dark mode" }));
  expect(readAppearance()).toBe("DARK");
  expect(document.documentElement.dataset.theme).toBe("dark");
  expect(meta.getAttribute("content")).toBe("#17181a");
  meta.remove();
});

it("reacts to system changes only when system default is selected", () => {
  let dark = false;
  let listener: () => void = () => {};
  vi.stubGlobal("matchMedia", vi.fn(() => ({
    get matches() { return dark; },
    addEventListener: (_: string, fn: () => void) => { listener = fn; },
    removeEventListener: vi.fn(),
  })));
  initializeAppearance();
  expect(document.documentElement.dataset.theme).toBe("light");
  dark = true;
  listener();
  expect(document.documentElement.dataset.theme).toBe("dark");
  localStorage.setItem("olive-appearance", "LIGHT");
  listener();
  expect(document.documentElement.dataset.theme).toBe("light");
});

it("toggles theme when ThemePullChain is clicked or pulled in any direction past threshold", () => {
  vi.stubGlobal("matchMedia", vi.fn(() => ({ matches: false, addEventListener: vi.fn(), removeEventListener: vi.fn() })));
  applyAppearance();
  render(<ThemePullChain />);

  const chain = screen.getByTestId("appearance-pull-chain");
  expect(chain.getAttribute("aria-pressed")).toBe("false");
  expect(chain.getAttribute("aria-label")).toBe("Switch to dark mode");

  // Click toggles light -> dark.
  fireEvent.click(chain);
  expect(readAppearance()).toBe("DARK");
  expect(document.documentElement.dataset.theme).toBe("dark");
  expect(chain.getAttribute("aria-pressed")).toBe("true");
  expect(chain.getAttribute("aria-label")).toBe("Switch to light mode");

  // Short downward drag below threshold should NOT toggle.
  fireEvent.pointerDown(chain, { pointerId: 1, isPrimary: true, button: 0, pointerType: "mouse", clientX: 20, clientY: 10 });
  fireEvent.pointerMove(chain, { pointerId: 1, isPrimary: true, clientX: 20, clientY: 22 });
  fireEvent.pointerUp(chain, { pointerId: 1, isPrimary: true, clientX: 20, clientY: 22 });
  fireEvent.click(chain); // trailing click from pointer gesture must be suppressed
  expect(readAppearance()).toBe("DARK");

  // Long downward drag past threshold toggles once even with trailing click.
  fireEvent.pointerDown(chain, { pointerId: 2, isPrimary: true, button: 0, pointerType: "mouse", clientX: 20, clientY: 10 });
  fireEvent.pointerMove(chain, { pointerId: 2, isPrimary: true, clientX: 24, clientY: 10 + PULL_CHAIN_THRESHOLD_PX + 12 });
  fireEvent.pointerUp(chain, { pointerId: 2, isPrimary: true, clientX: 24, clientY: 10 + PULL_CHAIN_THRESHOLD_PX + 12 });
  fireEvent.click(chain);
  expect(readAppearance()).toBe("LIGHT");
  expect(document.documentElement.dataset.theme).toBe("light");
  expect(chain.getAttribute("aria-pressed")).toBe("false");

  // Gentle sideways swing does NOT toggle.
  fireEvent.pointerDown(chain, { pointerId: 3, isPrimary: true, button: 0, pointerType: "mouse", clientX: 24, clientY: 96 });
  fireEvent.pointerMove(chain, { pointerId: 3, isPrimary: true, clientX: 0, clientY: 94 });
  fireEvent.pointerUp(chain, { pointerId: 3, isPrimary: true, clientX: 0, clientY: 94 });
  fireEvent.click(chain);
  expect(readAppearance()).toBe("LIGHT");

  // Diagonal / sideways pull past threshold toggles without double-toggling on trailing click.
  fireEvent.pointerDown(chain, { pointerId: 4, isPrimary: true, button: 0, pointerType: "mouse", clientX: 24, clientY: 96 });
  fireEvent.pointerMove(chain, { pointerId: 4, isPrimary: true, clientX: -48, clientY: 114 });
  fireEvent.pointerUp(chain, { pointerId: 4, isPrimary: true, clientX: -48, clientY: 114 });
  fireEvent.click(chain);
  expect(readAppearance()).toBe("DARK");
  expect(document.documentElement.dataset.theme).toBe("dark");
  expect(chain.getAttribute("aria-pressed")).toBe("true");
});

it("computes damped pull offset and 2D all-direction vector with slack", () => {
  expect(dampedPullOffset(-10)).toBe(0);
  expect(dampedPullOffset(0)).toBe(0);
  expect(dampedPullOffset(20)).toBe(20);
  expect(dampedPullOffset(PULL_CHAIN_THRESHOLD_PX)).toBe(PULL_CHAIN_THRESHOLD_PX);
  expect(dampedPullOffset(PULL_CHAIN_THRESHOLD_PX + 20)).toBeCloseTo(PULL_CHAIN_THRESHOLD_PX + 20 * 0.42);
  expect(dampedPullOffset(400)).toBe(PULL_CHAIN_MAX_PX);

  const diagLeft = resolvePullChainVector(-60, 20);
  expect(diagLeft.triggered).toBe(true);
  expect(diagLeft.angleDeg).toBeGreaterThan(20);
  expect(diagLeft.slackCompressionPx).toBe(0);

  const diagRight = resolvePullChainVector(60, 20);
  expect(diagRight.triggered).toBe(true);
  expect(diagRight.angleDeg).toBeLessThan(-20);

  const horizontalPull = resolvePullChainVector(-80, 0);
  expect(horizontalPull.triggered).toBe(true);
  expect(horizontalPull.angleDeg).toBeGreaterThan(35);

  const gentleSwing = resolvePullChainVector(-26, -2);
  expect(gentleSwing.triggered).toBe(false);
  expect(gentleSwing.angleDeg).toBeGreaterThan(10);

  const clampedUp = resolvePullChainVector(-150, -120);
  expect(Math.abs(clampedUp.angleDeg)).toBeLessThanOrEqual(PULL_CHAIN_MAX_ANGLE_DEG);
  const pureUp = resolvePullChainVector(0, -40);
  expect(pureUp.triggered).toBe(false);
  expect(pureUp.stretchPx).toBe(0);
  expect(pureUp.slackCompressionPx).toBeLessThan(0);
});

it("wires ThemePullChain across all website page headers, removes old radios, and keeps dark-mode CSS overrides", () => {
  const settingsTsx = readFileSync(resolve(process.cwd(), "src/users/shared/safe_app/AccountSettingsPage.tsx"), "utf8");
  const orgSettingsTsx = readFileSync(resolve(process.cwd(), "src/users/shared/OrganizationSettingsPanel.tsx"), "utf8");
  expect(settingsTsx).not.toContain("AppearanceSettings");
  expect(orgSettingsTsx).not.toContain("AppearanceSettings");
  for (const pagePath of [
    "src/users/shared/safe_app/SafeAppLayout.tsx",
    "src/users/shared/OrganizationWorkspace.tsx",
    "src/public/PublicCoverPage.tsx",
    "src/public/AppDownloadInstructions.tsx",
    "src/users/shared/auth/AccountEntryPage.tsx",
    "src/users/shared/auth/BrowserPinGate.tsx",
    "src/users/shared/auth/PrivateEntryLink.tsx",
  ]) {
    const content = readFileSync(resolve(process.cwd(), pagePath), "utf8");
    expect(content).toContain("ThemePullChain");
    expect(content).not.toContain("<ThemeToggle");
  }

  const css = readFileSync(resolve(process.cwd(), "src/styles/appearance.css"), "utf8");
  for (const selector of [
    ".theme-toggle",
    ".theme-pull-chain",
    ".cover-top-bar",
    ".grove-intro",
    ".memory-options",
    '.grove-games button[aria-pressed="true"]',
    ".safe-plan-feature",
    ".access-context",
    ".landing-cta",
  ]) {
    expect(css).toContain(selector);
  }

  // All pages must inherit the single :root palette from base.css without redefining it.
  for (const sheet of [
    "src/styles/access-pages.css",
    "src/styles/cover-game.css",
    "src/styles/private-workspace.css",
  ]) {
    const content = readFileSync(resolve(process.cwd(), sheet), "utf8");
    expect(content).not.toMatch(/^\s*--(paper|olive|workspace-rail):/m);
  }

  const formElementsTsx = readFileSync(resolve(process.cwd(), "src/components/FormElements.tsx"), "utf8");
  expect(formElementsTsx).not.toContain('background: "#ffffff"');
});
