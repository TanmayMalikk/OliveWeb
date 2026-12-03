import type { Entry, Profile } from "../domain/DomainModels";

export interface EmergencyLocationSnapshot {
  latitude: number;
  longitude: number;
  accuracy: number | null;
  timestamp: number;
}

const MAX_LINE_CHARS = 86;
const LINES_PER_PAGE = 48;

function sanitizePdfText(value: string): string {
  return value
    .replace(/[\u2018\u2019]/g, "'")
    .replace(/[\u201c\u201d]/g, '"')
    .replace(/[\u2013\u2014]/g, "-")
    .replace(/\u2022/g, "*")
    .replace(/\r\n?/g, "\n")
    .replace(/[^\x20-\x7e\n]/g, " ");
}

function escapePdfLiteral(value: string): string {
  return value.replace(/\\/g, "\\\\").replace(/\(/g, "\\(").replace(/\)/g, "\\)");
}

function wrapLines(text: string, maxChars = MAX_LINE_CHARS): string[] {
  const clean = sanitizePdfText(text).trim();
  if (!clean) return [];
  const out: string[] = [];
  for (const rawLine of clean.split("\n")) {
    let remaining = rawLine.trim();
    if (!remaining) {
      out.push("");
      continue;
    }
    while (remaining.length > maxChars) {
      let splitAt = remaining.lastIndexOf(" ", maxChars);
      if (splitAt < Math.floor(maxChars * 0.4)) splitAt = maxChars;
      out.push(remaining.slice(0, splitAt).trimEnd());
      remaining = remaining.slice(splitAt).trimStart();
    }
    if (remaining) out.push(remaining);
  }
  return out;
}

function formatAddress(profile: Profile): string {
  const { line1, line2, city, province, postalCode, country } = profile.address;
  return [line1, line2, city, province, postalCode, country]
    .map((part) => part.trim())
    .filter(Boolean)
    .join(", ");
}

/** Builds a valid PDF 1.4 emergency response report containing profile, location, and incident notes. */
export function buildEmergencyReportPdf(
  profile: Profile,
  entries: Entry[],
  location: EmergencyLocationSnapshot | null,
): Uint8Array {
  const generatedAt = Date.now();
  const lines: string[] = [
    "Olive Branch - Emergency Response Report",
    `Generated: ${new Date(generatedAt).toISOString()} (${new Date(generatedAt).toLocaleString()})`,
    "",
    "ACCOUNT PROFILE",
    `Full name: ${profile.fullName || "(not provided)"}`,
    `Username: @${profile.username || "(unknown)"}`,
    `Date of birth: ${profile.dob || "(not provided)"}`,
    `Phone: ${profile.phone || "(not provided)"}`,
    `Email: ${profile.email || "(not provided)"}`,
    `Region / City: ${profile.region || profile.address.city || "(not provided)"}`,
    `Address: ${formatAddress(profile) || "(not provided)"}`,
  ];

  if (profile.affectedNames.trim()) {
    lines.push(...wrapLines(`Affected people: ${profile.affectedNames.trim()}`));
  }
  if (profile.abuserName.trim()) {
    lines.push(...wrapLines(`Person causing harm: ${profile.abuserName.trim()}`));
  }
  if (profile.situation.trim()) {
    lines.push("Situation notes:");
    lines.push(...wrapLines(profile.situation.trim()));
  }

  lines.push("", "CURRENT LOCATION");
  if (location && Number.isFinite(location.latitude) && Number.isFinite(location.longitude)) {
    lines.push(
      `Coordinates: ${location.latitude.toFixed(5)}, ${location.longitude.toFixed(5)}${
        location.accuracy !== null ? ` (+/- ${Math.round(location.accuracy)} m)` : ""
      }`,
    );
    lines.push(`Captured: ${new Date(location.timestamp || generatedAt).toISOString()}`);
  } else {
    lines.push("Browser location was not shared or unavailable.");
  }

  const incidents = entries
    .filter((entry) => entry.kind === "Incident" && !entry.deletedAt)
    .sort((a, b) => b.timestamp - a.timestamp);

  lines.push("", `INCIDENT RECORDS (${incidents.length})`);
  if (incidents.length === 0) {
    lines.push("No active incident entries recorded.");
  } else {
    for (const item of incidents) {
      lines.push(`- ${item.title || "Untitled incident"}`);
      const when = [item.incidentDate, item.incidentTime].filter(Boolean).join(" ");
      if (when) lines.push(`  When: ${when}`);
      if (item.incidentLocation) lines.push(...wrapLines(`  Where: ${item.incidentLocation}`));
      if (
        typeof item.incidentLatitude === "number" &&
        typeof item.incidentLongitude === "number"
      ) {
        lines.push(
          `  Pinned coords: ${item.incidentLatitude.toFixed(5)}, ${item.incidentLongitude.toFixed(5)}`,
        );
      }
      if (item.body.trim()) {
        lines.push(...wrapLines(`  Details: ${item.body.trim()}`));
      }
    }
  }

  const pageChunks: string[][] = [];
  for (let i = 0; i < lines.length; i += LINES_PER_PAGE) {
    pageChunks.push(lines.slice(i, i + LINES_PER_PAGE));
  }
  if (pageChunks.length === 0) pageChunks.push(["Olive Branch - Emergency Response Report"]);

  const encoder = new TextEncoder();
  const pageCount = pageChunks.length;
  const catalogId = 1;
  const pagesId = 2;
  const fontId = 3;
  const firstPageObjId = 4;

  const objects: Array<{ id: number; body: string }> = [
    { id: catalogId, body: `<< /Type /Catalog /Pages ${pagesId} 0 R >>` },
    {
      id: pagesId,
      body: `<< /Type /Pages /Count ${pageCount} /Kids [${pageChunks
        .map((_, idx) => `${firstPageObjId + idx * 2} 0 R`)
        .join(" ")}] >>`,
    },
    { id: fontId, body: `<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>` },
  ];

  pageChunks.forEach((chunk, idx) => {
    const pageId = firstPageObjId + idx * 2;
    const contentId = pageId + 1;
    const ops = [
      "BT",
      "/F1 10 Tf",
      "14 TL",
      "48 756 Td",
      ...chunk.map((line) => `(${escapePdfLiteral(line)}) Tj T*`),
      "ET",
    ].join("\n");
    objects.push({
      id: pageId,
      body: `<< /Type /Page /Parent ${pagesId} 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 ${fontId} 0 R >> >> /Contents ${contentId} 0 R >>`,
    });
    objects.push({
      id: contentId,
      body: `<< /Length ${encoder.encode(ops).byteLength} >>\nstream\n${ops}\nendstream`,
    });
  });

  const chunks: Uint8Array[] = [];
  let offset = 0;
  const append = (text: string) => {
    const bytes = encoder.encode(text);
    chunks.push(bytes);
    offset += bytes.byteLength;
  };

  append("%PDF-1.4\n");
  const offsets: number[] = [0];
  for (const obj of objects) {
    offsets[obj.id] = offset;
    append(`${obj.id} 0 obj\n${obj.body}\nendobj\n`);
  }

  const xrefOffset = offset;
  const totalObjects = objects.length + 1;
  append(`xref\n0 ${totalObjects}\n0000000000 65535 f \n`);
  for (let id = 1; id < totalObjects; id++) {
    append(`${String(offsets[id]).padStart(10, "0")} 00000 n \n`);
  }
  append(`trailer\n<< /Size ${totalObjects} /Root ${catalogId} 0 R >>\nstartxref\n${xrefOffset}\n%%EOF\n`);

  const result = new Uint8Array(offset);
  let cursor = 0;
  for (const part of chunks) {
    result.set(part, cursor);
    cursor += part.byteLength;
  }
  return result;
}
