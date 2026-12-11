// Contains the script that turns the web and backend API data files into the developer guide pages.
//
// Usage: node scripts/build-dev-guide-js-api.mjs
//
// Dokka cannot read JavaScript or TypeScript, so website/dev-guide/data/web-api.json and backend-api.json
// hold those references. This script writes them as Markdown in the same layout as the Dokka pages
// (package, then file, then members), so every API page in the guide looks the same.
import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const guide = join(root, "website", "dev-guide");

const pages = [
  {
    source: join(guide, "data", "web-api.json"),
    target: join(guide, "docs", "3-web-portal", "3.2-web-api.md"),
    title: "Web Classes & Functions",
  },
  {
    source: join(guide, "data", "backend-api.json"),
    target: join(guide, "docs", "6-backend-data", "6.3-backend-api.md"),
    title: "Backend & VoIP Classes & Functions",
  },
];

const escapeHtml = (text) => text.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
const cell = (text) => String(text ?? "").replace(/\s*\n\s*/g, " ").replace(/\|/g, "\\|").trim();
const plain = (text) => String(text ?? "").replace(/\s*\n\s*/g, " ").trim();

function entryMarkdown(entry, level) {
  const out = [`${"#".repeat(Math.min(level, 6))} ${entry.name}`, ""];
  if (entry.syntax) {
    // The guide reads the return type from the end of the signature, as it does for Kotlin.
    const shownReturn = entry.entryKind === "function" && entry.returnType && !["void", "Inferred", "Unit"].includes(entry.returnType) ? `: ${plain(entry.returnType)}` : "";
    out.push(`<p class="dokka-signature"><code>${escapeHtml(plain(entry.syntax) + shownReturn)}</code></p>`, "");
  }
  if (entry.description) out.push(plain(entry.description), "");
  if (entry.params?.length) {
    out.push("**Parameters**", "", "| | |", "|---|---|");
    for (const raw of entry.params) {
      // Some data entries keep the type inside the name ("message: string"), so pull it out here.
      const inline = raw.name.match(/^([^:?]+\??)\s*:\s*(.+)$/);
      const param = inline && (!raw.type || raw.type === "Any") ? { ...raw, name: inline[1].trim(), type: inline[2].trim() } : { ...raw };
      // The data holds some guessed types. Drop the ones the signature contradicts so the page reads them from it.
      const bare = param.name.replace(/\?$/, "");
      const signature = entry.syntax || "";
      const typedInSignature = new RegExp(`\\b${bare}\\??\\s*:`).test(signature);
      if (param.type === "Any" || (!typedInSignature && new RegExp(`\\b${bare}\\s*=`).test(signature))) param.type = "";
      if (param.type === "()") param.type = "";
      if (param.defaultValue && /^[>)]/.test(param.defaultValue.trim())) param.defaultValue = "";
      const type = param.type ? `\`${cell(param.type)}\`` : "";
      const fallback = param.defaultValue ? ` Default \`${cell(param.defaultValue)}\`.` : "";
      const detail = [type, cell(param.description)].filter(Boolean).join(" ");
      out.push(`| \`${cell(param.name)}\` | ${detail}${fallback} |`);
    }
    out.push("");
  }
  const returns = plain(entry.returns);
  if (entry.entryKind === "function" && returns && entry.name !== "constructor") {
    out.push("**Return**", "", returns, "");
  }
  return out.join("\n");
}

for (const page of pages) {
  const data = JSON.parse(readFileSync(page.source, "utf8"));
  const stats = data.stats || {};
  const out = [`# ${page.title}`, ""];
  if (data.intro) out.push(plain(data.intro), "");
  out.push(
    `Dokka only reads Kotlin, so this page is not Dokka output. It is built by \`scripts/build-dev-guide-js-api.mjs\` from \`website/dev-guide/data/${page.source.split(/[\\\\/]/).pop()}\`, which was written from the JavaScript and TypeScript sources.`,
    "",
    `This reference lists ${stats.groups ?? data.groups.length} groups, ${stats.files ?? ""} files, ${stats.types ?? ""} types and ${stats.functions ?? ""} functions.`.replace(/ {2,}/g, " "),
    ""
  );
  for (const group of data.groups) {
    out.push(`## ${group.title}`, "");
    if (group.subtitle) out.push(plain(group.subtitle), "");
    for (const file of group.files) {
      out.push(`### ${file.fileName}`, "", `<p class="dokka-signature"><code>${escapeHtml(file.path)}</code></p>`, "");
      if (file.summary) out.push(plain(file.summary), "");
      const typeNames = new Set(file.types.map((type) => type.name));
      const nested = new Map();
      const loose = [];
      for (const fn of file.functions) {
        const owner = fn.enclosingType && typeNames.has(fn.enclosingType) ? fn.enclosingType : null;
        if (owner) nested.set(owner, [...(nested.get(owner) || []), fn]);
        else loose.push(fn);
      }
      for (const type of file.types) {
        out.push(entryMarkdown(type, 4));
        for (const fn of nested.get(type.name) || []) out.push(entryMarkdown(fn, 5));
      }
      for (const fn of loose) out.push(entryMarkdown(fn, 4));
    }
  }
  mkdirSync(dirname(page.target), { recursive: true });
  writeFileSync(page.target, out.join("\n").replace(/\n{3,}/g, "\n\n"));
  console.log(`${page.title}: ${page.target.replace(root, ".")}`);
}
