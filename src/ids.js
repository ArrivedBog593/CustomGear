// The ids and tags of the game: what to suggest, and what looks like a typo.

import S from "./schema.js";
import VANILLA from "./vanilla.js";
import { at, has } from "./util.js";

/** The versions of the game the ids come from. */
export const VERSIONS = VANILLA.versions;

/** "ids/item" → id → the versions that have it, or "" for all of them. */
const vanilla = Object.fromEntries(Object.entries(VANILLA).filter(([k]) => k !== "versions")
  .map(([k, list]) => [k, new Map(list.map(x => x.split("|")).map(([id, versions]) => [id.includes(":") ? id : "minecraft:" + id, versions || ""]))]));

/** What kind of id a field takes: "item", "effect"… or null. */
export function kindOf(def, root) {
  if (def.ids === "registry") return at(root, "registry")?.replace?.(/^minecraft:/, "") ?? null;
  return def.ids || { item: "item", ingredient: "item", tag: "item", entity: "entity_type", effect: "effect" }[def.format] || null;
}

/** Whether a well written id is one the game does not have. Other mods' are never known. */
export function unknownId(def, v, root) {
  const kind = kindOf(def, root);
  const isTag = def.format === "tag" || v.startsWith("#");
  const id = v.replace(/^#/, "");
  if (/^(all$|player:)|\*$/.test(id) || !/^(minecraft:|[^:]+$)/.test(id)) return false;
  const known = has(vanilla, `${isTag ? "tags" : "ids"}/${kind}`) && vanilla[`${isTag ? "tags" : "ids"}/${kind}`];
  return known && !known.has(id.includes(":") ? id : "minecraft:" + id);
}

/** The values to suggest, as [value, note]. Which ones depends on the field and, in a tag patch, on the registry. */
export function suggestionsFor(def, root) {
  if (def.type === "fall") return S.enums.fall_damage.map(v => [v, ""]);
  if (def.format === "registry") return S.enums.registry.map(v => [v, ""]);
  if (has(S.suggestions, def.format)) return S.suggestions[def.format].map(v => [v, ""]);
  const kind = kindOf(def, root);
  const ids = [...vanilla[`ids/${kind}`] || []], tags = [...vanilla[`tags/${kind}`] || []];
  if (def.format === "tag") return tags;
  if (def.format === "ingredient" || def.format === "entity") ids.push(...tags.map(([id, note]) => ["#" + id, note]));
  if (def.format === "entity") ids.unshift(["all", ""], ["minecraft:*", ""]);
  return ids;
}
