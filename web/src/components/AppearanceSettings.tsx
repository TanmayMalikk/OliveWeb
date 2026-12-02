import { useSyncExternalStore } from "react";
import { Moon, Sun } from "lucide-react";

export type AppearanceMode = "SYSTEM" | "LIGHT" | "DARK";
const storageKey = "olive-appearance";
const eventName = "olive-appearance-change";
let temporaryPreference: AppearanceMode | null = null;

export function readAppearance(): AppearanceMode {
  if (temporaryPreference) return temporaryPreference;
  try {
    const value = localStorage.getItem(storageKey);
    return value === "DARK" || value === "LIGHT" ? value : "SYSTEM";
  } catch { return "SYSTEM"; }
}

export function resolvedAppearance(mode: AppearanceMode = readAppearance()): "light" | "dark" {
  const prefersDark = typeof window !== "undefined" &&
    window.matchMedia?.("(prefers-color-scheme: dark)").matches === true;
  return mode === "DARK" || (mode === "SYSTEM" && prefersDark) ? "dark" : "light";
}

export function applyAppearance() {
  const mode = readAppearance();
  const theme = resolvedAppearance(mode);
  document.documentElement.dataset.appearance = mode.toLowerCase();
  document.documentElement.dataset.theme = theme;
  document.documentElement.style.colorScheme = theme;
  document.querySelector('meta[name="theme-color"]')?.setAttribute("content", theme === "dark" ? "#17181a" : "#f5f6ee");
}

export function setAppearance(value: AppearanceMode) {
  temporaryPreference = value;
  try { localStorage.setItem(storageKey, value); temporaryPreference = null; } catch { /* Keep the preference for this tab. */ }
  applyAppearance();
  window.dispatchEvent(new Event(eventName));
}

export function toggleAppearance() {
  setAppearance(resolvedAppearance() === "dark" ? "LIGHT" : "DARK");
}

export function initializeAppearance() {
  applyAppearance();
  const media = window.matchMedia?.("(prefers-color-scheme: dark)");
  media?.addEventListener("change", applyAppearance);
  window.addEventListener("storage", applyAppearance);
}

function subscribe(listener: () => void) {
  const media = typeof window !== "undefined" ? window.matchMedia?.("(prefers-color-scheme: dark)") : undefined;
  window.addEventListener(eventName, listener);
  window.addEventListener("storage", listener);
  media?.addEventListener("change", listener);
  return () => {
    window.removeEventListener(eventName, listener);
    window.removeEventListener("storage", listener);
    media?.removeEventListener("change", listener);
  };
}

export function ThemeToggle() {
  const theme = useSyncExternalStore(subscribe, () => resolvedAppearance(), () => "light" as const);
  const isDark = theme === "dark";
  return (
    <button
      type="button"
      className="theme-toggle"
      aria-pressed={isDark}
      aria-label={isDark ? "Switch to light mode" : "Switch to dark mode"}
      onClick={toggleAppearance}
    >
      {isDark ? <Sun size={16} aria-hidden="true" /> : <Moon size={16} aria-hidden="true" />}
      <span>{isDark ? "Light" : "Dark"}</span>
    </button>
  );
}

export function AppearanceSettings() {
  const mode = useSyncExternalStore(subscribe, readAppearance, () => "SYSTEM" as const);
  return <section className="panel">
    <h2>Appearance</h2>
    <fieldset className="appearance-options">
      <legend>Choose a theme</legend>
      {([ ["LIGHT", "Light"], ["DARK", "Dark"], ["SYSTEM", "Use system default"] ] as const).map(([value,label]) =>
        <label key={value} className="appearance-option">
          <input type="radio" name="appearance" value={value} checked={mode === value} onChange={() => setAppearance(value)} />
          <span>{label}</span>
        </label>)}
    </fieldset>
  </section>;
}

export default ThemeToggle;
