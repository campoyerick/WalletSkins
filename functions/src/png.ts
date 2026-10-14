import { crc32, deflateSync } from "node:zlib";

const HEX_COLOR = /^#?([0-9A-Fa-f]{6})$/;

export function isHexColor(value: unknown): value is string {
  return typeof value === "string" && HEX_COLOR.test(value);
}

function toRgb(hex: string): [number, number, number] {
  const n = parseInt(hex.replace("#", ""), 16);
  return [(n >> 16) & 0xff, (n >> 8) & 0xff, n & 0xff];
}

function chunk(type: string, data: Buffer): Buffer {
  const length = Buffer.alloc(4);
  length.writeUInt32BE(data.length);
  const body = Buffer.concat([Buffer.from(type, "ascii"), data]);
  const crc = Buffer.alloc(4);
  crc.writeUInt32BE(crc32(body));
  return Buffer.concat([length, body, crc]);
}

/**
 * Encodes an RGB PNG of a diagonal (top-left → bottom-right) multi-stop gradient,
 * matching Compose's default Brush.linearGradient direction used by the in-app card preview.
 */
export function gradientPng(width: number, height: number, colors: string[]): Buffer {
  if (colors.length === 0 || !colors.every(isHexColor)) {
    throw new Error("gradientPng: colors must be 1+ hex colors");
  }
  const stops = (colors.length === 1 ? [colors[0], colors[0]] : colors).map(toRgb);
  const segments = stops.length - 1;
  const span = width + height - 2 || 1;

  const rowBytes = width * 3 + 1;
  const raw = Buffer.alloc(rowBytes * height);
  for (let y = 0; y < height; y++) {
    raw[y * rowBytes] = 0; // filter: none
    for (let x = 0; x < width; x++) {
      const t = (x + y) / span;
      const pos = Math.min(t * segments, segments - 1e-9);
      const i = Math.floor(pos);
      const f = pos - i;
      const a = stops[i];
      const b = stops[i + 1];
      const o = y * rowBytes + 1 + x * 3;
      raw[o] = Math.round(a[0] + (b[0] - a[0]) * f);
      raw[o + 1] = Math.round(a[1] + (b[1] - a[1]) * f);
      raw[o + 2] = Math.round(a[2] + (b[2] - a[2]) * f);
    }
  }

  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8; // bit depth
  ihdr[9] = 2; // color type: truecolor RGB
  return Buffer.concat([
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    chunk("IHDR", ihdr),
    chunk("IDAT", deflateSync(raw)),
    chunk("IEND", Buffer.alloc(0)),
  ]);
}
