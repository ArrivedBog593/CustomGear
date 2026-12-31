// Small helpers for plain JSON values and for the paths of a pack.

export const has = (o, k) => Object.prototype.hasOwnProperty.call(o, k);
export const isObj = v => v !== null && typeof v === "object" && !Array.isArray(v);
export const clone = v => JSON.parse(JSON.stringify(v));
export const at = (data, path) => path.split(".").reduce((o, k) => isObj(o) ? o[k] : undefined, data);

/** A path as the mod resolves it: "/a/./b/../c.png" → "a/c.png" */
export function cleanPath(path) {
  const out = [];
  for (const part of path.replaceAll("\\", "/").split("/")) {
    if (part === "..") out.pop(); else if (part && part !== ".") out.push(part);
  }
  return out.join("/");
}

/** "a/b.png" → "a/b_2.png" until nothing has that path. */
export function freePath(path, taken) {
  const [, start, end] = path.match(/^(.*?)(\.[^/]*)?$/);
  let free = path;
  for (let i = 2; taken(free); i++) free = `${start}_${i}${end || ""}`;
  return free;
}
