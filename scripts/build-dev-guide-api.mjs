// Contains the script that rebuilds the Kotlin API pages of the developer guide from KDoc with Dokka.
//
// Usage:
//   node scripts/build-dev-guide-api.mjs            run Gradle, then rebuild the guide pages
//   node scripts/build-dev-guide-api.mjs --copy     only rebuild the pages from an earlier Gradle run
//
// Dokka reads the KDoc comments in the Kotlin sources and writes one Markdown page per package, class and
// member. This script merges them into one page per module (packages, then classes, then their members),
// so Android, OCR and Wear OS each read as a single reference page in the guide. The KDoc in the code is
// the only source for those pages. The web and backend references are still JSON files.
import { spawnSync } from "node:child_process";
import { existsSync, mkdirSync, readFileSync, readdirSync, rmSync, statSync, writeFileSync } from "node:fs";
import { dirname, join, posix, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const guideDocs = join(root, "website", "dev-guide", "docs");

const modules = [
  {
    project: "app",
    slug: "android-api",
    title: "Android Classes & Functions",
    target: join(guideDocs, "2-android-app", "2.4-android-api.md"),
  },
  {
    project: "ppocr-sdk",
    slug: "ocr-api",
    title: "OCR Classes & Functions",
    target: join(guideDocs, "4-on-device-ocr", "4.2-ocr-api.md"),
  },
  {
    project: "wear",
    slug: "wear-api",
    title: "Wear OS Classes & Functions",
    target: join(guideDocs, "5-wear-os", "5.2-wear-api.md"),
  },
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

// Summary tables that list members the merged page already shows in full.
const isSummarySection = (title) => /(constructors|types|functions|properties|entries|packages|inheritors)$/i.test(title);

function titleOf(text) {
  const match = text.match(/^# (.+)$/m);
  return match ? match[1].trim() : "";
}

// Reads one Dokka page and returns its body without the breadcrumb, the title and the summary tables.
function pageBody(text, headingLevel) {
  const lines = text.replace(/\r\n/g, "\n").split("\n");
  if (lines[0]?.startsWith("//[")) lines.shift();
  const body = [];
  let skipping = false;
  let seenTitle = false;
  for (const line of lines) {
    if (!seenTitle && line.startsWith("# ")) {
      seenTitle = true;
      continue;
    }
    const heading = line.match(/^(#{2,6}) (.+)$/);
    if (heading) {
      skipping = isSummarySection(heading[2].trim());
      if (!skipping) body.push(`**${heading[2].trim()}**`);
      continue;
    }
    if (!skipping) body.push(line);
  }
  void headingLevel;
  return body
    .join("\n")
    .replace(/^\[release\]\\\n/gm, "")
    .replace(/\[release\]<br>/g, "")
    .replace(/^release$/gm, "")
    .replace(/\n{3,}/g, "\n\n")
    .trim();
}

// Reads what a Dokka page documents from the first line of its signature (class, fun, val, constructor).
function kindOf(text) {
  const lines = text.replace(/\r\n/g, "\n").split("\n");
  const start = lines.findIndex((line) => line.startsWith("# "));
  for (const line of lines.slice(start + 1)) {
    const trimmed = line.trim();
    if (!trimmed || trimmed === "[release]\\") continue;
    const head = trimmed.replace(/\[([^\]]*)\]\([^)]*\)/g, "$1").split("(")[0];
    const match = head.match(/\b(class|interface|object|fun|val|var|constructor|typealias)\b/);
    return match ? match[1] : "";
  }
  return "";
}
const isTypeKind = (kind) => ["class", "interface", "object"].includes(kind);

const plural = (n, one, many = `${one}s`) => `${n} ${n === 1 ? one : many}`;

function buildModulePage(module) {
  const source = join(root, module.project, "build", "dokka", "markdown");
  if (!existsSync(source)) {
    console.error(`No Dokka output for ${module.project}. Run without --copy first.`);
    process.exit(1);
  }
  const files = readdirSync(source, { recursive: true })
    .map((name) => String(name).split("\\").join("/"))
    .filter((name) => name.endsWith(".md"));
  const fileSet = new Set(files);
  const read = (path) => readFileSync(join(source, path), "utf8");

  // Every page gets an anchor so links between pages become links inside the merged page.
  const anchors = new Map();
  const usedAnchors = new Set();
  const anchorFor = (path, title) => {
    const parts = path.replace(/\.md$/, "").split("/");
    const base = (title || parts[parts.length - 1]).replace(/[^A-Za-z0-9_.$-]/g, "");
    let id = `api-${base}`;
    for (let n = 2; usedAnchors.has(id); n += 1) id = `api-${base}-${n}`;
    usedAnchors.add(id);
    anchors.set(path, id);
    return id;
  };

  const sections = [];
  const counts = { packages: 0, types: 0, members: 0 };
  const children = (dir) => {
    const prefix = dir === "" ? "" : `${dir}/`;
    const dirs = new Set();
    const members = [];
    for (const file of files) {
      if (!file.startsWith(prefix)) continue;
      const rest = file.slice(prefix.length);
      if (rest.includes("/")) dirs.add(rest.split("/")[0]);
      else if (rest !== "index.md") members.push(file);
    }
    return { dirs: [...dirs], members };
  };
  const sortByTitle = (list, titleFor) => list.map((item) => [titleFor(item), item]).sort((a, b) => a[0].localeCompare(b[0]));

  const walk = (dir, level) => {
    const index = `${dir}/index.md`;
    const title = level === 2 ? posix.basename(dir) : titleOf(read(index));
    const id = anchorFor(index, title);
    const heading = "#".repeat(Math.min(level, 6));
    sections.push({ id, heading: `${heading} ${title}`, body: pageBody(read(index)), path: index });
    if (level === 2) counts.packages += 1;
    else counts.types += 1;
    const { dirs, members } = children(dir);
    for (const [memberTitle, file] of sortByTitle(members, (f) => titleOf(read(f)))) {
      // The guide lists classes and functions only, so properties and constructors are left out.
      if (kindOf(read(file)) !== "fun") continue;
      // values, valueOf and entries are generated for every enum and say the same thing each time.
      if (["values", "valueOf", "entries"].includes(memberTitle) && /enum/i.test(read(file))) continue;
      const memberId = anchorFor(file, `${title}.${memberTitle}`);
      sections.push({
        id: memberId,
        heading: `${"#".repeat(Math.min(level + 1, 6))} ${memberTitle}`,
        body: pageBody(read(file)),
        path: file,
      });
      counts.members += 1;
    }
    for (const [, child] of sortByTitle(dirs, (d) => titleOf(read(`${dir}/${d}/index.md`)))) {
      if (!isTypeKind(kindOf(read(`${dir}/${child}/index.md`)))) continue;
      walk(`${dir}/${child}`, level + 1);
    }
  };

  const moduleDir = children("").dirs[0];
  const packageDirs = children(moduleDir).dirs;
  for (const [, packageDir] of sortByTitle(packageDirs, (d) => d)) {
    walk(`${moduleDir}/${packageDir}`, 2);
  }

  // Links to pages the guide leaves out (properties, constructors) become plain text.
  const resolveLinks = (text, fromPath) =>
    text.replace(/\[((?:[^\[\]]|\[[^\]]*\])*)\]\(([^)\s]+)\)/g, (whole, label, link) => {
      if (/^[a-z]+:/i.test(link) || link.startsWith("#")) return whole;
      const [path] = link.split("#");
      const target = posix.normalize(posix.join(posix.dirname(fromPath), path));
      const id = anchors.get(target);
      return id ? `[${label}](#/${module.slug}#${id})` : label;
    });

  const out = [
    `# ${module.title}`,
    "",
    `This reference is generated by Dokka from the KDoc comments in \`${module.project}/\`. It lists ${plural(counts.packages, "package")}, ${plural(counts.types, "class", "classes")} and objects, and ${plural(counts.members, "function")}. Private and internal declarations are included, and properties and constructors are left out.`,
    "",
  ];
  for (const section of sections) {
    out.push(`<a id="${section.id}"></a>`, "", section.heading, "", resolveLinks(section.body, section.path), "");
  }
  mkdirSync(dirname(module.target), { recursive: true });
  writeFileSync(module.target, out.join("\n").replace(/\n{3,}/g, "\n\n"));
  const kb = Math.round(statSync(module.target).size / 1024);
  console.log(`${module.project}: ${counts.packages} packages, ${counts.types} types, ${counts.members} members -> ${module.target.replace(root, ".")} (${kb} KB)`);
}

if (!process.argv.includes("--copy")) runGradle();
for (const module of modules) buildModulePage(module);
