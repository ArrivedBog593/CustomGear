// Changing the open document.
// A node is a place in the document, looked up every time, so a control stays
// valid while the objects around it come and go.

import { refresh, render } from "./page.js";
import { doc, drafts, state } from "./state.js";
import { has, isObj } from "../src/util.js";

function put(o, key, v, order) {
  if (v === undefined) { delete o[key]; return; }
  if (Array.isArray(o) || has(o, key) || !order || !order.includes(key)) { o[key] = v; return; }
  // A new key goes where the form shows it, not at the end of the file.
  const before = order.slice(0, order.indexOf(key));
  const entries = Object.entries(o);
  let i = entries.length;
  while (i > 0 && !before.includes(entries[i - 1][0]) && order.includes(entries[i - 1][0])) i--;
  entries.splice(i, 0, [key, v]);
  for (const k of Object.keys(o)) delete o[k];
  for (const [k, x] of entries) o[k] = x;
}

export const rootNode = () => ({ path: "", get: () => doc().data, set: v => { if (v !== undefined) doc().data = v; } });

export function child(parent, key, order) {
  return {
    parent, path: `${parent.path}/${key}`,
    get() { const o = parent.get(); return o !== null && typeof o === "object" ? o[key] : undefined; },
    set(v) {
      let o = parent.get();
      if (o === null || typeof o !== "object") { if (v === undefined) return; o = {}; }
      put(o, key, v, order);
      parent.set(parent.prune && isObj(o) && !Object.keys(o).length ? undefined : o);
    }
  };
}

/** A list that may be written as its only entry ("oneOrMany"). */
export function listNode(node) {
  return {
    path: node.path,
    get() { const v = node.get(); return v === undefined || v === null ? [] : Array.isArray(v) ? v : [v]; },
    set(list, oneOrMany) {
      const raw = node.get();
      if (!list.length) node.set(undefined);
      else node.set(oneOrMany && list.length === 1 && !(Array.isArray(raw) && raw.length === 1) ? list[0] : list);
    }
  };
}

export function itemNode(node, i) {
  return {
    path: `${node.path}/${i}`,
    get() { const v = node.get(); return Array.isArray(v) ? v[i] : v; },
    set(v) { const list = node.get(); if (Array.isArray(list)) { list[i] = v; node.set(list); } else node.set(v); }
  };
}

/** An entry written as plain text when only its main field is set. */
export function shorthandNode(node, main) {
  return {
    path: node.path,
    get() { const v = node.get(); return typeof v === "string" ? { [main]: v } : v; },
    set(v) { node.set(isObj(v) && Object.keys(v).every(k => k === main) ? v[main] ?? "" : v); }
  };
}

let lastEdit = { path: null, time: 0 };

/** Makes the next change an undo step of its own, even in the same place. */
export const newUndoStep = () => { lastEdit.path = null; };

/** Every change goes through here: undo step, change, refresh. */
export function edit(path, change, rebuild) {
  const d = doc();
  const now = Date.now();
  if (rebuild || lastEdit.path !== path || now - lastEdit.time > 1500) {
    d.past.push(JSON.stringify(d.data));
    if (d.past.length > 200) d.past.shift();
  }
  lastEdit = { path: rebuild ? null : path, time: now };
  d.future = [];
  change();
  d.issues = null;
  if (rebuild) render(); else refresh();
}

export function travel(from, to) {
  const d = doc();
  if (!d || !d[from].length) return;
  d[to].push(JSON.stringify(d.data));
  d.data = JSON.parse(d[from].pop());
  d.issues = null;
  lastEdit.path = null;
  drafts.clear();
  state.asText = null;
  render();
}
