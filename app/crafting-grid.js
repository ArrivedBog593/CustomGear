// The crafting grid.
// Shows "pattern" and "key" together. The letters are the editor's business:
// the user picks an ingredient and clicks the squares it goes in.

import { $, h } from "./dom.js";
import { child, edit, newUndoStep } from "./edit.js";
import { control, idOf, rows } from "./form.js";
import { t } from "./i18n.js";
import { drafts, state } from "./state.js";
import { helpOf, labelOf } from "./texts.js";
import { expand } from "../src/fields.js";
import { has, isObj } from "../src/util.js";

const LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
const grids = new Map();     // document and path → { text, cells }: where a small pattern was drawn
const brushes = new Map();   // document and path → the letter being placed

export const gridFits = r => isObj(r) && (r.key === undefined || isObj(r.key)) && (r.pattern === undefined
  || Array.isArray(r.pattern) && r.pattern.length <= 3 && r.pattern.every(x => typeof x === "string" && x.length <= 3));

/** The pattern without the empty rows and columns around it. */
function patternOf(cells) {
  const used = [...cells.keys()].filter(i => cells[i] !== " ");
  if (!used.length) return undefined;
  const xs = used.map(i => i % 3), ys = used.map(i => Math.floor(i / 3));
  const left = Math.min(...xs), right = Math.max(...xs), top = Math.min(...ys), bottom = Math.max(...ys);
  return [0, 1, 2].slice(top, bottom + 1).map(y => cells.slice(y * 3 + left, y * 3 + right + 1).join(""));
}

/** "minecraft:gold_block" → "gold block" */
const shortName = id => String(id ?? "").replace(/^#?([^:]*:)?/, "").replaceAll("_", " ");

export function craftingGrid(def, node, active, st, ctx) {
  const pattern = child(node, "pattern", active), key = child(node, "key", active);
  const place = state.current + node.path;
  const keyNow = () => key.get() || {};
  const symbols = Object.keys(keyNow());
  const text = JSON.stringify(pattern.get());
  const drawn = grids.get(place);
  const cells = drawn && drawn.text === text ? drawn.cells
    : [0, 1, 2].flatMap(y => [...(pattern.get()?.[y] ?? "").padEnd(3)]);
  let brush = symbols.includes(brushes.get(place)) ? brushes.get(place) : symbols[0];

  const draw = () => {
    const p = patternOf(cells);
    pattern.set(p);
    grids.set(place, { text: JSON.stringify(p), cells });
  };
  const addIngredient = i => {
    const letter = [...LETTERS].find(c => !has(keyNow(), c) && !cells.includes(c));
    edit(key.path, () => {
      key.set({ ...keyNow(), [letter]: "" });
      if (i !== undefined) { cells[i] = letter; draw(); }
      brushes.set(place, letter);
    }, true);
    $(idOf(`${key.path}/${letter}`))?.focus();
  };

  const squares = cells.map((_, i) => h("button.slot", { type: "button", onclick() {
    if (brush === undefined) return addIngredient(i);
    newUndoStep(); // each square is an undo step of its own
    edit(pattern.path, () => { cells[i] = cells[i] === brush ? " " : brush; draw(); });
    paint();
  } }));
  const pickers = symbols.map(c => h("button.slot", { type: "button", onclick() { choose(c); } }, c));
  const choose = c => { brush = c; brushes.set(place, c); paint(); };
  const color = (el, c) => {
    el.classList.toggle("on", c !== " ");
    el.classList.toggle("bad", c !== " " && !symbols.includes(c));
    el.style.setProperty("--hue", 40 + symbols.indexOf(c) * 137 % 360);
  };
  function paint() {
    squares.forEach((el, i) => {
      const c = cells[i], name = c === " " ? "" : shortName(keyNow()[c]) || c;
      el.textContent = name;
      el.title = c === " " ? "" : keyNow()[c] || c;
      el.setAttribute("aria-label", t("grid.square", { row: Math.floor(i / 3) + 1, column: i % 3 + 1, name: name || t("grid.empty") }));
      color(el, c);
    });
    pickers.forEach((el, i) => {
      color(el, symbols[i]);
      el.setAttribute("aria-pressed", String(symbols[i] === brush));
      el.setAttribute("aria-label", t("grid.place", { name: shortName(keyNow()[symbols[i]]) || symbols[i] }));
    });
  }

  const of = expand(st.fields.key.of);
  const lines = symbols.map((c, i) => {
    const n = child(key, c);
    const line = control(of, n, ctx, { keep: true, label: t("grid.ingredient", { letter: c }) });
    line.addEventListener("input", paint);
    line.addEventListener("focusin", e => { if (e.target.tagName === "INPUT") choose(c); });
    const drop = h("button.x", { type: "button", "aria-label": t("action.removeNamed", { name: c }), title: t("action.remove"),
      onclick: () => edit(n.path, () => {
        drafts.clear();
        cells.forEach((x, j) => { if (x === c) cells[j] = " "; });
        n.set(undefined);
        draw();
      }, true) }, "×");
    const msg = h("div");
    let el;
    if (line.tagName === "TEXTAREA") el = h("div.ingredient", null, h("div.line", null, pickers[i], drop), line, msg);
    else { line.prepend(pickers[i]); line.append(drop); el = h("div.ingredient", null, line, msg); }
    rows.set(n.path, { el, msg });
    return el;
  });
  const msg = h("div");
  const el = h("div.row.wide", null,
    h("div.name", null, h("b", null, labelOf(def)), h("code", null, "pattern, key"), h("p.help", null, helpOf(def))),
    h("div.control", null,
      h("div.crafting", null,
        h("div.grid", { role: "group", "aria-label": labelOf(def) }, squares),
        h("div.ingredients", null, lines,
          h("button", { type: "button", disabled: symbols.length >= 9, onclick: () => addIngredient() }, t("grid.add")))),
      msg));
  rows.set(pattern.path, { el, msg });
  rows.set(key.path, { el, msg });
  paint();
  return el;
}
