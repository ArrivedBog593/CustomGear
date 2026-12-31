// The ids suggested while typing.

import { $, h } from "./dom.js";
import { assetOf } from "./form.js";
import { files } from "./pack-files.js";
import { doc } from "./state.js";
import { kindOf, suggestionsFor } from "../src/ids.js";
import S from "../src/schema.js";
import { has } from "../src/util.js";

/** The id of the <datalist> with a field's suggestions, made the first time it is needed. */
function suggestionList(def, root) {
  const id = `dl-${def.type === "fall" ? "fall" : def.format}-${kindOf(def, root)}`;
  if (!$(id)) {
    const values = suggestionsFor(def, root);
    if (!values.length) return null;
    $("lists").append(h("datalist", { id }, values.map(([value, note]) => h("option", { value }, note))));
  }
  return id;
}

/** Gives a text box its suggestions when it is used: thousands of ids are not worth building before. */
export function suggest(input, def) {
  const ending = assetOf(def);
  if (ending) {
    input.addEventListener("focus", () => {
      const id = "dl-files";
      $(id)?.remove();
      $("lists").append(h("datalist", { id }, [...files.keys()].filter(p => p.endsWith(ending)).map(value => h("option", { value }))));
      input.setAttribute("list", id);
    });
    return;
  }
  if (def.type !== "fall" && !["registry", "item", "ingredient", "tag", "entity", "effect"].includes(def.format) && !has(S.suggestions, def.format)) return;
  input.addEventListener("focus", () => {
    const id = suggestionList(def, doc().data);
    if (id) input.setAttribute("list", id); else input.removeAttribute("list");
  });
}
