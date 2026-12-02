// @vitest-environment happy-dom
import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import ThemeToggle, {
  applyAppearance,
  initializeAppearance,
  readAppearance,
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

it("removes appearance radios from Settings pages and keeps dark-mode CSS overrides", () => {
  const settingsTsx = readFileSync(resolve(process.cwd(), "src/users/shared/safe_app/AccountSettingsPage.tsx"), "utf8");
  const orgSettingsTsx = readFileSync(resolve(process.cwd(), "src/users/shared/OrganizationSettingsPanel.tsx"), "utf8");
  expect(settingsTsx).toContain("AppearanceSettings");
  expect(orgSettingsTsx).toContain("AppearanceSettings");

  const css = readFileSync(resolve(process.cwd(), "src/styles/appearance.css"), "utf8");
  for (const selector of [
    ".theme-toggle",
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
