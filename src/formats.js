// How a single value must be written: ids, colors, paths of textures. What is
// wrong is said with a key of app/locales/.

import { cleanPath } from "./util.js";

const LOCATION = /^([a-z0-9_.-]+:)?[a-z0-9_./-]+$/;
export const isLocation = v => LOCATION.test(v);

export const FORMATS = {
  contentId: v => /^[a-z][a-z0-9_]{1,63}$/.test(v) || "check.contentId",
  item: v => isLocation(v) || "check.item",
  ingredient: v => isLocation(v.replace(/^#/, "")) || "check.ingredient",
  tag: v => isLocation(v.replace(/^#/, "")) || "check.tag",
  modid: v => /^[a-z0-9_.-]+$/.test(v) || "check.modid",
  effect: v => isLocation(v) || "check.effect",
  entity: v => v === "all" || /^player:./.test(v) || /^[a-z0-9_.-]+:\*$/.test(v) || isLocation(v.replace(/^#/, "")) || "check.entity",
  registry: v => /^(minecraft:)?[^:\s]+$/.test(v) || "check.registry",
  slot: v => !v.includes("/") || /^[^/]*[^/\s][^/]*\/[^/]*[^/\s][^/]*$/.test(v) || "check.slot",
  symbol: v => (v.length === 1 && v !== " ") || "check.symbol",
  language: v => /^[a-z0-9_]+$/.test(v) || "check.language",
  color: v => /^\s*(#|0[xX])?([0-9a-fA-F]{6}|[0-9a-fA-F]{8})\s*$/.test(v) || "check.color"
};

/**
 * Mirrors TextureRef.kindOf. Returns [level, text, vars] or null. {@code files}
 * is a map of the files in the pack.
 */
export function textureProblem(v, files, { full = false, model = false } = {}) {
  if (v.includes(":")) {
    if (!isLocation(v)) return ["error", "check.reference"];
    if (!full && (/:textures\//.test(v) || v.endsWith(".png"))) {
      return ["warning", model
        ? "check.modelReference"
        : "check.longReference"];
    }
    return null;
  }
  if (v.lastIndexOf(".") > v.lastIndexOf("/")) {
    // Without a single file here, the user is only making the JSON.
    const path = cleanPath(v);
    if (!files.size || files.has(path)) return null;
    const other = [...files.keys()].find(p => p.toLowerCase() === path.toLowerCase());
    return ["warning", other ? "check.fileCase" : "check.fileMissing", { path: other }];
  }
  return ["error", "check.texture"];
}
