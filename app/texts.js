// The texts of what the schema names. Their keys are made from the names in
// src/schema.js: field.GearData.durability, field.GearData.durability.help…

import { hasText, t } from "./i18n.js";

export const textOr = (key, other) => hasText(key) ? t(key) : other;

/** A field's own text, or that of the field it copies with "same", or "". */
function fieldText(def, ending) {
  const key = (def.texts || []).map(k => k + ending).find(hasText);
  return key ? t(key) : "";
}

/** "label" is for fields made up on the spot, such as each image of a texture. */
export const labelOf = def => def.label ?? fieldText(def, "");
export const helpOf = def => fieldText(def, ".help");
export const defaultTextOf = def => fieldText(def, ".default");
export const choiceText = (def, choice) => fieldText(def, `.choice.${choice}`);

/** What kind of content a document is: "Armor set". */
export const typeLabel = data => t(`type.${data.type}`);
