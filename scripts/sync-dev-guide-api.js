#!/usr/bin/env node
/*
 * Keeps the Kotlin API reference files of the developer guide in step with the source code.
 *
 *   website/dev-guide/docs/**\/{android,wear,ocr}-api.json
 *
 * Each file lists, per source file, the public classes/interfaces/objects ("types") and the
 * functions. This tool reads the Kotlin files named in the JSON ("path" fields) and:
 *
 *   --check (default)  Reports drift and exits with code 1 if there is any:
 *                        removed   JSON entry whose declaration no longer exists in the source
 *                        changed   JSON entry whose signature no longer matches the source
 *                        missing   top-level type or companion function that has no JSON entry
 *   --refresh-text     Re-reads the KDoc of every entry that already exists and copies its description,
 *                      parameter notes and return note into the JSON when they differ. KDoc is the source
 *                      of truth, so rewording a comment in Kotlin and running this updates the page text.
 *                      Entries without KDoc keep their current text.
 *   --write            Appends the "missing" entries (description and parameter text come from the
 *                      declaration's KDoc, or stay empty), then recomputes "stats".
 *
 * It never edits or deletes existing entries, so hand-written descriptions, file summaries and group
 * subtitles are kept. "removed" and "changed" are reported only; fix them by hand.
 * Files in new folders are not added automatically because a group needs a hand-written subtitle.
 *
 * Usage:  node scripts/sync-dev-guide-api.js [--check|--write|--refresh-text] [android|wear|ocr ...]
 * No dependencies; Node 18+.
 */
"use strict";
const fs = require("fs");
const path = require("path");

const repoRoot = path.resolve(__dirname, "..");
const docsRoot = path.join(repoRoot, "website", "dev-guide", "docs");
const KINDS = ["android", "wear", "ocr"];

const args = process.argv.slice(2);
const write = args.includes("--write");
const refreshText = args.includes("--refresh-text");
const wanted = args.filter((a) => KINDS.includes(a));
const kinds = wanted.length ? wanted : KINDS;

function findJson(kind) {
  const hits = [];
  (function walk(dir) {
    for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
      const p = path.join(dir, e.name);
      if (e.isDirectory()) walk(p);
      else if (e.name.endsWith(`${kind}-api.json`)) hits.push(p);
    }
  })(docsRoot);
  return hits[0];
}

const DECL = /^([ \t]*)((?:(?:public|internal|protected|private|open|abstract|sealed|data|enum|inline|value|annotation|override|suspend|operator|infix|tailrec|external|const|fun|companion)\s+)*)(fun|class|object|interface)\s+(?:<[^>]*>\s*)?((?:[\w.<>?,\s*]+?\.)?(\w+))/gm;

const blankComments = (src) => src.replace(/\/\*[\s\S]*?\*\//g, (m) => m.replace(/[^\n]/g, " "));
const norm = (s) => s.replace(/\s+/g, "").replace(/,\)/g, ")").replace(/,}/g, "}");

/** True when the line break at `i` ends a declaration that has no body (interface members). */
function endsDeclaration(src, i) {
  const before = src.slice(Math.max(0, i - 200), i).replace(/\s+$/, "");
  if (/[,(:=<]$/.test(before)) return false;
  const next = src.slice(i + 1).match(/^\s*(\S+)/);
  if (!next) return true;
  return /^(\/\*|\/\/|\}|@|(?:fun|val|var|suspend|private|internal|public|protected|override|abstract|open|class|interface|object|companion|enum|data|sealed|operator|inline)\b)/.test(next[1]);
}

/** Text from `start` up to the first `{` or `=` outside parentheses. */
function header(src, start) {
  let depth = 0;
  let i = start;
  for (; i < src.length; i++) {
    const c = src[i];
    if (c === "(" || c === "[") depth++;
    else if (c === ")" || c === "]") depth--;
    else if (depth === 0 && c === "\n" && endsDeclaration(src, i)) break;
    else if (depth === 0 && (c === "{" || (c === "=" && !"=!<>".includes(src[i - 1]) && src[i + 1] !== "="))) break;
  }
  return { text: src.slice(start, i), terminator: src[i] };
}

/** KDoc block directly above `index` (annotations in between are skipped). */
function kdocAbove(src, index) {
  const before = src.slice(0, index).replace(/(\s*@\w+(\([^)]*\))?)*\s*$/, "").replace(/\s+$/, "");
  if (!before.endsWith("*/")) return null;
  const start = before.lastIndexOf("/**");
  if (start < 0) return null;
  const lines = before.slice(start + 3, -2).split("\n").map((l) => l.replace(/^\s*\*? ?/, "").trim());
  const description = [];
  const params = {};
  let returns = "";
  let mode = null;
  let lastParam = null;
  for (const line of lines) {
    let m;
    if ((m = line.match(/^@param\s+(\w+)\s*(.*)/))) {
      lastParam = m[1];
      params[lastParam] = m[2];
      mode = "param";
    } else if ((m = line.match(/^@return\s*(.*)/))) {
      returns = m[1];
      mode = "return";
    } else if (line.startsWith("@")) {
      mode = "other";
    } else if (line) {
      if (mode === "return") returns += " " + line;
      else if (mode === "param" && lastParam) params[lastParam] += " " + line;
      else if (mode === null) description.push(line);
    }
  }
  const code = (t) => t.replace(/\[(\w+)\]/g, "`$1`");
  return { description: code(description.join(" ")), params, returns: code(returns) };
}

function splitTopLevel(text) {
  const out = [];
  let depth = 0;
  let cur = "";
  for (const c of text) {
    if ("(<[".includes(c)) depth++;
    if (")>]".includes(c)) depth--;
    if (c === "," && depth === 0) {
      out.push(cur);
      cur = "";
    } else cur += c;
  }
  if (cur.trim()) out.push(cur);
  return out;
}

function parseParams(syntax, doc) {
  const open = syntax.indexOf("(");
  if (open < 0) return [];
  let depth = 0;
  let close = open;
  for (; close < syntax.length; close++) {
    if (syntax[close] === "(") depth++;
    if (syntax[close] === ")" && --depth === 0) break;
  }
  return splitTopLevel(syntax.slice(open + 1, close))
    .map((p) => p.trim())
    .filter(Boolean)
    .map((raw) => {
      const p = raw.replace(/^(?:@\w+(?:\([^)]*\))?\s+)*/, "").replace(/^(vararg|val|var|noinline|crossinline)\s+/, "");
      const eq = p.indexOf("=");
      const decl = (eq >= 0 ? p.slice(0, eq) : p).trim();
      const colon = decl.indexOf(":");
      const name = decl.slice(0, colon).trim();
      return {
        name,
        type: decl.slice(colon + 1).trim(),
        defaultValue: eq >= 0 ? p.slice(eq + 1).trim() : "",
        description: (doc && doc.params[name]) || "",
      };
    });
}

const dedent = (text, indent) =>
  text.split("\n").map((l, i) => (i === 0 ? l : l.startsWith(indent) ? l.slice(indent.length) : l)).join("\n").trim();

/** Name of the class whose companion object contains the declaration at `index`, or "". */
function companionOwner(src, index) {
  const lines = src.slice(0, index).split("\n");
  const here = lines.length - 1;
  const indentOf = (l) => l.match(/^\s*/)[0].length;
  const myIndent = indentOf(src.split("\n")[here]);
  for (let k = here - 1; k >= 0; k--) {
    const m = lines[k].match(/^(\s*)(?:(?:private|internal)\s+)?companion\s+object\b/);
    if (m && m[1].length === myIndent - 4) {
      for (let q = k - 1; q >= 0; q--) {
        const em = lines[q].match(/^(\s*)(?:[\w]+\s+)*(?:class|object|interface)\s+(\w+)/);
        if (em && em[1].length < m[1].length) return em[2];
      }
      return "";
    }
    if (lines[k].trim() && indentOf(lines[k]) < myIndent - 4) return "";
  }
  return "";
}

/** Declarations that belong in the reference: top-level types and direct companion functions. */
function* publicDeclarations(src) {
  const code = blankComments(src);
  DECL.lastIndex = 0;
  let m;
  while ((m = DECL.exec(code))) {
    const [, indent, modifiers, kind, , name] = m;
    if (/\bprivate\b|\boverride\b/.test(modifiers)) continue;
    if (kind === "object" && /\bcompanion\b/.test(modifiers)) continue;
    if (kind !== "fun") {
      if (indent === "") yield { kind, name, indent, modifiers, index: m.index, owner: "" };
    } else if (indent.length >= 4) {
      const owner = companionOwner(code, m.index);
      if (owner) yield { kind, name, indent, modifiers, index: m.index, owner };
    }
  }
}

function buildEntry(decl, src, file) {
  const start = decl.index + decl.indent.length;
  const head = header(src, start);
  const syntax = dedent(head.text, decl.indent).replace(/\s+$/, "");
  const doc = kdocAbove(src, decl.index);
  const mods = decl.modifiers.trim().split(/\s+/).filter(Boolean).filter((x) => x !== "companion");
  if (decl.kind !== "fun") {
    const badges = mods.includes("fun") ? [...mods.filter((x) => x !== "fun"), "fun", decl.kind] : [...mods, decl.kind];
    return {
      entryKind: "type",
      name: decl.name,
      qualifiedName: decl.name,
      enclosingType: "",
      badges: badges.filter((b, i, a) => a.indexOf(b) === i),
      description: doc ? doc.description : "",
      syntax,
      params: [],
      returnType: decl.name,
      returns: "",
    };
  }
  const explicit = /\)\s*:\s*\S/.test(syntax);
  const returnType = explicit
    ? syntax.slice(syntax.lastIndexOf(")") + 1).replace(/^\s*:\s*/, "").trim()
    : head.terminator === "=" ? "Inferred" : "Unit";
  return {
    entryKind: "function",
    name: decl.name,
    qualifiedName: `${decl.owner}.${decl.name}`,
    enclosingType: decl.owner,
    badges: ["fun", ...mods.filter((x) => x !== "fun" && x !== "suspend")],
    isComposable: false,
    isSuspend: mods.includes("suspend"),
    description: doc ? doc.description : "",
    syntax,
    params: parseParams(syntax, doc),
    returnType,
    returns: doc ? doc.returns : "",
  };
}

/** Name of the nearest class, object or interface that encloses the declaration at `index`. */
function enclosingClass(src, index) {
  const lines = src.slice(0, index).split("\n");
  const own = src.slice(index).match(/^[ \t]*/)[0].length;
  for (let k = lines.length - 1; k >= 0; k--) {
    const m = lines[k].match(/^(\s*)(?:[\w]+\s+)*(?:class|object|interface)\s+(\w+)/);
    if (m && m[1].length < own) return m[2];
  }
  return "";
}

/** KDoc of the declaration that matches an existing JSON entry, or null. */
function kdocForEntry(src, entry) {
  const first = entry.syntax.split("\n")[0].trim();
  const re = new RegExp("^[ \\t]*" + first.replace(/[.*+?^${}()|[\]\\]/g, "\\$&").replace(/\s+/g, "\\s*"), "gm");
  const candidates = [];
  const exact = [];
  let m;
  while ((m = re.exec(src))) {
    const start = m.index + m[0].length - first.length;
    const clean = dedent(header(src, start).text, m[0].match(/^[ \t]*/)[0]).replace(/\s+$/, "");
    const candidate = { index: m.index, clean };
    if (norm(clean) === norm(entry.syntax)) exact.push(candidate);
    else candidates.push(candidate);
  }
  if (exact.length) {
    // Identical signatures in one file (for example two workers with doWork): use the right owner.
    const pick = exact.find((c) => !entry.enclosingType || enclosingClass(src, c.index) === entry.enclosingType) || null;
    return pick ? { doc: kdocAbove(src, pick.index), clean: pick.clean } : null;
  }
  // A stored signature that swallowed neighbouring comment text can only be matched by its first line.
  if (candidates.length === 1 && /\/\*\*|\*\//.test(entry.syntax)) {
    return { doc: kdocAbove(src, candidates[0].index), clean: candidates[0].clean };
  }
  return null;
}

let refreshed = 0;
let drift = false;
for (const kind of kinds) {
  const jsonPath = findJson(kind);
  if (!jsonPath) {
    console.log(`${kind}: no ${kind}-api.json found, skipped`);
    continue;
  }
  const raw = fs.readFileSync(jsonPath, "utf8");
  const data = JSON.parse(raw);
  const removed = [];
  const changed = [];
  const missing = [];
  let added = 0;

  for (const group of data.groups) {
    for (const file of group.files) {
      const abs = path.join(repoRoot, file.path);
      if (!fs.existsSync(abs)) {
        removed.push(`${file.path} (file deleted)`);
        continue;
      }
      const src = fs.readFileSync(abs, "utf8");
      const flat = norm(src);
      const names = new Set(blankComments(src).match(/\b\w+\b/g));
      for (const e of [...file.types, ...file.functions]) {
        if (!names.has(e.name)) removed.push(`${file.path}: ${e.qualifiedName}`);
        else if (!flat.includes(norm(e.syntax)) && !(refreshText && /\/\*\*|\*\//.test(e.syntax))) changed.push(`${file.path}: ${e.qualifiedName}`);
      }
      if (refreshText) {
        for (const e of [...file.types, ...file.functions]) {
          const found = kdocForEntry(src, e);
          if (!found) continue;
          const doc = found.doc;
          if (/\/\*\*|\*\//.test(e.syntax) && found.clean && norm(found.clean) !== norm(e.syntax)) { e.syntax = found.clean; refreshed++; }
          if (!doc) continue;
          if (doc.description && doc.description !== e.description) { e.description = doc.description; refreshed++; }
          for (const prm of e.params || []) {
            const text = doc.params[prm.name];
            if (text && text !== prm.description) { prm.description = text; refreshed++; }
          }
          if (doc.returns && doc.returns !== e.returns) { e.returns = doc.returns; refreshed++; }
        }
      }
      const have = new Map();
      for (const e of [...file.types, ...file.functions]) {
        const k = `${e.entryKind}|${e.enclosingType}|${e.name}`;
        have.set(k, (have.get(k) || 0) + 1);
      }
      const seen = new Map();
      for (const decl of publicDeclarations(src)) {
        const key = `${decl.kind === "fun" ? "function" : "type"}|${decl.owner}|${decl.name}`;
        const count = (seen.get(key) || 0) + 1;
        seen.set(key, count);
        if (count <= (have.get(key) || 0)) continue;
        missing.push(`${file.path}: ${decl.owner ? decl.owner + "." : ""}${decl.name}`);
        if (write) {
          const entry = buildEntry(decl, src, file);
          (entry.entryKind === "type" ? file.types : file.functions).push(entry);
          added++;
        }
      }
    }
  }

  console.log(`${kind}: ${removed.length} removed, ${changed.length} changed, ${missing.length} missing`);
  for (const [label, list] of [["removed", removed], ["changed", changed], ["missing", missing]]) {
    for (const item of list) console.log(`  ${label}: ${item}`);
  }
  if (removed.length || changed.length || (!write && missing.length)) drift = true;

  if ((write && added) || (refreshText && refreshed)) {
    let types = 0;
    let functions = 0;
    let files = 0;
    for (const g of data.groups) for (const f of g.files) {
      files++;
      types += f.types.length;
      functions += f.functions.length;
    }
    data.stats = { files, groups: data.groups.length, types, functions };
    const crlf = raw.includes("\r\n");
    let out = JSON.stringify(data, null, 2);
    if (crlf) out = out.replace(/\n/g, "\r\n");
    if (/\n$/.test(raw)) out += crlf ? "\r\n" : "\n";
    fs.writeFileSync(jsonPath, out);
    console.log(`  wrote ${added} new entries and refreshed ${refreshed} text fields in ${path.relative(repoRoot, jsonPath)}`);
    refreshed = 0;
  }
}
process.exit(drift ? 1 : 0);
