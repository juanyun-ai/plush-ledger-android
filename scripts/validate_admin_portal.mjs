import { readFile } from "node:fs/promises";

const root = new URL("../", import.meta.url);
const [html, app, headers] = await Promise.all([
  readFile(new URL("admin-portal/index.html", root), "utf8"),
  readFile(new URL("admin-portal/app.js", root), "utf8"),
  readFile(new URL("admin-portal/_headers", root), "utf8"),
]);

const failures = [];
const htmlIds = new Set([...html.matchAll(/\sid="([^"]+)"/g)].map((match) => match[1]));
const referencedIds = new Set([
  ...app.matchAll(/\bbyId\("([^"]+)"\)/g),
].map((match) => match[1]));

for (const id of referencedIds) {
  if (!htmlIds.has(id)) failures.push(`app.js references missing HTML id: ${id}`);
}

const duplicateIds = [...html.matchAll(/\sid="([^"]+)"/g)]
  .map((match) => match[1])
  .filter((id, index, rows) => rows.indexOf(id) !== index);
if (duplicateIds.length) failures.push(`duplicate HTML ids: ${[...new Set(duplicateIds)].join(", ")}`);

if (!html.includes('type="module" src="app.js')) {
  failures.push("index.html must load app.js as an external module");
}
if (/<script(?![^>]*\bsrc=)[^>]*>/i.test(html)) {
  failures.push("inline scripts are forbidden by the management console CSP");
}
if (!headers.includes("Content-Security-Policy:")) failures.push("_headers has no CSP");
if (!headers.includes("frame-ancestors 'none'")) failures.push("CSP must block framing");
if (!headers.includes("Cache-Control: no-store")) failures.push("management console must not be cached");

const secretPatterns = [
  /sb_secret_[A-Za-z0-9_-]+/,
  /service_role\s*[:=]\s*["'][A-Za-z0-9._-]+["']/i,
  /SUPABASE_SERVICE_ROLE_KEY\s*[:=]\s*["'][^"']+["']/,
];
for (const pattern of secretPatterns) {
  if (pattern.test(app) || pattern.test(html)) {
    failures.push(`possible server secret in static management console: ${pattern}`);
  }
}

if (!app.includes("sessionStorage.setItem(SESSION_KEY")) {
  failures.push("administrator access tokens must use sessionStorage");
}
if (app.includes("localStorage.setItem(SESSION_KEY")) {
  failures.push("administrator access tokens must not be persisted in localStorage");
}

if (failures.length) {
  console.error(failures.map((failure) => `- ${failure}`).join("\n"));
  process.exit(1);
}

console.log(`Admin portal validated: ${htmlIds.size} ids, ${referencedIds.size} references, CSP and token storage OK.`);
