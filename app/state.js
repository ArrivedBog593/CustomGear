// What is open and on screen, and saving it in the browser. The images and
// models are in pack-files.js.

import { toast } from "./dom.js";
import { language, t } from "./i18n.js";
import { files } from "./pack-files.js";
import { check } from "../src/check.js";
import { format, parseJson } from "../src/json.js";
import { isObj } from "../src/util.js";

export const STORE = "customgear-editor";

export const state = {
  docs: [],              // { uid, file, data, past, future }
  current: null,         // uid of the open one
  screen: "doc",         // or "new", the list of types, or "pack"
  asText: null,          // the text being edited in the JSON panel, or null
  nextUid: 1,
  packName: "",
  stamp: 0,              // changes whenever every document must be checked again
  storageWarned: false
};
export const drafts = new Map();   // path → JSON text that does not parse yet

export const doc = () => state.docs.find(d => d.uid === state.current);

export function fileName(d) {
  if (d.file) return d.file.split("/").pop();
  const name = typeof d.data.id === "string" && d.data.id ? d.data.id
    : typeof d.data.tag === "string" && d.data.tag ? "tag_" + d.data.tag : String(d.data.type || "custom_gear");
  return name.replace(/[^a-zA-Z0-9_.-]+/g, "_") + ".json";
}

export function save() {
  try {
    localStorage.setItem(STORE, JSON.stringify({ lang: language(), current: state.current, packName: state.packName, docs: state.docs.map(({ uid, file, data, source }) => ({ uid, file, data, source })) }));
  } catch {
    if (!state.storageWarned) toast(t("notice.noStorage"));
    state.storageWarned = true;
  }
}

/** Brings back what was open. Returns the language chosen then, if any. */
export function load() {
  try {
    const s = JSON.parse(localStorage.getItem(STORE));
    if (!s) return;
    if (typeof s.packName === "string") state.packName = s.packName;
    state.docs = (s.docs || []).filter(d => isObj(d.data)).map((d, i) => ({ uid: i + 1, file: d.file, data: d.data, source: d.source, past: [], future: [], was: d.uid }));
    state.nextUid = state.docs.length + 1;
    state.current = (state.docs.find(d => d.was === s.current) || state.docs[0])?.uid ?? null;
    return s.lang;
  } catch { /* nothing saved, or not readable: start empty */ }
}

/** The problems of an open document, worked out again only after a change. */
export function issuesOf(d) {
  if (d.checked !== state.stamp || !d.issues) { d.issues = check(d.data, files); d.checked = state.stamp; }
  const id = d.data.id;
  if (typeof id !== "string" || !id || !state.docs.some(x => x !== d && x.data.id === id)) return [...d.issues];
  return [...d.issues, { path: "/id", level: "warning", text: "check.sameId" }];
}

/** The JSON to write: the original text while nothing changed, so its comments survive. */
export function textOf(d) {
  if (d.source) {
    try { if (JSON.stringify(parseJson(d.source).value) === JSON.stringify(d.data)) return d.source; } catch { /* write it anew */ }
  }
  return format(d.data) + "\n";
}
