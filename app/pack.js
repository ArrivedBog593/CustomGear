// The pack: opening and writing the .zip, and its screen.

import { $, ask, chooseFile, h, saveAs, toast } from "./dom.js";
import { t } from "./i18n.js";
import { ASSET, addAsset, files, previewUrl, sameBytes, setFile, stored, urls } from "./pack-files.js";
import { addDoc, render, show, tabs } from "./page.js";
import { drafts, fileName, issuesOf, save, state, textOf } from "./state.js";
import { typeLabel } from "./texts.js";
import { typeOf } from "../src/fields.js";
import { parseJson } from "../src/json.js";
import { cleanPath, freePath, isObj } from "../src/util.js";
import { read as readZip, write as writeZip } from "../src/zip.js";

/** Opens anything the user picks or drops: packs, JSON, images and models. */
export async function openFiles(list) {
  let json = false;
  for (const file of list) {
    const name = file.name;
    try {
      if (/\.zip$/i.test(name)) { await openPack(file); continue; }
      if (ASSET.test(name)) { await addAsset(file); continue; }
      if (!/\.json$/i.test(name)) { toast(t("notice.notUsable", { name })); continue; }
      const text = await file.text();
      const { value, comments } = parseJson(text);
      if (!isObj(value)) { toast(t("notice.notObject", { name })); continue; }
      addDoc(value, name, comments ? text : undefined);
      json = true;
      if (comments) toast(t("notice.comments"));
    } catch (e) {
      toast(`${name}: ${e.message}`);
    }
  }
  if (!json) render();
}

async function openPack(file) {
  let entries;
  try {
    entries = await readZip(await file.arrayBuffer());
  } catch {
    toast(t("notice.packBad", { name: file.name }));
    return;
  }
  const fresh = [], assets = [], raw = [];
  let comments = false;
  for (const [name, bytes] of entries) {
    const path = cleanPath(name);
    if (!path || /(^|\/)(__MACOSX\/|\.DS_Store$)/.test(path)) continue;
    if (/\.json$/i.test(path) && !ASSET.test(path)) {
      try {
        const text = new TextDecoder().decode(bytes);
        const parsed = parseJson(text);
        if (typeOf(parsed.value)) {
          fresh.push({ file: path, data: parsed.value, source: parsed.comments ? text : undefined });
          comments ||= parsed.comments;
          continue;
        }
      } catch { /* kept as it is */ }
      raw.push(path);
    }
    assets.push([path, bytes]);
  }
  if (!fresh.length) { toast(t("notice.packEmpty", { name: file.name })); return; }
  if (state.docs.length || files.size) {
    const answer = await ask(t("pack.ask"), [["together", t("pack.together")], ["replace", t("pack.replace")]]);
    if (!answer) return;
    if (answer === "replace") closeEverything();
  }
  state.packName ||= file.name.replace(/\.zip$/i, "");
  const replaced = assets.filter(([p, bytes]) => files.has(p) && !sameBytes(files.get(p), bytes)).map(([p]) => p);
  for (const [path, bytes] of assets) setFile(path, bytes);
  fresh.sort((a, b) => a.file < b.file ? -1 : 1);
  for (const d of fresh) state.docs.push({ uid: state.nextUid++, past: [], future: [], ...d });
  state.current ??= state.docs[0].uid;
  showPack();
  const notes = [replaced.length && t("notice.replaced", { names: replaced.join(", ") }), raw.length && t("notice.packRaw", { names: raw.join(", ") }), comments && t("notice.comments")];
  if (notes.some(Boolean)) toast(notes.filter(Boolean).join(" "));
}

function closeEverything() {
  for (const url of urls.values()) URL.revokeObjectURL(url);
  urls.clear();
  files.clear();
  stored("readwrite", s => { s.clear(); });
  state.docs = [];
  state.current = null;
  state.packName = "";
  state.asText = null;
  drafts.clear();
  state.stamp++;
}

export function showPack() {
  state.screen = "pack";
  state.asText = null;
  render();
  window.scrollTo(0, 0);
}

/** Every document and file with its path, ready for the zip. */
export function packEntries() {
  const taken = new Set(files.keys());
  const entries = state.docs.map(d => {
    const path = freePath(cleanPath(d.file || fileName(d)), p => taken.has(p));
    taken.add(path);
    return [path, new TextEncoder().encode(textOf(d))];
  });
  return [...entries, ...files].sort(([a], [b]) => a < b ? -1 : 1);
}

export const packFile = () => (state.packName.trim().replace(/\.zip$/i, "").replace(/[\\/:*?"<>|]+/g, "_") || "my_pack") + ".zip";

export async function downloadPack() {
  saveAs(await writeZip(packEntries()), packFile());
  toast(t("notice.savedPack", { folder: ".minecraft/customgear/packs/" }));
}

/** Paths that some document names, wherever it does. */
function usedPaths() {
  const used = new Set();
  const visit = v => {
    if (typeof v === "string") { if (v.includes(".")) used.add(cleanPath(v)); }
    else if (v !== null && typeof v === "object") Object.values(v).forEach(visit);
  };
  state.docs.forEach(d => visit(d.data));
  return used;
}

const sizeOf = bytes => bytes.length < 1024 ? `${bytes.length} B` : `${(bytes.length / 1024).toFixed(bytes.length < 10240 ? 1 : 0)} kB`;

export function packScreen() {
  const used = usedPaths();
  const name = h("input", { id: "pack-name", type: "text", value: state.packName, placeholder: "my_pack", spellcheck: false, autocomplete: "off",
    oninput() { state.packName = name.value; tabs(); save(); } });
  const content = state.docs.map(d => {
    const type = typeOf(d.data);
    const found = issuesOf(d);
    const count = level => found.filter(x => x.level === level).length;
    return h("li", null, h("button.entry", { type: "button", onclick: () => show(d.uid) },
      h("b", null, typeof d.data.id === "string" && d.data.id ? d.data.id : fileName(d)),
      h("small", null, type ? typeLabel(d.data) : "JSON"), h("code", null, d.file || fileName(d)),
      ["error", "warning"].map(level => count(level) ? h(`span.count.${level}`, null, `${level === "error" ? t("problems.error") : t("problems.warning")}: ${count(level)}`) : null)));
  });
  const assets = [...files].sort(([a], [b]) => a < b ? -1 : 1).map(([path, bytes]) => {
    const url = previewUrl(path);
    const checked = /\.(png|geo\.json|animation\.json)$/i.test(path);
    return h("li.asset", null, h("div.thumb", null, url ? h("img", { src: url, alt: "" }) : null),
      h("div.about", null, h("code", null, path), h("small", null, sizeOf(bytes), checked && !used.has(path) ? ` · ${t("pack.unused")}` : "")),
      h("button.link", { type: "button", "aria-label": t("action.replaceNamed", { name: path }), onclick: () => chooseFile(path.match(/\.[^./]*$/)?.[0] || "", async file => {
        if (await addAsset(file, { instead: path })) render();
      }) }, t("action.replace")),
      h("button.x", { type: "button", "aria-label": t("action.removeNamed", { name: path }), title: t("action.remove"), onclick() {
        setFile(path, null);
        render();
        toast(t("notice.removed", { name: path }), t("action.undo"), () => { setFile(path, bytes); render(); });
      } }, "×"));
  });
  return [
    h("div.bar", null, h("h2", null, t("pack.title")),
      h("button.main", { type: "button", onclick: downloadPack }, t("pack.download")),
      h("button", { type: "button", onclick: () => $("files").click() }, t("pack.addFiles")),
      h("button", { type: "button", async onclick() {
        if (await ask(t("pack.closeAllAsk"), [["yes", t("pack.closeAll")]])) { closeEverything(); render(); }
      } }, t("pack.closeAll"))),
    h("div.card", null, h("div.row", null,
      h("div.name", null, h("label", { htmlFor: "pack-name" }, t("pack.name")), h("p.help", null, t("pack.help"))),
      h("div.control", null, h("div.line", null, name, h("span.unit", null, ".zip"))))),
    h("div.card", null, h("h3", null, `${t("pack.content")} (${state.docs.length})`), h("ul.entries", null, content)),
    h("div.card", null, h("h3", null, `${t("pack.files")} (${files.size})`), assets.length ? h("ul.entries", null, assets) : h("p.help", null, t("pack.noFiles")))
  ];
}
