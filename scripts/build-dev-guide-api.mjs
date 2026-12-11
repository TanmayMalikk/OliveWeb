// Contains the script that rebuilds the Kotlin API pages of the developer guide from KDoc with Dokka.
//
// Usage:
//   node scripts/build-dev-guide-api.mjs            run Gradle, then copy the Markdown into the guide
//   node scripts/build-dev-guide-api.mjs --copy     only copy output from an earlier Gradle run
//
// Dokka reads the KDoc comments in the Kotlin sources and writes Markdown for each module. The guide
// (website/dev-guide/app.js) renders those pages, so the KDoc in the code is the only source for the
// Android, OCR and Wear OS API reference. The web and backend references are still JSON files.
import { spawnSync } from "node:child_process";
import { cpSync, existsSync, mkdirSync, readdirSync, rmSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const guideDocs = join(root, "website", "dev-guide", "docs");

const modules = [
  { project: "app", target: join(guideDocs, "2-android-app", "2.4-android-api") },
  { project: "ppocr-sdk", target: join(guideDocs, "4-on-device-ocr", "4.2-ocr-api") },
  { project: "wear", target: join(guideDocs, "5-wear-os", "5.2-wear-api") },
];

function findJdk() {
  if (process.env.JAVA_HOME) return process.env.JAVA_HOME;
  const studio = "C:/Program Files/Android/Android Studio/jbr";
  return existsSync(studio) ? studio : undefined;
}

function runGradle() {
  const wrapper = process.platform === "win32" ? ".\\gradlew.bat" : "./gradlew";
  const tasks = modules.map((m) => `:${m.project}:dokkaGenerateMarkdown`);
  // The release signing check only guards release builds, so documentation skips it.
  const args = [...tasks, "-x", ":app:verifyReleaseConfiguration"];
  const env = { ...process.env };
  const jdk = findJdk();
  if (jdk) env.JAVA_HOME = jdk;
  const result = spawnSync(wrapper, args, { cwd: root, env, stdio: "inherit", shell: process.platform === "win32" });
  if (result.status !== 0) {
    console.error("Gradle failed, so the guide pages were not updated.");
    process.exit(result.status ?? 1);
  }
}

function copyOutput() {
  for (const { project, target } of modules) {
    const source = join(root, project, "build", "dokka", "markdown");
    if (!existsSync(source)) {
      console.error(`No Dokka output for ${project}. Run without --copy first.`);
      process.exit(1);
    }
    rmSync(target, { recursive: true, force: true });
    mkdirSync(target, { recursive: true });
    cpSync(source, target, { recursive: true });
    const count = readdirSync(target, { recursive: true }).filter((name) => String(name).endsWith(".md")).length;
    console.log(`${project}: ${count} pages -> ${target.replace(root, ".")}`);
  }
}

if (!process.argv.includes("--copy")) runGradle();
copyOutput();
