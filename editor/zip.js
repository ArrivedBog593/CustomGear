"use strict";
// Reads and writes .zip files in the browser: the plain format, stored or
// deflated, which is what Java and every operating system make and open.
window.CG_ZIP = (() => {

const MAX_BYTES = 256 * 1024 * 1024;  // unpacked, for the whole file

const CRC = Uint32Array.from({ length: 256 }, (_, n) => {
  for (let k = 0; k < 8; k++) n = n & 1 ? 0xEDB88320 ^ (n >>> 1) : n >>> 1;
  return n;
});
function crc32(bytes) {
  let c = 0xFFFFFFFF;
  for (const b of bytes) c = CRC[(c ^ b) & 255] ^ (c >>> 8);
  return (c ^ 0xFFFFFFFF) >>> 0;
}

/** Runs bytes through a (de)compression stream, giving up past a size. */
async function pipe(bytes, stream, limit = Infinity) {
  const reader = new Blob([bytes]).stream().pipeThrough(stream).getReader();
  const parts = [];
  let size = 0;
  for (;;) {
    const { done, value } = await reader.read();
    if (done) break;
    size += value.length;
    if (size > limit) { reader.cancel().catch(() => {}); throw new Error("size"); }
    parts.push(value);
  }
  const out = new Uint8Array(size);
  let at = 0;
  for (const p of parts) { out.set(p, at); at += p.length; }
  return out;
}

/** @return [path, bytes] of every file, folders left out. Throws on anything damaged or unsupported. */
async function read(buffer) {
  const view = new DataView(buffer), bytes = new Uint8Array(buffer);
  // The index is found from the end, where only a comment may follow it.
  let end = buffer.byteLength - 22;
  const first = Math.max(0, end - 65535);
  while (end >= first && view.getUint32(end, true) !== 0x06054b50) end--;
  if (end < first) throw new Error("not a zip");
  const count = view.getUint16(end + 10, true);
  let at = view.getUint32(end + 16, true);
  if (count === 0xFFFF || at === 0xFFFFFFFF) throw new Error("zip64");
  const files = [];
  let total = 0;
  for (let i = 0; i < count; i++) {
    if (view.getUint32(at, true) !== 0x02014b50) throw new Error("damaged");
    const flags = view.getUint16(at + 8, true), method = view.getUint16(at + 10, true);
    const crc = view.getUint32(at + 16, true), packed = view.getUint32(at + 20, true), size = view.getUint32(at + 24, true);
    const nameLength = view.getUint16(at + 28, true), local = view.getUint32(at + 42, true);
    // Some old Windows tools write \ between folders.
    const path = new TextDecoder().decode(bytes.subarray(at + 46, at + 46 + nameLength)).replaceAll("\\", "/");
    at += 46 + nameLength + view.getUint16(at + 30, true) + view.getUint16(at + 32, true);
    if (path.endsWith("/")) continue;
    if (flags & 1) throw new Error("password");
    total += size;
    if (total > MAX_BYTES) throw new Error("too big");
    if (view.getUint32(local, true) !== 0x04034b50) throw new Error("damaged");
    const start = local + 30 + view.getUint16(local + 26, true) + view.getUint16(local + 28, true);
    const raw = bytes.slice(start, start + packed);
    let data;
    if (method === 0) data = raw;
    else if (method === 8) data = await pipe(raw, new DecompressionStream("deflate-raw"), size);
    else throw new Error("method " + method);
    if (data.length !== size || crc32(data) !== crc) throw new Error("damaged");
    files.push([path, data]);
  }
  return files;
}

/** @param files [path, bytes] pairs @return a Blob */
async function write(files) {
  const now = new Date();
  const time = now.getHours() << 11 | now.getMinutes() << 5 | now.getSeconds() >> 1;
  const date = Math.max(0, now.getFullYear() - 1980) << 9 | now.getMonth() + 1 << 5 | now.getDate();
  const parts = [], index = [];
  let offset = 0;
  for (const [path, data] of files) {
    const name = new TextEncoder().encode(path);
    const deflated = await pipe(data, new CompressionStream("deflate-raw"));
    const smaller = deflated.length < data.length;
    const body = smaller ? deflated : data;
    // The fields the local header and the index share, from "version needed" on.
    const common = new DataView(new ArrayBuffer(26));
    common.setUint16(0, 20, true);
    common.setUint16(2, 0x0800, true);  // names in UTF-8
    common.setUint16(4, smaller ? 8 : 0, true);
    common.setUint16(6, time, true);
    common.setUint16(8, date, true);
    common.setUint32(10, crc32(data), true);
    common.setUint32(14, body.length, true);
    common.setUint32(18, data.length, true);
    common.setUint16(22, name.length, true);
    const local = new Uint8Array([0x50, 0x4b, 3, 4]);
    parts.push(local, common.buffer, name, body);
    const tail = new DataView(new ArrayBuffer(14));
    tail.setUint32(10, offset, true);
    index.push(new Uint8Array([0x50, 0x4b, 1, 2, 20, 0]), common.buffer, tail.buffer, name);
    offset += 30 + name.length + body.length;
  }
  const size = index.reduce((n, p) => n + p.byteLength, 0);
  const end = new DataView(new ArrayBuffer(22));
  end.setUint32(0, 0x06054b50, true);
  end.setUint16(8, files.length, true);
  end.setUint16(10, files.length, true);
  end.setUint32(12, size, true);
  end.setUint32(16, offset, true);
  return new Blob([...parts, ...index, end.buffer], { type: "application/zip" });
}

return { read, write };
})();
