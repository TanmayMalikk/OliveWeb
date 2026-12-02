import { useEffect, useState } from "react";

export const MAPBOX_LIGHT_STYLE = "mapbox://styles/tanmaymalik/cmwn3afx4002m01sr80u4bzdl";
export const MAPBOX_DARK_STYLE = "mapbox://styles/tanmaymalik/cmx5fcbnq000f01ss1qnz3jbn";

export function mapboxStyleForTheme(dark: boolean): string {
  return dark ? MAPBOX_DARK_STYLE : MAPBOX_LIGHT_STYLE;
}

export function isDocumentDarkTheme(): boolean {
  return typeof document !== "undefined" && document.documentElement.dataset.theme === "dark";
}

/** Tracks `html[data-theme]` so Mapbox GL canvases initialize and update cleanly with Olive's theme. */
export function useIsDarkTheme(): boolean {
  const [dark, setDark] = useState(isDocumentDarkTheme);

  useEffect(() => {
    if (typeof document === "undefined") return;
    setDark(isDocumentDarkTheme());
    const observer = new MutationObserver(() => {
      setDark(isDocumentDarkTheme());
    });
    observer.observe(document.documentElement, {
      attributes: true,
      attributeFilter: ["data-theme"],
    });
    return () => observer.disconnect();
  }, []);

  return dark;
}
