// Starts the editor and listens to the page. What the editor knows about the
// mod's files is in src/, which never touches the page; app/ is the interface.
//
// The document being edited is the parsed JSON itself, changed in place: what
// the editor does not know is never touched, and keys keep their order.

import { $, h } from "./dom.js";
import { travel } from "./edit.js";
import { LOCALES, pickLocale, setLanguage } from "./i18n.js";
import { openFiles } from "./pack.js";
import { loadFiles } from "./pack-files.js";
import { render } from "./page.js";
import { load, state } from "./state.js";

document.documentElement.dataset.app = "started"; // tells the fallback in index.html we loaded

/** Shows the page in another language, and keeps it in the address to share it. */
function switchLanguage(code) {
  setLanguage(code);
  const url = new URL(location.href);
  url.searchParams.set("lang", code);
  history.replaceState(null, "", url);
  render();
}

$("new").onclick = () => { state.screen = "new"; render(); window.scrollTo(0, 0); };
const picker = $("files"), languages = $("lang");
$("open").onclick = () => picker.click();
picker.onchange = e => { openFiles([...e.target.files]); e.target.value = ""; };
languages.append(...Object.values(LOCALES).map(({ lang, name }) => h("option", { value: lang, lang }, name)));
languages.onchange = e => switchLanguage(e.target.value);
document.addEventListener("dragover", e => { if (e.dataTransfer?.types.includes("Files")) { e.preventDefault(); document.body.classList.add("dragging"); } });
document.addEventListener("dragleave", e => { if (!e.relatedTarget) document.body.classList.remove("dragging"); });
document.addEventListener("drop", e => {
  document.body.classList.remove("dragging");
  if (!e.dataTransfer?.files.length) return;
  e.preventDefault();
  openFiles([...e.dataTransfer.files]);
});
document.addEventListener("keydown", e => {
  // Inside a text box, Ctrl+Z is the browser's own.
  if (!(e.ctrlKey || e.metaKey) || /^(INPUT|TEXTAREA)$/.test(e.target.tagName)) return;
  const key = e.key.toLowerCase();
  if (key === "z" || key === "y") { e.preventDefault(); if (key === "y" || e.shiftKey) travel("future", "past"); else travel("past", "future"); }
});

setLanguage(pickLocale([new URLSearchParams(location.search).get("lang"), load(), ...(navigator.languages ?? [navigator.language])]));
render();
loadFiles();
