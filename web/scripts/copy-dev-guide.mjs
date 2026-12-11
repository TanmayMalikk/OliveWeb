// Web deployers: copies the developer guide into the production build so it is served at /dev.
import { cp, rm } from "node:fs/promises";
import { existsSync } from "node:fs";
import { fileURLToPath } from "node:url";

const source = fileURLToPath(new URL("../../website/dev-guide", import.meta.url));
const target = fileURLToPath(new URL("../dist/dev", import.meta.url));

if (!existsSync(source)) {
  // The server also falls back to the repository copy, so a missing source is not fatal.
  console.warn(`Developer guide not found at ${source}; /dev will not be served from dist.`);
} else {
  await rm(target, { recursive: true, force: true });
  await cp(source, target, { recursive: true });
  console.log("Developer guide copied to dist/dev");
}
