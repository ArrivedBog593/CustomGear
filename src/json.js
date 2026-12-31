// Reads and writes JSON the way the mod does.

/** JSON.parse that also takes // and /* comments, as the mod does. */
export function parseJson(text) {
  text = text.replace(/^\uFEFF/, "");
  try {
    return { value: JSON.parse(text), comments: false };
  } catch (first) {
    let comments = false;
    const bare = text.replace(/"(?:\\.|[^"\\\n])*"|\/\/[^\n]*|\/\*[\s\S]*?\*\//g, m => {
      if (m[0] === '"') return m;
      comments = true;
      return m.replace(/[^\n]/g, " ");
    });
    if (!comments) throw first;
    return { value: JSON.parse(bare), comments };
  }
}

const flat = v => v === null || typeof v !== "object";

/** Pretty JSON that keeps short lists and objects on one line. */
export function format(v, indent = 0) {
  if (flat(v)) return JSON.stringify(v);
  const list = Array.isArray(v);
  const parts = list ? v.map(x => [null, x]) : Object.entries(v);
  if (!parts.length) return list ? "[]" : "{}";
  const pad = "  ".repeat(indent + 1);
  if (indent > 0 && parts.every(([, x]) => flat(x))) {
    const line = parts.map(([k, x]) => (list ? "" : JSON.stringify(k) + ": ") + JSON.stringify(x)).join(", ");
    if (line.length + indent * 2 <= 96) return list ? `[${line}]` : `{ ${line} }`;
  }
  const body = parts.map(([k, x]) => pad + (list ? "" : JSON.stringify(k) + ": ") + format(x, indent + 1)).join(",\n");
  return (list ? "[\n" : "{\n") + body + "\n" + "  ".repeat(indent) + (list ? "]" : "}");
}
