// The images and models of the pack, with their paths in the zip. They are kept
// in IndexedDB: localStorage is too small for images.

import { toast } from "./dom.js";
import { t } from "./i18n.js";
import { render } from "./page.js";
import { STORE, state } from "./state.js";
import { freePath } from "../src/util.js";

export const ASSET = /\.(png|png\.mcmeta|geo\.json|animation\.json)$/i;
export const files = new Map();   // path → Uint8Array
export const urls = new Map();    // path → object URL, for the previews

let database;
const openDatabase = () => database ??= new Promise((done, fail) => {
  const request = indexedDB.open(STORE, 1);
  request.onupgradeneeded = () => request.result.createObjectStore("files");
  request.onsuccess = () => done(request.result);
  request.onerror = () => fail(request.error);
});

/** Runs one change on the stored files. The page keeps working without storage. */
export async function stored(mode, use) {
  try {
    const db = await openDatabase();
    return await new Promise((done, fail) => {
      const transaction = db.transaction("files", mode);
      const result = use(transaction.objectStore("files"));
      transaction.oncomplete = () => done(result);
      transaction.onerror = transaction.onabort = () => fail(transaction.error);
    });
  } catch {
    if (!state.storageWarned) toast(t("notice.noStorage"));
    state.storageWarned = true;
  }
}

export function setFile(path, bytes) {
  if (urls.has(path)) { URL.revokeObjectURL(urls.get(path)); urls.delete(path); }
  if (bytes) files.set(path, bytes); else files.delete(path);
  state.stamp++;
  return stored("readwrite", s => { if (bytes) s.put(bytes, path); else s.delete(path); });
}

export async function loadFiles() {
  const found = await stored("readonly", s => ({ keys: s.getAllKeys(), values: s.getAll() }));
  if (!found?.keys.result.length) return;
  found.keys.result.forEach((path, i) => { if (!files.has(path)) files.set(path, found.values.result[i]); });
  state.stamp++;
  render();
}

const isPng = bytes => [0x89, 0x50, 0x4e, 0x47].every((b, i) => bytes[i] === b);
export const sameBytes = (a, b) => a.length === b.length && a.every((x, i) => x === b[i]);

export function previewUrl(path) {
  if (!files.has(path) || !isPng(files.get(path))) return null;
  if (!urls.has(path)) urls.set(path, URL.createObjectURL(new Blob([files.get(path)], { type: "image/png" })));
  return urls.get(path);
}

/**
 * Adds an image or model from the user's computer and returns its path. It
 * takes the place of {@code instead}, or of a file with the same name; with
 * {@code keep}, that other file stays, since another item may be using it.
 */
export async function addAsset(file, { instead, keep } = {}) {
  const bytes = new Uint8Array(await file.arrayBuffer());
  if (/\.png$/i.test(file.name) && !isPng(bytes)) { toast(t("notice.notPng", { name: file.name })); return null; }
  const folder = /\.(png|mcmeta)$/i.test(file.name) ? "textures/" : "models/";
  const same = [...files.keys()].filter(p => p.split("/").pop() === file.name);
  let path = instead || (same.length === 1 ? same[0] : folder + file.name);
  if (!instead && files.has(path) && !sameBytes(files.get(path), bytes)) {
    if (keep) path = freePath(path, p => files.has(p));
    else toast(t("notice.replaced", { names: path }));
  }
  await setFile(path, bytes);
  return path;
}
