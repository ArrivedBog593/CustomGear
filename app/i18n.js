// The languages: one module per language in app/locales/. The language comes
// from ?lang=, then the saved choice, then the browser, falling back to English.

import en from "./locales/en.js";
import es from "./locales/es.js";

/** Supported languages, in the order the menu shows them. */
export const LOCALES = { en, es };
export const DEFAULT_LOCALE = "en";

let messages = LOCALES[DEFAULT_LOCALE];
const fallback = LOCALES[DEFAULT_LOCALE];

/** First supported language among the requested ones: "pt-BR" takes pt-br, or else pt. */
export function pickLocale(requested = []) {
  for (const tag of requested) {
    if (!tag) continue;
    const lower = String(tag).toLowerCase();
    for (const code of [lower, lower.split("-")[0]]) if (Object.hasOwn(LOCALES, code)) return code;
  }
  return DEFAULT_LOCALE;
}

export function setLanguage(code) { messages = LOCALES[code] ?? fallback; }
export const language = () => messages.lang;

/** Whether there is a text with that key, in any language. */
export const hasText = key => Object.hasOwn(fallback.strings, key);

/** The text in the chosen language, or in English while it has no translation. */
export function t(key, vars = {}) {
  const text = messages.strings[key] || fallback.strings[key] || key;
  return text.replace(/\{(\w+)}/g, (all, name) => name in vars ? String(vars[name]) : all);
}

/** Fills the elements marked with data-i18n (text) or data-i18n-<attribute>. */
export function applyStatic(root) {
  for (const el of root.querySelectorAll("[data-i18n]")) el.textContent = t(el.dataset.i18n);
  for (const el of root.querySelectorAll("[data-i18n-aria-label]")) el.setAttribute("aria-label", t(el.getAttribute("data-i18n-aria-label")));
}
