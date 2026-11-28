"""Generate the original 16-pixel art used by Site Echo; no image dependencies."""
from pathlib import Path
import json
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/siteecho"


def write_json(path, value):
    target = ROOT / path
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(value, indent=2) + "\n")


def png(name, paint):
    pixels = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]

    def rect(x0, y0, x1, y1, color):
        for y in range(y0, y1):
            for x in range(x0, x1):
                pixels[y][x] = (*color, 255)

    paint(rect)
    raw = b"".join(b"\0" + b"".join(bytes(pixel) for pixel in row) for row in pixels)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    output = b"\x89PNG\r\n\x1a\n"
    output += chunk(b"IHDR", struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0))
    output += chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    target = ROOT / "textures" / name
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(output)


def console(rect):
    rect(0, 0, 16, 16, (36, 48, 55))
    rect(1, 1, 15, 15, (70, 88, 97))
    rect(3, 3, 13, 10, (8, 24, 34))
    rect(4, 4, 12, 7, (33, 179, 190))
    rect(5, 11, 7, 13, (219, 74, 57))
    rect(9, 11, 11, 13, (97, 215, 145))


def core(rect):
    rect(0, 0, 16, 16, (17, 51, 59))
    rect(1, 1, 15, 15, (30, 94, 105))
    rect(4, 4, 12, 12, (36, 200, 214))
    rect(6, 6, 10, 10, (212, 255, 250))


def keycard(rect):
    rect(1, 3, 15, 13, (60, 78, 83))
    rect(2, 4, 14, 12, (204, 226, 222))
    rect(2, 4, 14, 7, (22, 130, 147))
    rect(4, 9, 9, 10, (35, 67, 75))
    rect(11, 8, 13, 11, (197, 61, 51))


def journal(rect):
    rect(2, 1, 14, 15, (20, 37, 43))
    rect(4, 2, 13, 14, (73, 93, 102))
    rect(6, 4, 11, 5, (91, 224, 227))
    rect(6, 7, 11, 8, (176, 191, 190))
    rect(6, 10, 10, 11, (176, 191, 190))


def blade(rect):
    rect(2, 11, 6, 13, (77, 56, 41))
    rect(5, 9, 9, 11, (46, 58, 65))
    rect(6, 6, 9, 9, (33, 194, 211))
    rect(8, 3, 11, 7, (93, 229, 231))
    rect(10, 1, 12, 4, (214, 255, 249))


for name, painter in [
    ("block/console.png", console), ("block/core.png", core),
    ("item/site_keycard.png", keycard), ("item/field_journal.png", journal),
    ("item/resonance_blade.png", blade),
]:
    png(name, painter)


def metal(rect):
    rect(0, 0, 16, 16, (45, 53, 59))
    for y in range(2, 16, 3):
        rect(1, y, 15, y + 1, (51, 61, 67))
    for x in [1, 14]:
        for y in [1, 14]:
            rect(x, y, x+1, y+1, (128, 143, 148))


def panel(rect):
    rect(0, 0, 16, 16, (147, 157, 153))
    rect(1, 1, 15, 15, (176, 183, 173))
    rect(0, 10, 16, 13, (33, 99, 101))
    rect(1, 2, 2, 9, (191, 195, 181))
    for x in [2, 13]:
        for y in [2, 14]:
            rect(x, y, x+1, y+1, (70, 80, 76))


def tile(rect):
    metal(rect)
    rect(0, 0, 16, 1, (19, 26, 29))
    rect(0, 0, 1, 16, (19, 26, 29))
    for y in range(3, 14, 4):
        for x in range(3, 14, 4):
            rect(x, y, x+2, y+1, (84, 94, 96))


def hazard(rect):
    tile(rect)
    for x in range(16):
        for y in range(3, 13):
            rect(x, y, x+1, y+1, (188, 145, 40) if (x+y)//4 % 2 else (23, 27, 27))


def vent(rect):
    metal(rect)
    for y in range(3, 14, 3):
        rect(3, y, 13, y+1, (9, 17, 21))
        rect(3, y+1, 13, y+2, (83, 95, 97))


def lamp(rect):
    metal(rect)
    rect(3, 3, 13, 13, (76, 15, 19))
    rect(4, 4, 12, 12, (199, 44, 35))
    rect(5, 5, 11, 7, (255, 157, 91))
    rect(2, 8, 14, 9, (30, 33, 34))


def archive(rect):
    metal(rect)
    for y in [2, 7, 12]:
        rect(2, y, 14, y+3, (29, 34, 36))
        for x in [3, 6, 9]:
            rect(x, y, x+2, y+2, (143, 130, 94))
        rect(12, y, 13, y+2, (76, 137, 137))


def keys(rect):
    metal(rect)
    for y in [4, 7, 10]:
        for x in range(3, 13, 3):
            rect(x, y, x+2, y+1, (135, 160, 155))
    rect(12, 12, 14, 14, (185, 49, 40))


def sigil(rect):
    tile(rect)
    rect(3, 3, 13, 4, (63, 207, 207))
    rect(3, 12, 13, 13, (63, 207, 207))
    rect(3, 4, 4, 12, (63, 207, 207))
    rect(12, 4, 13, 12, (63, 207, 207))
    rect(7, 5, 9, 11, (161, 246, 231))
    rect(5, 7, 11, 9, (161, 246, 231))


def fork(rect):
    rect(7, 6, 9, 15, (87, 103, 106))
    rect(4, 2, 6, 8, (81, 204, 210))
    rect(10, 2, 12, 8, (81, 204, 210))
    rect(4, 7, 12, 9, (141, 233, 224))
    rect(6, 12, 10, 15, (37, 47, 51))


png("item/tuning_fork.png", fork)


for name, painter in [("metal", metal), ("console_keys", keys),
                      ("containment_panel", panel), ("reinforced_tile", tile),
                      ("hazard_tile", hazard), ("vent_panel", vent),
                      ("emergency_lamp", lamp), ("archive_rack", archive), ("sigil_floor", sigil)]:
    png(f"block/{name}.png", painter)


def face(texture):
    return {side: {"texture": texture, "uv": [0, 0, 16, 16]}
            for side in ["north", "east", "south", "west", "up", "down"]}


def element(start, end, texture="#metal", overrides=None):
    faces = face(texture)
    for side, tex in (overrides or {}).items():
        faces[side]["texture"] = tex
    return {"from": start, "to": end, "faces": faces}


for name in ["security_console", "echo_core"]:
    write_json(f"blockstates/{name}.json", {"variants": {
        f"facing={direction}": {"model": f"siteecho:block/{name}", "y": rotation}
        for direction, rotation in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]
    }})

write_json("models/block/security_console.json", {
    "parent": "minecraft:block/block",
    "textures": {"metal": "siteecho:block/metal", "screen": "siteecho:block/console",
                 "keys": "siteecho:block/console_keys", "particle": "siteecho:block/metal"},
    "elements": [
        element([1, 0, 1], [15, 2, 15]),
        element([4, 2, 5], [12, 9, 12]),
        element([1, 9, 2], [15, 11, 15], overrides={"up": "#keys"}),
        element([2, 11, 9], [14, 16, 13], overrides={"north": "#screen"}),
    ],
})
write_json("models/block/echo_core.json", {
    "parent": "minecraft:block/block",
    "textures": {"metal": "siteecho:block/metal", "core": "siteecho:block/core",
                 "particle": "siteecho:block/core"},
    "elements": [
        element([0, 0, 0], [16, 3, 16]),
        element([2, 3, 2], [4, 13, 4]), element([12, 3, 2], [14, 13, 4]),
        element([2, 3, 12], [4, 13, 14]), element([12, 3, 12], [14, 13, 14]),
        element([5, 5, 5], [11, 11, 11], "#core"),
        element([0, 13, 0], [16, 16, 16]),
    ],
})

blocks = ["containment_panel", "reinforced_tile", "hazard_tile", "vent_panel", "emergency_lamp", "archive_rack", "sigil_floor"]
for block in blocks:
    write_json(f"blockstates/{block}.json", {"variants": {"": {"model": f"siteecho:block/{block}"}}})
    write_json(f"models/block/{block}.json", {
        "parent": "minecraft:block/cube_all", "textures": {"all": f"siteecho:block/{block}"}
    })
    loot = ROOT.parents[1] / "data/siteecho/loot_tables/blocks" / f"{block}.json"
    loot.parent.mkdir(parents=True, exist_ok=True)
    loot.write_text(json.dumps({"type": "minecraft:block", "pools": [{"rolls": 1,
        "conditions": [{"condition": "minecraft:survives_explosion"}],
        "entries": [{"type": "minecraft:item", "name": f"siteecho:{block}"}]}]}, indent=2)+"\n")

for block in ["security_console", "echo_core", *blocks]:
    write_json(f"models/item/{block}.json", {"parent": f"siteecho:block/{block}"})
for item in ["site_keycard", "field_journal", "resonance_blade", "tuning_fork"]:
    write_json(f"models/item/{item}.json", {
        "parent": "item/handheld" if item in ["resonance_blade", "tuning_fork"] else "item/generated",
        "textures": {"layer0": f"siteecho:item/{item}"},
    })

write_json("lang/en_us.json", {
    "itemGroup.siteecho": "Site Echo",
    "item.siteecho.field_journal": "Field Journal",
    "item.siteecho.site_keycard": "Site Echo Keycard",
    "item.siteecho.resonance_blade": "Resonance Blade",
    "item.siteecho.tuning_fork": "Tuning Fork",
    "block.siteecho.security_console": "Security Console",
    "block.siteecho.echo_core": "Echo Core",
    **{f"block.siteecho.{name}": name.replace("_", " ").title() for name in blocks},
})

# Survival recipes for the construction kit. Story rewards remain uncraftable.
recipes = {
    'containment_panel': (4, ['minecraft:iron_ingot', 'minecraft:stone', 'minecraft:stone']),
    'reinforced_tile': (4, ['minecraft:iron_nugget', 'minecraft:deepslate', 'minecraft:deepslate']),
    'hazard_tile': (2, ['siteecho:reinforced_tile', 'minecraft:yellow_dye', 'minecraft:black_dye']),
    'vent_panel': (2, ['siteecho:reinforced_tile', 'minecraft:iron_bars']),
    'emergency_lamp': (1, ['siteecho:containment_panel', 'minecraft:redstone', 'minecraft:glowstone_dust']),
    'archive_rack': (1, ['siteecho:reinforced_tile', 'minecraft:paper', 'minecraft:chest']),
    'sigil_floor': (1, ['siteecho:reinforced_tile', 'minecraft:amethyst_shard', 'minecraft:glowstone_dust']),
    'tuning_fork': (1, ['minecraft:iron_ingot', 'minecraft:iron_ingot', 'minecraft:amethyst_shard']),
}
for name, (count, ingredients) in recipes.items():
    target = ROOT.parents[1] / f'data/siteecho/recipes/{name}.json'
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps({
        'type': 'minecraft:crafting_shapeless', 'group': 'siteecho',
        'ingredients': [{'item': item} for item in ingredients],
        'result': {'item': f'siteecho:{name}', 'count': count},
    }, indent=2) + '\n')

language = json.loads((ROOT / 'lang/en_us.json').read_text())
language.update({
    'screen.siteecho.codex': 'Site Echo — Field Codex',
    'screen.siteecho.tab.objectives': 'Objectives',
    'screen.siteecho.tab.lore': 'Lore',
    'screen.siteecho.tab.bestiary': 'Bestiary',
    'screen.siteecho.tab.spells': 'Spells',
    'screen.siteecho.site': 'Site coordinates: %s, %s, %s',
    'screen.siteecho.undiscovered': 'No entries discovered yet. Read recovered records and investigate the site.',
    'screen.siteecho.scroll': 'Scroll to read more',
    'hud.siteecho.resonance': 'Resonance',
    'hud.siteecho.dissonance': 'Dissonance',
    'magic.siteecho.low_resonance': 'Not enough Resonance. Stand on a Sigil Floor or near the Echo Core.',
    'magic.siteecho.learned_pulse': 'Frequency learned: Pulse. It reveals nearby living creatures, costs Resonance and raises Dissonance.',
    'spell.siteecho.pulse': 'PULSE — Right-click the Tuning Fork to reveal nearby creatures briefly. Casting spends Resonance and raises Dissonance. Stand on Sigil Floor or near the Site Echo Core to recharge. Light helps calm Dissonance.',
    'story.siteecho.objective.prologue': 'PROLOGUE — A signal waits in the static. Use /siteecho start on open ground to trace it.',
    'story.siteecho.objective.security': 'I — DEAD AIR. Read Vale\'s log in the security cache. Hold the keycard and use the console to open the inner seal.',
    'story.siteecho.objective.breach': 'II — THE BREACH. Defeat Echo Breach inside containment. The console can check whether it is still active.',
    'story.siteecho.objective.core_recovery': 'II — THE SIGNAL. The breach has fallen. Approach the glowing Echo Core and recover its transmission.',
    'story.siteecho.objective.interlude': 'INTERLUDE — Transmission secured. Keep the Resonance Blade and collect the archive, infirmary and relay records. The investigation continues.',
    'codex.siteecho.signal': 'THE SIGNAL\nIt preserves memories in stone and metal. Site Echo recorded your footsteps before you arrived.',
    'codex.siteecho.vale_log': 'VALE\nThe recorder ran without power. Vale left her keycard in the security cache and warned you not to answer when the core calls your name.',
    'codex.siteecho.recording_00': 'RECORDING 00\nTomorrow, an investigator will arrive. The archive already knows the sound of their footsteps. The signal is a memory seeking someone to remember it.',
    'codex.siteecho.intake': 'INTAKE RECORD\nEvery patient dreamed of a room with one empty chair. When the chairs were removed, the patients began standing in circles.',
    'codex.siteecho.relay': 'RELAY NINE\nThe unpowered antenna was still transmitting. Every time the wire was cut, the signal returned closer.',
    'codex.siteecho.echo_breach': 'ECHO BREACH\nSomething moved inside the sealed chamber. Its defeat exposed the Echo Core. The recovered blade outlines living targets in light.',
})
write_json('lang/en_us.json', language)
