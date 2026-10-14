import assert from "node:assert/strict";
import { inflateSync } from "node:zlib";
import { test } from "node:test";
import { gradientPng } from "./png";
import {
  InvalidPassRequest,
  buildGenericObject,
  heroImageUrl,
  parsePassRequest,
  passContentFrom,
  passObjectId,
  unsignedSaveJwt,
} from "./wallet";

test("parsePassRequest accepts valid input and rejects path tricks", () => {
  assert.deepEqual(parsePassRequest({ kind: "skin", id: "skin_phosphor" }), { kind: "skin", id: "skin_phosphor" });
  for (const bad of [null, {}, { kind: "user", id: "x" }, { kind: "skin", id: "../users/a" }, { kind: "creation", id: "" }]) {
    assert.throws(() => parsePassRequest(bad), InvalidPassRequest);
  }
});

test("passContentFrom maps skins and creations, sanitizing colors", () => {
  const skin = passContentFrom("skin", {
    name: "Phosphor",
    creator: "WalletSkins",
    holderName: "ALEX MORI",
    style: { backgroundType: "GRADIENT", solidColor: "#7fee64", gradientColors: ["#7fee64", "javascript:", "#18B759"] },
  });
  assert.deepEqual(skin, { name: "Phosphor", holder: "ALEX MORI", subtitle: "WalletSkins", colors: ["#7FEE64", "#18B759"] });

  const creation = passContentFrom("creation", {
    name: "Mine",
    cardholderName: "",
    cardSubtitle: "Gym",
    style: { backgroundType: "SOLID", solidColor: "#123456", gradientColors: ["#FFFFFF"] },
  });
  assert.deepEqual(creation, { name: "Mine", holder: "WALLETSKINS", subtitle: "Gym", colors: ["#123456"] });

  assert.deepEqual(passContentFrom("skin", {}).colors, ["#181818"]);
});

test("passObjectId is deterministic, per user, and wallet-safe", () => {
  const a = passObjectId("3388000000012345678", "uid1", { kind: "skin", id: "s1" });
  assert.equal(a, passObjectId("3388000000012345678", "uid1", { kind: "skin", id: "s1" }));
  assert.notEqual(a, passObjectId("3388000000012345678", "uid2", { kind: "skin", id: "s1" }));
  assert.match(a, /^3388000000012345678\.[0-9a-f]{32}$/);
});

test("generic object and JWT carry the expected fields", () => {
  const content = { name: "Phosphor", holder: "ALEX", subtitle: "WalletSkins", colors: ["#7FEE64", "#18B759"] };
  const heroUrl = heroImageUrl("https://example/skinHero", content.colors);
  assert.equal(heroUrl, "https://example/skinHero?c=7FEE64,18B759");

  const obj = buildGenericObject({ objectId: "1.a", classId: "1.c", content, heroUrl });
  assert.equal(obj.hexBackgroundColor, "#7FEE64");
  assert.equal(obj.header.defaultValue.value, "ALEX");
  assert.equal("logo" in obj, false);

  const [header, claims] = unsignedSaveJwt("sa@x.iam.gserviceaccount.com", "1.a", 100)
    .split(".")
    .map((part) => JSON.parse(Buffer.from(part, "base64url").toString()));
  assert.equal(header.alg, "RS256");
  assert.equal(claims.typ, "savetowallet");
  assert.deepEqual(claims.payload, { genericObjects: [{ id: "1.a" }] });
});

test("gradientPng produces a valid RGB PNG whose corners match the stops", () => {
  const png = gradientPng(4, 2, ["#FF0000", "#0000FF"]);
  assert.deepEqual([...png.subarray(0, 8)], [0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]);
  assert.equal(png.readUInt32BE(16), 4);
  assert.equal(png.readUInt32BE(20), 2);

  const idatLength = png.readUInt32BE(33);
  const raw = inflateSync(png.subarray(41, 41 + idatLength));
  const rowBytes = 4 * 3 + 1;
  assert.deepEqual([...raw.subarray(1, 4)], [255, 0, 0]); // top-left
  assert.deepEqual([...raw.subarray(rowBytes + 1 + 9, rowBytes + 1 + 12)], [0, 0, 255]); // bottom-right

  assert.throws(() => gradientPng(2, 2, ["red"]));
});
