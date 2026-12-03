import { test, expect, type Page } from "./coverageFixture";
import AxeBuilder from "@axe-core/playwright";

async function openPopulatedPanel(page: Page, role: string, panel: string) {
  await page.route("**/__test_safety_plan?*", async route => {
    const response = await route.fetch({url:new URL("/",route.request().url()).href});
    await route.fulfill({response,body:(await response.text()).replace("/src/main.tsx","/tests/safetyPlanFixture.tsx")});
  });
  await page.route(/\/src\/services\/(AccountService|SafetyPlanService|MessagingService|MediaService|SharedPrivateEntryService|OrganizationSupportService)\.ts(?:\?|$)/, route =>
    route.fulfill({status:307,headers:{location:"/tests/safetyPlanBindings.ts"}}));
  await page.route(/\/src\/session\/SessionProvider\.tsx(?:\?|$)/, route => route.fulfill({status:307,headers:{location:"/tests/safetyPlanBindings.ts"}}));
  await page.route(/\/src\/users\/admin\/AdminAccountApi\.ts(?:\?|$)/, route => route.fulfill({status:307,headers:{location:"/tests/adminAccountsBackend.ts"}}));
  await page.route(/\/src\/services\/FriendInviteService\.ts(?:\?|$)/, route => route.fulfill({status:307,headers:{location:"/tests/socialBackend.ts"}}));
  await page.goto("/__test_safety_plan?"+new URLSearchParams({role,panel}));
}
const password = "Test-password1!";
async function onboard(page: Page, pin = "123456", username = "contrast_tester") {
  await page.goto("/account/create");
  await page.getByLabel("Username", { exact: true }).fill(username);
  await page.getByLabel("Password", { exact: true }).fill(password);
  await page.getByLabel("Confirm password", { exact: true }).fill(password);
  await page
    .getByRole("button", { name: "Create account", exact: true })
    .click();
  await expect(
    page.getByRole("heading", { name: "Set up your profile" }),
  ).toBeVisible();
  await expect(page.getByLabel("Language", { exact: true })).toHaveCount(0);
  await page.getByLabel("Full name", { exact: true }).fill("Test Person");
  await page.getByRole("button", { name: "Choose date of birth" }).click();
  const picker = page.getByRole("dialog", { name: "Choose date of birth" });
  await picker.getByRole("button", { name: "2006–1997", exact: true }).click();
  await picker.getByRole("button", { name: "2000", exact: true }).click();
  await picker.getByRole("button", { name: "January", exact: true }).click();
  await picker.getByRole("button", { name: "2", exact: true }).click();
  await page.getByLabel("City", { exact: true }).fill("Edmonton");
  await page.getByRole("button", { name: "Continue", exact: true }).click();
  await page
    .getByLabel("Trigger word or phrase", { exact: true })
    .fill("moon garden");
  await page.getByLabel("Browser PIN", { exact: true }).fill(pin);
  await page.getByLabel("Confirm PIN", { exact: true }).fill(pin);
  await page.getByRole("button", { name: "Open my everyday app" }).click();
  await expect(
    page.getByRole("heading", { name: "Your own doorway." }),
  ).toBeVisible();
  const link = await page
    .getByRole("textbox", { name: "Your personal entry link" })
    .inputValue();
  expect(link).toMatch(/\/entry#[A-Za-z0-9_-]{43}$/);
  return link;
}
async function unlock(page: Page, link: string) {
  await page.goto(link);
  await expect(page.getByLabel("Browser PIN", { exact: true })).toBeVisible();
  await expect(page).toHaveURL(/\/$/);
  await page.getByLabel("Browser PIN", { exact: true }).fill("123456");
  await page.getByRole("button", { name: "Unlock", exact: true }).click();
  await expect(
    page.getByRole("heading", { name: "Your Safe Space" }),
  ).toBeVisible();
}
for (const mode of ["LIGHT", "DARK"] as const) {
  test(`${mode} real public and private pages have no text contrast violations`, async ({page}, info) => {
    test.setTimeout(180000);
    await page.addInitScript(value => localStorage.setItem("olive-appearance", value), mode);
    const failures: unknown[] = [];
    const audit = async (name: string) => {
      const result = await new AxeBuilder({page}).withRules(["color-contrast"]).analyze();
      for (const violation of result.violations) for (const node of violation.nodes) failures.push({page:name, target:node.target, summary:node.failureSummary});
    };
    for (const width of [390, 1280]) {
      await page.setViewportSize({width,height:844});
      for (const path of ["/", "/account", "/account/create", "/account/sign-in", "/admin", "/get", "/cover/daily-digest", "/cover/fitness"]) {
        await page.goto(path);
        await expect(page.locator("h1,h2").first()).toBeVisible();
        await audit(`${path}/${width}px`);
      }
    }
    const link = await onboard(page, "123456", `contrast_${mode.toLowerCase()}`);
    await unlock(page, link);
    const skip = page.getByTestId("walkthrough-tour-skip");
    if (await skip.isVisible()) await skip.click();
    const navigation = page.getByRole("navigation", {name:"Safe Space navigation"});
    await navigation.getByRole("button", {name:"Settings", exact:true}).click();
    await page.getByLabel("Idle lock delay").selectOption("450");
    for (const section of ["Home", "Notes & incidents", "Friends & messages", "Safety plan", "Trusted contacts", "Documents", "Location", "Staff help", "Hotlines", "My profile", "Settings", "Account activity", "Walkthrough"]) {
      await navigation.getByRole("button", {name:section, exact:true}).click();
      await page.waitForTimeout(200);
      await audit(section);
      const action = page.locator('.button:not(:disabled), .btn:not(:disabled)').first();
      if (await action.isVisible()) { await action.hover(); await audit(`${section}/hover`); }
      const input = page.locator('input:not(:disabled):not([type="hidden"])').first();
      if (await input.isVisible()) { await input.focus(); await audit(`${section}/focus`); }
      if (section === "Settings") {
        const replace = page.getByRole("button", {name:"Create a replacement link", exact:true});
        if (await replace.isVisible()) {
          await replace.click();
          await audit("Settings/replacement-dialog");
          await page.getByRole("button", {name:"Keep current link",exact:true}).click();
        }
      }
    }
    for (const [role, panel] of [["owner","safety"],["owner","notes"],["owner","messages"],["owner","documents"],["owner","location"],["admin","admin"],["staff","staff-office"],["staff","staff"],["staff","inbox"]]) {
      await openPopulatedPanel(page,role,panel);
      await page.locator("#root > *").first().waitFor();
      await audit(`${role}/${panel}`);
      if (panel === "messages") {
        await page.getByRole("button", {name:"Invite",exact:true}).click();
        await expect(page.getByRole("dialog", {name:"Invite someone"})).toBeVisible();
        await audit(`${role}/messages/invite-dialog`);
        await page.getByRole("button", {name:"Close dialog",exact:true}).click();
        await page.getByLabel("Have an invite code? (optional)", {exact:true}).fill("ExpiredCode");
        await page.getByRole("button", {name:"Add connection",exact:true}).click();
        await expect(page.getByRole("alert")).toBeVisible();
        await audit(`${role}/messages/error`);
      }
      if (panel === "admin") {
        await page.getByRole("navigation", {name:"Administrator workspace"}).getByRole("button", {name:"Accounts",exact:true}).click();
        await audit("admin/accounts");
        await page.getByRole("button", {name:"Create account",exact:true}).click();
        await expect(page.getByRole("dialog", {name:"Create a managed account"})).toBeVisible();
        await audit("admin/create-account-dialog");
      }
    }
    await info.attach("contrast-findings", {body:JSON.stringify(failures,null,2),contentType:"application/json"});
    expect(failures).toEqual([]);
  });
}
