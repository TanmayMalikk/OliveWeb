import { expect, test } from "./coverageFixture";

for (const mode of ["LIGHT", "DARK"] as const) {
  test(`${mode} appearance keeps rendered text contrast under color-vision simulations`, async ({ page }) => {
    await page.addInitScript(value => localStorage.setItem("olive-appearance", value), mode);
    for (const route of ["/get", "/tests/appearance.html", "/tests/appearance.html?walkthrough=1"]) {
      await page.goto(route);
      await expect(page.locator("html")).toHaveAttribute("data-theme", mode.toLowerCase());
      await expect(page.getByRole("heading").first()).toBeVisible();
      const failures = await page.evaluate(() => {
        const matrices = [
          [[1,0,0],[0,1,0],[0,0,1]],
          [[.152286,1.052583,-.204868],[.114503,.786281,.099216],[-.003882,-.048116,1.051998]],
          [[.367322,.860646,-.227968],[.280085,.672501,.047413],[-.011820,.042940,.968881]],
          [[1.255528,-.076749,-.178779],[-.078411,.930809,.147602],[.004733,.691367,.303900]],
          [[.2126,.7152,.0722],[.2126,.7152,.0722],[.2126,.7152,.0722]],
        ];
        const parse = (value: string) => (value.match(/[\d.]+/g) || []).map(Number);
        const luminance = (rgb: number[], matrix: number[][]) => {
          const linear = rgb.slice(0, 3).map(v => v / 255).map(v => v <= .04045 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4);
          const simulated = matrix.map(row => Math.min(1, Math.max(0, row.reduce((sum, coefficient, i) => sum + coefficient * linear[i], 0))));
          return simulated[0] * .2126 + simulated[1] * .7152 + simulated[2] * .0722;
        };
        const failures: string[] = [];
        for (const element of document.querySelectorAll<HTMLElement>("h1,h2,h3,p,a,button,label,legend,input")) {
          if (!element.getClientRects().length) continue;
          const style = getComputedStyle(element);
          if (style.opacity === "0") continue;
          let ancestor: HTMLElement | null = element;
          let background = [255,255,255];
          while (ancestor) {
            const candidate = parse(getComputedStyle(ancestor).backgroundColor);
            if (candidate.length >= 3 && (candidate.length === 3 || candidate[3] >= .99)) { background = candidate; break; }
            ancestor = ancestor.parentElement;
          }
          const foreground = parse(style.color);
          const minimum = parseFloat(style.fontSize) >= 24 || (parseFloat(style.fontSize) >= 18.66 && parseInt(style.fontWeight) >= 700) ? 3 : 4.5;
          matrices.forEach((matrix, simulation) => {
            const a = luminance(foreground, matrix), b = luminance(background, matrix);
            const ratio = (Math.max(a,b) + .05) / (Math.min(a,b) + .05);
            if (ratio + .01 < minimum) failures.push(`${element.tagName} ${element.textContent?.trim().slice(0,40)} simulation ${simulation}: ${ratio.toFixed(2)}`);
          });
        }
        return failures;
      });
      expect(failures).toEqual([]);
    }
  });
}

test("appearance pull chain works on public cover and download pages too", async ({ page }) => {
  await page.emulateMedia({ colorScheme: "light" });
  await page.goto("/");
  await expect(page.getByTestId("appearance-pull-chain")).toBeVisible();
  await page.getByTestId("appearance-pull-chain").click();
  await expect(page.locator("html")).toHaveAttribute("data-theme", "dark");

  await page.goto("/get");
  const downloadPullChain = page.getByTestId("appearance-pull-chain");
  await expect(downloadPullChain).toBeVisible();
  await expect(downloadPullChain).toHaveAttribute("aria-pressed", "true");
  await downloadPullChain.click();
  await expect(page.locator("html")).toHaveAttribute("data-theme", "light");
});

test("appearance control persists and follows live system changes", async ({ page }) => {
  await page.emulateMedia({colorScheme: "light"});
  await page.goto("/tests/appearance.html");
  const pullChain = page.getByTestId("appearance-pull-chain");
  await pullChain.click();
  await expect(page.locator("html")).toHaveAttribute("data-theme", "dark");
  await expect(pullChain).toHaveAttribute("aria-pressed", "true");
  await page.reload();
  await expect(page.locator("html")).toHaveAttribute("data-theme", "dark");
  await expect(pullChain).toHaveAttribute("aria-pressed", "true");
  await page.evaluate(() => localStorage.removeItem("olive-appearance"));
  await page.reload();
  await page.emulateMedia({colorScheme: "light"});
  await expect(page.locator("html")).toHaveAttribute("data-theme", "light");
  await page.emulateMedia({colorScheme: "dark"});
  await expect(page.locator("html")).toHaveAttribute("data-theme", "dark");
});

test("input and outline-button boundaries remain visible in both themes", async ({page}) => {
  for (const mode of ["LIGHT", "DARK"]) {
    await page.addInitScript(value => localStorage.setItem("olive-appearance", value), mode);
    await page.goto("/tests/appearance.html");
    await expect(page.getByRole("heading").first()).toBeVisible();
    const failures = await page.evaluate(() => {
      const rgb = (value: string) => (value.match(/[\d.]+/g) || []).map(Number);
      const luminance = (color: number[]) => color.slice(0,3).map(value => value / 255)
        .map(value => value <= .04045 ? value / 12.92 : ((value + .055) / 1.055) ** 2.4)
        .reduce((sum,value,index) => sum + value * [.2126,.7152,.0722][index],0);
      const failures: string[] = [];
      for (const element of document.querySelectorAll<HTMLElement>('input:not([type="radio"]),.button.outline,.btn.outline')) {
        const style = getComputedStyle(element);
        const border = luminance(rgb(style.borderTopColor));
        let ancestor = element.parentElement;
        while (ancestor) {
          const background = rgb(getComputedStyle(ancestor).backgroundColor);
          if (background.length >= 3 && (background.length === 3 || background[3] >= .99)) {
            const surface = luminance(background);
            const ratio = (Math.max(border,surface) + .05) / (Math.min(border,surface) + .05);
            if (ratio < 3) failures.push(`${element.tagName}: ${ratio.toFixed(2)}`);
            break;
          }
          ancestor = ancestor.parentElement;
        }
      }
      return failures;
    });
    expect(failures).toEqual([]);
  }
});
