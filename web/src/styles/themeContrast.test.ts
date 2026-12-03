import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";

type Rgb = readonly [number, number, number];
type Matrix3 = readonly [Rgb, Rgb, Rgb];

const VISION_SIMULATIONS: ReadonlyArray<{ name: string; matrix: Matrix3 }> = [
  {
    name: "Normal",
    matrix: [
      [1.0, 0.0, 0.0],
      [0.0, 1.0, 0.0],
      [0.0, 0.0, 1.0],
    ],
  },
  {
    name: "Protanopia",
    matrix: [
      [0.152286, 1.052583, -0.204868],
      [0.114503, 0.786281, 0.099216],
      [-0.003882, -0.048116, 1.051998],
    ],
  },
  {
    name: "Deuteranopia",
    matrix: [
      [0.367322, 0.860646, -0.227968],
      [0.280085, 0.672501, 0.047413],
      [-0.01182, 0.04294, 0.968881],
    ],
  },
  {
    name: "Tritanopia",
    matrix: [
      [1.255528, -0.076749, -0.178779],
      [-0.078411, 0.930809, 0.147602],
      [0.004733, 0.691367, 0.3039],
    ],
  },
  {
    name: "Achromatopsia",
    matrix: [
      [0.2126, 0.7152, 0.0722],
      [0.2126, 0.7152, 0.0722],
      [0.2126, 0.7152, 0.0722],
    ],
  },
];

function parseHexRgb(hex: string): Rgb {
  const normalized = hex.trim().toLowerCase();
  if (!/^#[0-9a-f]{6}$/.test(normalized)) {
    throw new Error(`Expected 6-digit hex color, got "${hex}"`);
  }
  return [
    Number.parseInt(normalized.slice(1, 3), 16) / 255,
    Number.parseInt(normalized.slice(3, 5), 16) / 255,
    Number.parseInt(normalized.slice(5, 7), 16) / 255,
  ];
}

function linearizeChannel(channel: number): number {
  return channel <= 0.04045 ? channel / 12.92 : ((channel + 0.055) / 1.055) ** 2.4;
}

function clamp01(value: number): number {
  return Math.min(1, Math.max(0, value));
}

function simulatedLuminance(hex: string, matrix: Matrix3): number {
  const linear = parseHexRgb(hex).map(linearizeChannel) as [number, number, number];
  const [r, g, b] = matrix.map((row) =>
    clamp01(row[0] * linear[0] + row[1] * linear[1] + row[2] * linear[2]),
  );
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

function contrastRatio(fgHex: string, bgHex: string, matrix: Matrix3): number {
  const l1 = simulatedLuminance(fgHex, matrix);
  const l2 = simulatedLuminance(bgHex, matrix);
  return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
}

function assertCvdContrast(fgHex: string, bgHex: string, minimum: number, label: string): void {
  for (const { name, matrix } of VISION_SIMULATIONS) {
    const ratio = contrastRatio(fgHex, bgHex, matrix);
    expect(
      ratio,
      `${label} [${name}] contrast was ${ratio.toFixed(2)}:1 (expected >= ${minimum}:1) for ${fgHex} on ${bgHex}`,
    ).toBeGreaterThanOrEqual(minimum);
  }
}

function assertRedDominant(hex: string, label: string): void {
  const [r, g, b] = parseHexRgb(hex);
  expect(r > g && r > b, `${label} (${hex}) must be red-dominant`).toBe(true);
}

function escapeRegExp(value: string): string {
  return value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}

function extractRuleBlock(css: string, selector: string): string {
  const pattern = new RegExp(`${escapeRegExp(selector)}\\s*\\{([^}]*)\\}`);
  const match = css.match(pattern);
  if (!match) {
    throw new Error(`Could not find CSS block for selector "${selector}"`);
  }
  return match[1];
}

function extractCssVarHex(block: string, varName: string): string {
  const pattern = new RegExp(`${escapeRegExp(varName)}\\s*:\\s*([^;]+);`);
  const match = block.match(pattern);
  if (!match) {
    throw new Error(`Could not find CSS custom property "${varName}"`);
  }
  const value = match[1].trim();
  const fallbackMatch = value.match(/var\(\s*--[^,]+,\s*(#[0-9a-fA-F]{6})\s*\)/);
  if (fallbackMatch) {
    return fallbackMatch[1].toLowerCase();
  }
  const hexMatch = value.match(/#[0-9a-fA-F]{6}/);
  if (!hexMatch) {
    throw new Error(`Expected hex color for "${varName}", got "${value}"`);
  }
  return hexMatch[0].toLowerCase();
}

function extractCssPropHex(block: string, propName: string): string {
  const pattern = new RegExp(`(?:^|;|\\s)${escapeRegExp(propName)}\\s*:\\s*([^;]+);`);
  const match = block.match(pattern);
  if (!match) {
    throw new Error(`Could not find CSS property "${propName}" in rule block`);
  }
  const hexMatch = match[1].match(/#[0-9a-fA-F]{6}/);
  if (!hexMatch) {
    throw new Error(`Expected hex color for "${propName}", got "${match[1].trim()}"`);
  }
  return hexMatch[0].toLowerCase();
}

function extractTsxVarFallbackHex(source: string, varName: string): string {
  const pattern = new RegExp(`var\\(\\s*${escapeRegExp(varName)}\\s*,[^#)]*(#[0-9a-fA-F]{6})`);
  const match = source.match(pattern);
  if (!match) {
    throw new Error(`Could not find TSX fallback hex for "${varName}"`);
  }
  return match[1].toLowerCase();
}

function loadWebTokens() {
  const baseCss = readFileSync(resolve(process.cwd(), "src/styles/base.css"), "utf8");
  const appearanceCss = readFileSync(resolve(process.cwd(), "src/styles/appearance.css"), "utf8");
  const coachmarkTsx = readFileSync(
    resolve(process.cwd(), "src/users/shared/safe_app/WalkthroughCoachmark.tsx"),
    "utf8",
  );

  const baseRoot = extractRuleBlock(baseCss, ":root");
  const appearanceLightRoot = extractRuleBlock(appearanceCss, ":root");
  const darkRoot = extractRuleBlock(appearanceCss, ':root[data-theme="dark"]');

  const focusVisibleBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] :is(button, a, input, select, textarea):focus-visible',
  );
  const activeTabBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] .cover-account-tabs button[aria-selected="true"]',
  );
  const activeGameBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] .grove-games button[aria-pressed="true"]',
  );
  const primaryBtnBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] .button:not(.outline):not(.quiet):not(.exit):not(.light):not(.danger)',
  );
  const primaryHoverBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] :is(.safe-plan-feature .button, .landing-cta > .button):hover:not(:disabled)',
  );
  const exitBtnBlock = extractRuleBlock(appearanceCss, ':root[data-theme="dark"] .button.exit');
  const exitHoverBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] .button.exit:hover',
  );
  const themeToggleBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] .theme-toggle',
  );
  const themeToggleHoverBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] .theme-toggle:hover',
  );
  const bannerBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] :is(.safe-plan-feature, .access-context, .landing-cta)',
  );
  const mapPopupBlock = extractRuleBlock(
    appearanceCss,
    ':root[data-theme="dark"] .mapboxgl-popup-content',
  );

  return {
    light: {
      paper: extractCssVarHex(baseRoot, "--paper"),
      white: extractCssVarHex(baseRoot, "--white"),
      ink: extractCssVarHex(baseRoot, "--ink"),
      olive: extractCssVarHex(baseRoot, "--olive"),
      muted: extractCssVarHex(baseRoot, "--muted"),
      soft: extractCssVarHex(baseRoot, "--soft"),
      workspaceRail: extractCssVarHex(baseRoot, "--workspace-rail"),
      hotlineAccent: extractCssVarHex(baseRoot, "--hotline-accent"),
      controlOutline: extractCssVarHex(appearanceLightRoot, "--control-outline"),
      walkthroughHighlight: extractTsxVarFallbackHex(coachmarkTsx, "--walkthrough-highlight"),
      walkthroughContent: extractTsxVarFallbackHex(coachmarkTsx, "--walkthrough-content"),
    },
    dark: {
      paper: extractCssVarHex(darkRoot, "--paper"),
      white: extractCssVarHex(darkRoot, "--white"),
      soft: extractCssVarHex(darkRoot, "--soft"),
      line: extractCssVarHex(darkRoot, "--line"),
      ink: extractCssVarHex(darkRoot, "--ink"),
      muted: extractCssVarHex(darkRoot, "--muted"),
      olive: extractCssVarHex(darkRoot, "--olive"),
      workspaceRail: extractCssVarHex(darkRoot, "--workspace-rail"),
      hotlineAccent: extractCssVarHex(darkRoot, "--hotline-accent"),
      controlOutline: extractCssVarHex(darkRoot, "--control-outline"),
      walkthroughSurface: extractCssVarHex(darkRoot, "--walkthrough-surface"),
      walkthroughContent: extractCssVarHex(darkRoot, "--walkthrough-content"),
      walkthroughOutline: extractCssVarHex(darkRoot, "--walkthrough-outline"),
      walkthroughAction: extractCssVarHex(darkRoot, "--walkthrough-action"),
      walkthroughOnAction: extractCssVarHex(darkRoot, "--walkthrough-on-action"),
      walkthroughHighlight: extractCssVarHex(darkRoot, "--walkthrough-highlight"),
      focusOutline: extractCssPropHex(focusVisibleBlock, "outline"),
      activeTabBg: extractCssPropHex(activeTabBlock, "background"),
      activeTabColor: extractCssPropHex(activeTabBlock, "color"),
      activeTabBorder: extractCssPropHex(activeTabBlock, "border-color"),
      activeGameBg: extractCssPropHex(activeGameBlock, "background"),
      activeGameColor: extractCssPropHex(activeGameBlock, "color"),
      activeGameBorder: extractCssPropHex(activeGameBlock, "border-color"),
      primaryBtnColor: extractCssPropHex(primaryBtnBlock, "color"),
      primaryHoverBg: extractCssPropHex(primaryHoverBlock, "background"),
      exitBg: extractCssPropHex(exitBtnBlock, "background"),
      exitColor: extractCssPropHex(exitBtnBlock, "color"),
      exitBorder: extractCssPropHex(exitBtnBlock, "border-color"),
      exitHoverBg: extractCssPropHex(exitHoverBlock, "background"),
      themeToggleBg: extractCssPropHex(themeToggleBlock, "background"),
      themeToggleColor: extractCssPropHex(themeToggleBlock, "color"),
      themeToggleBorder: extractCssPropHex(themeToggleBlock, "border-color"),
      themeToggleHoverBg: extractCssPropHex(themeToggleHoverBlock, "background"),
      themeToggleHoverColor: extractCssPropHex(themeToggleHoverBlock, "color"),
      bannerBg: extractCssPropHex(bannerBlock, "background"),
      bannerColor: extractCssPropHex(bannerBlock, "color"),
      mapPopupBg: extractCssPropHex(mapPopupBlock, "background"),
      mapPopupColor: extractCssPropHex(mapPopupBlock, "color"),
      mapPopupBorder: extractCssPropHex(mapPopupBlock, "border"),
    },
  };
}

describe("web theme WCAG 2.1 & colorblind contrast", () => {
  const tokens = loadWebTokens();

  it("keeps light mode text pairs >= 4.5:1 across all color vision simulations", () => {
    const { light } = tokens;
    const surfaces = [
      ["--paper", light.paper],
      ["--white", light.white],
      ["--soft", light.soft],
    ] as const;
    const foregrounds = [
      ["--ink", light.ink],
      ["--muted", light.muted],
      ["--olive", light.olive],
    ] as const;

    for (const [surfaceName, surfaceHex] of surfaces) {
      for (const [fgName, fgHex] of foregrounds) {
        assertCvdContrast(fgHex, surfaceHex, 4.5, `Light ${fgName} on ${surfaceName}`);
      }
    }

    assertCvdContrast(light.white, light.olive, 4.5, "Light primary button --white on --olive");
    assertCvdContrast(
      light.white,
      light.workspaceRail,
      4.5,
      "Light sidebar/rail --white on --workspace-rail",
    );
    assertCvdContrast(
      light.walkthroughContent,
      light.olive,
      4.5,
      "Light walkthrough coachmark content on --olive",
    );
  });

  it("keeps light mode non-text UI pairs >= 3.0:1 across all color vision simulations", () => {
    const { light } = tokens;
    const surfaces = [
      ["--paper", light.paper],
      ["--white", light.white],
      ["--soft", light.soft],
    ] as const;

    assertRedDominant(light.walkthroughHighlight, "Light walkthrough highlight");

    for (const [surfaceName, surfaceHex] of surfaces) {
      assertCvdContrast(
        light.controlOutline,
        surfaceHex,
        3.0,
        `Light --control-outline on ${surfaceName}`,
      );
      assertCvdContrast(
        light.walkthroughHighlight,
        surfaceHex,
        3.0,
        `Light --walkthrough-highlight on ${surfaceName}`,
      );
    }
  });

  it("keeps dark surfaces neutral charcoal with sage accents and >= 4.5:1 text contrast across CVD modes", () => {
    const { dark } = tokens;

    for (const [name, hex] of [
      ["--paper", dark.paper],
      ["--white", dark.white],
      ["--soft", dark.soft],
      ["--workspace-rail", dark.workspaceRail],
    ] as const) {
      const channels = parseHexRgb(hex);
      expect(
        Math.max(...channels) < 0.25,
        `Dark surface ${name} (${hex}) must stay dark`,
      ).toBe(true);
      expect(
        Math.max(...channels) - Math.min(...channels) < 0.06,
        `Dark surface ${name} (${hex}) must stay neutral`,
      ).toBe(true);
    }

    const [oliveR, oliveG, oliveB] = parseHexRgb(dark.olive);
    expect(
      oliveG > oliveR && oliveG > oliveB,
      `Dark accent --olive (${dark.olive}) must be green-dominant`,
    ).toBe(true);

    const surfaces = [
      ["--paper", dark.paper],
      ["--white", dark.white],
      ["--soft", dark.soft],
      ["--workspace-rail", dark.workspaceRail],
      ["banner/feature surface", dark.bannerBg],
    ] as const;
    const foregrounds = [
      ["--ink", dark.ink],
      ["--muted", dark.muted],
      ["--olive", dark.olive],
    ] as const;

    for (const [surfaceName, surfaceHex] of surfaces) {
      for (const [fgName, fgHex] of foregrounds) {
        assertCvdContrast(fgHex, surfaceHex, 4.5, `Dark ${fgName} on ${surfaceName}`);
      }
    }

    assertCvdContrast(dark.bannerColor, dark.bannerBg, 4.5, "Dark banner text on banner background");
    assertCvdContrast(dark.primaryBtnColor, dark.olive, 4.5, "Dark primary button text on --olive");
    assertCvdContrast(
      dark.primaryBtnColor,
      dark.primaryHoverBg,
      4.5,
      "Dark primary button text on hover background",
    );
    assertCvdContrast(dark.activeTabColor, dark.activeTabBg, 4.5, "Dark active tab text");
    assertCvdContrast(dark.activeGameColor, dark.activeGameBg, 4.5, "Dark active Grove game text");
    assertCvdContrast(dark.exitColor, dark.exitBg, 4.5, "Dark Quick Exit button text");
    assertCvdContrast(dark.exitColor, dark.exitHoverBg, 4.5, "Dark Quick Exit hover text");
    assertCvdContrast(dark.themeToggleColor, dark.themeToggleBg, 4.5, "Dark .theme-toggle text");
    assertCvdContrast(
      dark.themeToggleHoverColor,
      dark.themeToggleHoverBg,
      4.5,
      "Dark .theme-toggle hover text",
    );
    assertCvdContrast(
      dark.walkthroughContent,
      dark.walkthroughSurface,
      4.5,
      "Dark walkthrough content on surface",
    );
    assertCvdContrast(
      dark.walkthroughOnAction,
      dark.walkthroughAction,
      4.5,
      "Dark walkthrough action button text",
    );
    assertCvdContrast(dark.mapPopupColor, dark.mapPopupBg, 4.5, "Dark Mapbox popup text");
  });

  it("keeps dark mode non-text UI controls and borders >= 3.0:1 across all color vision simulations", () => {
    const { dark } = tokens;
    const surfaces = [
      ["--paper", dark.paper],
      ["--white", dark.white],
      ["--soft", dark.soft],
      ["--workspace-rail", dark.workspaceRail],
      ["banner/feature surface", dark.bannerBg],
    ] as const;

    // The dark walkthrough uses the olive accent; contrast checks below apply independently of hue.

    for (const [surfaceName, surfaceHex] of surfaces) {
      assertCvdContrast(
        dark.controlOutline,
        surfaceHex,
        3.0,
        `Dark --control-outline on ${surfaceName}`,
      );
    }

    for (const [surfaceName, surfaceHex] of [
      ["--paper", dark.paper],
      ["--white", dark.white],
      ["--soft", dark.soft],
      ["--workspace-rail", dark.workspaceRail],
    ] as const) {
      assertCvdContrast(
        dark.focusOutline,
        surfaceHex,
        3.0,
        `Dark :focus-visible outline on ${surfaceName}`,
      );
    }

    assertCvdContrast(
      dark.walkthroughOutline,
      dark.walkthroughSurface,
      3.0,
      "Dark --walkthrough-outline on --walkthrough-surface",
    );

    for (const [surfaceName, surfaceHex] of [
      ["--paper", dark.paper],
      ["--white", dark.white],
      ["--soft", dark.soft],
      ["--walkthrough-surface", dark.walkthroughSurface],
    ] as const) {
      assertCvdContrast(
        dark.walkthroughHighlight,
        surfaceHex,
        3.0,
        `Dark --walkthrough-highlight on ${surfaceName}`,
      );
    }

    for (const [surfaceName, surfaceHex] of [
      ["--workspace-rail", dark.workspaceRail],
      ["--paper", dark.paper],
    ] as const) {
      assertCvdContrast(
        dark.activeTabBorder,
        surfaceHex,
        3.0,
        `Dark active tab border on ${surfaceName}`,
      );
      assertCvdContrast(
        dark.activeGameBorder,
        surfaceHex,
        3.0,
        `Dark active Grove game border on ${surfaceName}`,
      );
      assertCvdContrast(
        dark.exitBorder,
        surfaceHex,
        3.0,
        `Dark Quick Exit border on ${surfaceName}`,
      );
      assertCvdContrast(
        dark.themeToggleBorder,
        surfaceHex,
        3.0,
        `Dark .theme-toggle border on ${surfaceName}`,
      );
    }

    assertCvdContrast(dark.mapPopupBorder, dark.paper, 3.0, "Dark Mapbox popup border on --paper");
  });

  it("keeps the hotline name accented underline >= 4.5:1 across CVD modes in both themes", () => {
    const { light, dark } = tokens;

    assertCvdContrast(light.hotlineAccent, light.white, 4.5, "Light --hotline-accent on --white");
    assertCvdContrast(light.hotlineAccent, light.paper, 4.5, "Light --hotline-accent on --paper");
    assertCvdContrast(dark.hotlineAccent, dark.white, 4.5, "Dark --hotline-accent on --white");
    assertCvdContrast(dark.hotlineAccent, dark.paper, 4.5, "Dark --hotline-accent on --paper");

    const hotlinesTsx = readFileSync(
      resolve(process.cwd(), "src/users/shared/safe_app/HotlinesPage.tsx"),
      "utf8",
    );
    const safeAppCss = readFileSync(resolve(process.cwd(), "src/styles/safe-app.css"), "utf8");
    const hotlineRule = extractRuleBlock(safeAppCss, ".hotline-name");

    expect(hotlinesTsx).toContain('className="hotline-name"');
    expect(hotlineRule).toContain("text-decoration-line: underline;");
    expect(hotlineRule).toContain("text-decoration-color: var(--hotline-accent);");
  });
});
