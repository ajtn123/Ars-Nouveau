// SPDX-License-Identifier: LGPL-3.0-only
// Run with Node 22.15 or newer. Only this source is needed to rebuild the art and geometry.
import { writeFileSync } from 'node:fs';
import { crc32, deflateSync } from 'node:zlib';

const root = new URL('../src/main/resources/assets/ars_nouveau/', import.meta.url);
const model = 'ars_nouveau:block/large_source_jar';
const size = 128;
const rgba = Buffer.alloc(size * (1 + size * 4));

// Each painted texel corresponds to one model pixel. Minecraft UVs use a 16-unit square.
function tile(u, v, w, h, brush) {
    for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
        const c = brush(x, y);
        if (c !== undefined) rgba.writeUInt32BE(c * 256 + 255, (y + v) * (1 + size * 4) + 1 + 4 * (u + x));
    }
    return { uv: [u, v, u + w, v + h].map(n => n * 16 / size), texture: '#jar' };
}

const ink = 0x211936, dark = 0x33294e, violet = 0x514471, slate = 0x716792, silver = 0xb1b4d7;
const bronze = 0x88452f, copper = 0xc27442, gold = 0xefa957, sun = 0xffda80, ivory = 0xfff5c4;
const jade = 0x307986, teal = 0x3db7b2, mint = 0x85ffeb, white = 0xf0ffff;
const jam = 0x631984, lilac = 0xae4edd, rose = 0xf198ff;
const glass = 0x94d4e7, sky = 0xc4f6fc;

// A compass rose inlaid in the foot and lid. The four points on the axes are longer.
function compass(w, outside) {
    return (x, y) => {
        const a = Math.abs(x + .5 - w / 2), b = Math.abs(y + .5 - w / 2);
        const d = Math.max(a, b), e = Math.min(a, b);
        const rim = w / 2 - .5 - d;
        if (rim === 0) return (x + y) % 7 === 1 ? slate : violet;
        if (rim === 1) return e < 2 || e > w / 2 - 6 ? sun : copper;
        if (rim === 2) return ink;
        if (a + b < 4) return x + y < w - 1 ? mint : teal;
        if (a + b === 4) return ink;
        if (d + 2.25 * e < 13 || (d - e < 2 && d < 7))
            return (x < w / 2) !== (y < w / 2) ? gold : ivory;
        if (d + 2.25 * e < 15 || (d - e < 3 && d < 8)) return bronze;
        if (e === 6.5 && d === 9.5) return mint;
        return outside && d + e > 18 ? violet : ((x ^ y) & 4) ? dark : 0x3b2c58;
    };
}
const floor = tile(0, 0, 32, 32, compass(32, false));
const lid = tile(34, 0, 30, 30, compass(30, true));
const sole = tile(66, 0, 36, 36, (x, y) => {
    const d = Math.min(x, y, 35 - x, 35 - y);
    return [ink, violet, dark, copper, ink][d] ?? dark;
});
const gem = tile(105, 0, 8, 8, (x, y) => {
    const d = Math.abs(x - 3.5) + Math.abs(y - 3.5);
    if (d >= 6) return bronze;
    if (d >= 5) return sun;
    if (d >= 4) return jam;
    if (x === 2 && y === 2 || x === 3 && y === 1) return white;
    return [rose, lilac, jam][x + y < 6 ? 0 : y < 6 ? 1 : 2];
});
const jewelSide = tile(105, 10, 8, 2, (x, y) => y === 0 ? [gold, jam, lilac, rose, lilac, jam, jam, gold][x] : bronze);
const finial = tile(105, 14, 4, 4, (x, y) => x && y && x < 3 && y < 3 ? mint : x + y < 4 ? sun : copper);
const cap = tile(105, 20, 4, 2, (x, y) => [[sun, ivory, sun, copper], [copper, gold, bronze, bronze]][y][x]);
const base = tile(0, 38, 36, 4, (x, y) => {
    const t = Math.min(x, 35 - x);
    if (y === 3) return ink;
    if (t < 3 || t === 7 || t === 14) return [sun, gold, copper][y];
    if (t === 17 || t === 16 && y === 1) return y === 1 ? mint : jade;
    return [slate, violet, dark][y];
});
const lip = tile(0, 44, 32, 2, (x, y) => y ? bronze : (x + 1) % 8 < 2 ? ivory : gold);
const crown = tile(0, 48, 30, 4, (x, y) => {
    const a = Math.min(x, 29 - x), d = Math.abs(a - 7);
    if (a < 2 || a === 13 && y > 0) return [ivory, gold, copper, bronze][y];
    if (d === 0 && y === 2) return mint;
    if (d + Math.abs(y - 2) === 1) return copper;
    return [slate, violet, dark, ink][y];
});
const throat = tile(0, 54, 24, 2, (x, y) => y === 0 ? bronze : [copper, gold, ivory, gold][x % 4]);
const shoulder = tile(0, 57, 30, 1, x => x % 8 < 2 ? ivory : gold);
const joining = tile(0, 59, 32, 3, (x, y) => {
    const a = Math.min(x, 31 - x);
    if (a === 15 || a === 14 && y === 1) return y === 1 ? mint : teal;
    return [sun, a % 4 ? dark : gold, copper][y];
});

// Strips of glass carry highlights with clear gaps for the animated Source surface.
function windowPane(u, v, height, edge) {
    return tile(u, v, 30, height, (x, y) => {
        if (edge === 'bottom' && y === height - 1 || edge === 'top' && y === 0) return sky;
        if (x === 2 || x === 27) return glass;
        if (x === 4 && (y + height) % 7 < 4) return sky;
        if (x === 25 && y % 8 === 4) return glass;
        if (edge === 'body') {
            if ((x + y === 13 || x + y === 17) && (x === 7 || x === 8)) return sky;
            if (x >= 20 && x < 23 && x + y === 33) return glass;
        }
        if (edge === 'top' && Math.min(x, 29 - x) + y === 7) return white;
    });
}
const middleGlass = windowPane(36, 38, 16, 'body');
const lowerGlass = windowPane(68, 38, 10, 'bottom');
const upperGlass = windowPane(68, 50, 7, 'top');
const post = tile(100, 38, 4, 16, (x, y) => {
    if (x === 0) return slate;
    if (x === 3) return ink;
    if (x === 1) return y % 8 < 2 ? gold : copper;
    return dark;
});
const footPost = tile(106, 38, 4, 10, (x, y) => {
    if (y === 0 || y === 5) return [sun, ivory, gold, bronze][x];
    if (y > 5) return [slate, violet, dark, ink][x];
    return [copper, mint, teal, bronze][x];
});
const collar = tile(112, 38, 4, 7, (x, y) =>
    y === 0 || y === 6 ? [sun, ivory, gold, bronze][x] : [slate, violet, dark, ink][x]);
const leaf = tile(0, 64, 24, 9, (x, y) => {
    const a = Math.min(x, 23 - x), d = 11 - a, r = d + Math.abs(y - 4);
    if (r <= 1) return y <= 3 ? white : mint;
    if (r <= 2) return y <= 4 ? teal : jade;
    if (r === 3) return ink;
    if (r === 4) return y < 4 ? ivory : gold;
    if (r === 5) return bronze;
    // Inlaid leaves rise from each end towards the centre setting.
    const curve = [2, 3, 5, 6, 6, 6, 5, 5, 4, 4, 5, 6][a];
    if (y === curve) return sun;
    if (y > curve) return y === curve + 1 ? copper : y === 8 ? dark : violet;
    if (a > 1 && a < 5 && a + y === 6) return gold;
});
const diadem = tile(26, 64, 30, 6, (x, y) => {
    const d = Math.abs(x - 14.5) - .5;
    if (y === 0) return copper;
    if (y === 1) return sun;
    if (d + y === 5) return gold;
    if (d + y < 5) return d === 0 ? mint : jade;
    if (d > 9 && d - 8 === y) return gold;
});
const plain = tile(58, 64, 4, 4, () => dark);
const trim = tile(64, 64, 4, 4, () => gold);

// Blocks cover a 3×3 footprint. Only the central block in each horizontal slice emits faces.
const directions = ['north', 'east', 'south', 'west'];
const sides = face => Object.fromEntries(directions.map(dir => [dir, face]));
const cube = (from, to, faces) => ({ from, to, faces });
const square = (width, lo, hi, side, up, down) => {
    const a = 8 - width / 2, b = 8 + width / 2;
    return cube([a, lo, a], [b, hi, b], { ...sides(side), up, down });
};
function pillars(lo, hi, side, up) {
    return [-9, 21].flatMap(x => [-9, 21].map(z =>
        cube([x, lo, z], [x + 4, hi, z + 4], { ...sides(side), up })));
}

// The pierced ornaments have a single outer face. There are no solid inner walls
// between the player and the Source, or horizontal panes across a stacked column.
function ornaments(width, lo, hi, distance, face) {
    const a = 8 - width / 2, b = 8 + width / 2, f = 8 - distance, t = 8 + distance;
    return [
        cube([a, lo, f], [b, hi, f + 1], { north: face }),
        cube([a, lo, t - 1], [b, hi, t], { south: face }),
        cube([f, lo, a], [f + 1, hi, b], { west: face }),
        cube([t - 1, lo, a], [t, hi, b], { east: face }),
    ];
}
const bottom = [
    square(36, 0, 4, base, sole, sole),
    square(32, 4, 6, lip, floor, plain),
    square(30, 6, 16, lowerGlass),
    ...pillars(6, 16, footPost),
    ...ornaments(24, 6, 15, 18, leaf),
];
const mid = [square(30, 0, 16, middleGlass), ...pillars(0, 16, post)];
const seam = [
    ...mid,
    ...ornaments(32, 0, 3, 16, joining),
];
const top = [
    square(30, 0, 7, upperGlass),
    ...pillars(0, 7, collar),
    ...pillars(7, 14, collar),
    ...pillars(14, 16, cap, finial),
    ...ornaments(30, 1, 7, 15.5, diadem),
    square(30, 7, 8, shoulder, lid, plain),
    square(24, 8, 10, throat),
    square(30, 10, 14, crown, lid, plain),
    square(8, 14, 16, jewelSide, gem, trim),
];

// The inventory model uses the same artwork at 3/4 scale about the assembly centre.
// This also keeps the Laureril variant's separately rendered bands in register.
const item = [bottom, mid, top].flatMap((layer, i) => layer.map(element => {
    const scale = ([x, y, z]) => [8 + (x - 8) * .75, 8 + (y + i * 16 - 24) * .75, 8 + (z - 8) * .75];
    return cube(scale(element.from), scale(element.to), element.faces);
}));
function transform(rotation, translation, factor) {
    return { rotation, translation, scale: Array(3).fill(factor) };
}
const hand = transform([75, 45, 0], [0, 2.5, 0], .17);
const display = {
    gui: transform([27, 222, 0], [0, 0, 0], .295),
    ground: transform([0, 0, 0], [0, 3, 0], .12),
    fixed: transform([0, 0, 0], [0, 0, 0], .24),
    thirdperson_righthand: hand, thirdperson_lefthand: hand,
    firstperson_righthand: transform([0, 45, 0], [0, 0, 0], .18),
    firstperson_lefthand: transform([0, 225, 0], [0, 0, 0], .18),
};

function save(path, data) {
    // Keep the numeric arrays on one line so that geometry changes can be reviewed.
    const json = JSON.stringify(data, null, 2).replace(/\[[\s0-9.,-]+\]/g, a => JSON.stringify(JSON.parse(a)));
    writeFileSync(new URL(path + '.json', root), json + '\n');
}
for (const [name, elements] of Object.entries({ bottom, mid, seam, top, item, empty: [] })) {
    save('models/block/large_source_jar/' + name, {
        ambientocclusion: false,
        render_type: 'minecraft:cutout',
        textures: { jar: model, particle: model },
        elements,
        display: name === 'item' ? display : undefined,
    });
}
save('models/item/large_source_jar', { parent: model + '/item', gui_light: 'side' });

function center(part_y, name, joined) {
    return { when: { part_x: '1', part_z: '1', part_y, joined }, apply: { model: model + '/' + name } };
}
save('blockstates/large_source_jar', { multipart: [
    center('0', 'bottom', 'false'),
    center('0', 'seam', 'true'),
    center('1', 'mid'),
    center('2', 'mid', 'true'),
    center('2', 'top', 'false'),
    { when: { OR: [{ part_x: '0|2' }, { part_z: '0|2' }] }, apply: { model: model + '/empty' } },
] });

// A single RGBA PNG, no image libraries or downloaded textures.
function word(n) {
    const bytes = Buffer.alloc(4);
    bytes.writeUInt32BE(n);
    return bytes;
}
function chunk(type, ...buffers) {
    const payload = Buffer.concat([Buffer.from(type), ...buffers]);
    return Buffer.concat([word(payload.length - 4), payload, word(crc32(payload))]);
}
writeFileSync(new URL('textures/block/large_source_jar.png', root), Buffer.concat([
    Buffer.from('89504e470d0a1a0a', 'hex'),
    chunk('IHDR', word(size), word(size), Buffer.from([8, 6, 0, 0, 0])),
    chunk('IDAT', deflateSync(rgba, { level: 9 })),
    chunk('IEND'),
]));
