// What is on screen: the tabs, the list of types, the form and the JSON panel.

import { $, copy, h, saveAs, toast } from "./dom.js";
import { child, edit, rootNode, travel } from "./edit.js";
import { extras, isBlock, row, rows } from "./form.js";
import { applyStatic, language, t } from "./i18n.js";
import { downloadPack, packFile, packScreen, showPack } from "./pack.js";
import { files } from "./pack-files.js";
import { doc, drafts, fileName, issuesOf, save, state, textOf } from "./state.js";
import { typeLabel } from "./texts.js";
import { activeFields, struct, typeOf } from "../src/fields.js";
import { format, parseJson } from "../src/json.js";
import S from "../src/schema.js";
import { clone, isObj } from "../src/util.js";

const DOCS_URL = "https://github.com/ArrivedBog593/CustomGear/blob/HEAD/docs/";

export function addDoc(data, file, source) {
  const d = { uid: state.nextUid++, file: file || null, data, source, past: [], future: [] };
  state.docs.push(d);
  show(d.uid);
}

export function show(uid) {
  state.current = uid;
  state.screen = "doc";
  state.asText = null;
  drafts.clear();
  render();
  window.scrollTo(0, 0);
}

export function render() {
  const scroll = window.scrollY;
  const lang = language();
  document.documentElement.lang = lang;
  $("lang").value = lang;
  applyStatic(document);
  $("docs").href = `${DOCS_URL}${lang === "es" ? "es" : "en"}/index.md`;
  rows.clear();
  const d = doc();
  if (!d && !(state.screen === "pack" && files.size)) state.screen = "new";
  const wide = state.screen !== "doc";
  document.querySelector("main").classList.toggle("picking", wide);
  $("side").hidden = wide;
  $("form").replaceChildren(...(state.screen === "new" ? picker() : state.screen === "pack" ? packScreen() : form(d)));
  refresh();
  window.scrollTo(0, scroll);
}

function picker() {
  return [
    h("div.bar", null, h("h2", null, t("picker.title")),
      state.docs.length ? h("button", { type: "button", onclick() { state.screen = "doc"; render(); } }, t("action.back")) : null),
    ...S.families.map(family => h("div.card", null, h("h3", null, t(`family.${family}`)),
      h("div.types", null, Object.entries(S.types).filter(([, x]) => x.family === family).map(([k, x]) =>
        h("button", { type: "button", onclick: () => addDoc(clone(x.starter)) }, h("b", null, typeLabel(x.starter)), h("code", null, k)))))),
    h("div.drop", null, h("p", null, t("picker.open")),
      h("button", { type: "button", onclick: () => $("files").click() }, t("page.open")))
  ];
}

function form(d) {
  const type = typeOf(d.data);
  const bar = h("div.bar", null,
    h("h2", null, type ? typeLabel(d.data) : fileName(d)),
    h("button", { type: "button", id: "undo", onclick: () => travel("past", "future") }, t("action.undo")),
    h("button", { type: "button", id: "redo", onclick: () => travel("future", "past") }, t("action.redo")));
  if (!type) return [bar, h("div.card", null, h("p", null, t("form.unknownType")))];

  const node = rootNode();
  const st = struct(type.struct);
  const ctx = { root: d.data, type, isRoot: true };
  const active = activeFields(st, d.data, ctx);
  const cards = S.groups.map(group => {
    const keys = active.filter(k => st.fields[k].group === group && !st.fields[k].fixed);
    if (!keys.length) return null;
    return h("div.card", null, h("h3", null, t(`group.${group}`)), keys.map(k => {
      const n = child(node, k, active);
      const def = st.fields[k];
      n.prune = isBlock(def) && !def.optional && !def.required;
      return row(k, def, n, { ...ctx });
    }));
  });
  const rest = Object.keys(d.data).filter(k => !active.includes(k));
  const msg = h("div");
  rows.set("", { el: bar, msg });
  return [bar, msg, ...cards.filter(Boolean),
    ...(rest.length ? [h("div.card", null, h("h3", null, t("form.others")), h("p.help", null, t("form.othersHelp")), extras(node, rest))] : [])];
}

/** What follows every change: problems, JSON, tabs, saving. */
export function refresh() {
  const d = doc();
  if (d && state.screen === "doc") {
    const issues = issuesOf(d);
    for (const path of drafts.keys()) {
      issues.unshift({ path, level: "error", text: "check.badJson" });
    }
    for (const { el, msg } of rows.values()) { msg.replaceChildren(); el.classList.remove("error"); }
    for (const issue of issues) {
      const r = rowFor(issue.path);
      r.msg.append(h(`p.msg.${issue.level}`, null, t(issue.text, issue.vars)));
      if (issue.level === "error") r.el.classList.add("error");
    }
    if (state.asText === null || !$("text")) side(d, issues);
    const undo = $("undo");
    if (undo) { undo.disabled = !d.past.length; $("redo").disabled = !d.future.length; }
  }
  tabs();
  save();
}

function rowFor(path) {
  while (path && !rows.has(path)) path = path.slice(0, path.lastIndexOf("/"));
  return rows.get(path) || { el: document.createElement("div"), msg: document.createElement("div") };
}

export function tabs() {
  const pack = h(state.screen === "pack" ? "div.on" : "div", null,
    h("button", { type: "button", "aria-current": state.screen === "pack" ? "page" : undefined, onclick: showPack },
      h("b", null, t("pack.title")), h("small", null, packFile())));
  $("list").replaceChildren(...(state.docs.length || files.size ? [pack] : []), ...state.docs.map(d => {
    const type = typeOf(d.data);
    const bad = issuesOf(d).some(x => x.level === "error");
    const name = typeof d.data.id === "string" && d.data.id ? d.data.id : fileName(d);
    return h(d.uid === state.current && state.screen === "doc" ? "div.on" : "div", null,
      h("button", { type: "button", "aria-current": d.uid === state.current && state.screen === "doc" ? "page" : undefined, onclick: () => show(d.uid) },
        h(bad ? "b.bad" : "b", null, name), h("small", null, type ? typeLabel(d.data) : "JSON")),
      h("button.x", { type: "button", "aria-label": t("action.closeNamed", { name: name }), title: t("action.close"), onclick: () => closeDoc(d) }, "×"));
  }));
}

function closeDoc(d) {
  const i = state.docs.indexOf(d);
  state.docs.splice(i, 1);
  if (d.uid === state.current) { state.current = (state.docs[i] || state.docs[i - 1])?.uid ?? null; state.asText = null; drafts.clear(); }
  render();
  toast(t("notice.closed", { name: fileName(d) }), t("action.undo"), () => { state.docs.splice(i, 0, d); show(d.uid); });
}

function side(d, issues) {
  const panel = $("side");
  const oldScroll = panel.querySelector("pre")?.scrollTop || 0;
  if (state.asText !== null) {
    const error = h("p.msg.error");
    const area = h("textarea", { id: "text", spellcheck: false, value: state.asText, "aria-label": "JSON", oninput() { state.asText = area.value; error.textContent = ""; } });
    panel.replaceChildren(
      h("div.bar", null,
        h("button.main", { type: "button", onclick() {
          try {
            const { value, comments } = parseJson(area.value);
            if (!isObj(value)) { error.textContent = t("notice.notObject", { name: "JSON" }); return; }
            state.asText = null;
            drafts.clear();
            edit("", () => { d.data = value; }, true);
            if (comments) toast(t("notice.comments"));
          } catch (e) { error.textContent = e.message; }
        } }, t("action.apply")),
        h("button", { type: "button", onclick() { state.asText = null; refresh(); } }, t("action.cancel"))),
      error, area);
    return;
  }
  const text = format(d.data);
  const pre = h("pre", { tabIndex: 0, "aria-label": "JSON" });
  pre.append(...highlight(text));
  panel.replaceChildren(
    h("div.bar", null,
      files.size ? h("button.main", { type: "button", onclick: downloadPack }, t("pack.download")) : null,
      h(files.size ? "button" : "button.main", { type: "button", onclick: () => download(d) }, t("action.download", { name: fileName(d) })),
      h("button", { type: "button", onclick: () => copy(format(d.data)) }, t("action.copy")),
      h("button", { type: "button", onclick() { state.asText = format(d.data); refresh(); $("text")?.focus(); } }, t("action.editText"))),
    problems(d, issues), pre);
  pre.scrollTop = oldScroll;
}

function problems(d, issues) {
  if (!typeOf(d.data)) return h("p.help", null, t("form.unknownType"));
  if (!issues.length) return h("p.ok", null, t("problems.none"));
  const sorted = [...issues].sort((a, b) => (a.level === "error" ? 0 : 1) - (b.level === "error" ? 0 : 1));
  return h("ul.problems", null, sorted.map(x => h("li", null, h("button", {
    type: "button", title: x.level === "error" ? t("problems.errorHelp") : "",
    onclick() {
      const { el } = rowFor(x.path);
      for (let p = el.parentElement; p; p = p.parentElement) if (p.tagName === "DETAILS") p.open = true;
      el.scrollIntoView({ block: "center" });
      el.querySelector("input, select, textarea, button")?.focus({ preventScroll: true });
    }
  }, h("code", null, x.path.slice(1).replaceAll("/", " › ") || "JSON"),
     h(`span.count.${x.level}`, null, `${x.level === "error" ? t("problems.error") : t("problems.warning")}: `), t(x.text, x.vars)))));
}

/** Colored JSON, as text nodes and spans: a file's content is never markup. */
function highlight(text) {
  const out = [];
  let last = 0;
  for (const m of text.matchAll(/("(?:\\.|[^"\\])*")(\s*:)?|-?\d[\d.eE+-]*|true|false|null/g)) {
    out.push(text.slice(last, m.index));
    const s = m[1] || m[0];
    out.push(h(m[2] ? "span.k" : m[1] ? "span.s" : "span.n", null, s));
    last = m.index + s.length;
  }
  out.push(text.slice(last));
  return out;
}

function download(d) {
  saveAs(new Blob([textOf(d)], { type: "application/json" }), fileName(d));
  toast(t("notice.saved", { folder: ".minecraft/customgear/" }));
}
