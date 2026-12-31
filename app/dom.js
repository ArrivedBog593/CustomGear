// Building blocks of the page: elements, notices, questions and files.

import { t } from "./i18n.js";

/** h("div.a", { onclick }, child, "text"): an element. */
export function h(tag, props, ...kids) {
  const [name, ...classes] = tag.split(".");
  const el = document.createElement(name);
  if (classes.length) el.className = classes.join(" ");
  for (const [k, v] of Object.entries(props || {})) {
    if (v === undefined || v === null || v === false) continue;
    if (k.startsWith("on") || k in el && k !== "list") el[k] = v; else el.setAttribute(k, v);
  }
  el.append(...kids.flat().filter(x => x !== null && x !== undefined && x !== false));
  return el;
}

export const $ = id => document.getElementById(id);

/** A question with one button per answer. Resolves to the answer, or null if closed. */
export function ask(question, answers) {
  return new Promise(done => {
    const dialog = h("dialog", { onclose() { dialog.remove(); done(dialog.returnValue || null); } },
      h("p", null, question),
      h("div.bar", null, answers.map(([value, label]) => h("button", { type: "button", onclick: () => dialog.close(value) }, label)),
        h("button", { type: "button", onclick: () => dialog.close("") }, t("action.cancel"))));
    document.body.append(dialog);
    dialog.showModal();
  });
}

/** Lets the user choose one file. */
export function chooseFile(accept, use) {
  const input = h("input", { type: "file", accept, onchange() { if (input.files.length) use(input.files[0]); } });
  input.click();
}

export function saveAs(blob, name) {
  const url = URL.createObjectURL(blob);
  h("a", { href: url, download: name }).click();
  setTimeout(() => URL.revokeObjectURL(url), 10000);
}

export async function copy(text) {
  try { await navigator.clipboard.writeText(text); toast(t("notice.copied")); } catch { toast(t("notice.copyFailed")); }
}

let toastTimer;
export function toast(text, action, onclick) {
  clearTimeout(toastTimer);
  const box = $("toast");
  const hide = () => { box.hidden = true; };
  box.replaceChildren(h("span", null, text), ...(action ? [h("button.link", { type: "button", onclick() { hide(); onclick(); } }, action)] : []));
  box.hidden = false;
  toastTimer = setTimeout(hide, 7000);
}
