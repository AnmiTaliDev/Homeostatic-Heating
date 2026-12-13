import copy
import json
import os

MOD = "homeostatic_heating"
BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "Common", "src", "main", "resources")
ASSETS = os.path.join(BASE, "assets", MOD)
DATA = os.path.join(BASE, "data", MOD)
MC_DATA = os.path.join(BASE, "data", "minecraft")


def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)

    with open(path, "w", encoding="utf-8") as handle:
        json.dump(content, handle, indent=2, ensure_ascii=False)
        handle.write("\n")


def face(texture, uv=None, cull=None):
    entry = {"texture": texture}

    if uv is not None:
        entry["uv"] = uv

    if cull is not None:
        entry["cullface"] = cull

    return entry


def element(frm, to, faces):
    return {"from": frm, "to": to, "faces": faces}


def all_faces(texture, **overrides):
    faces = {name: face(texture) for name in ("north", "south", "east", "west", "up", "down")}

    for name, value in overrides.items():
        faces[name] = value

    return faces


def block_model(name, textures, elements, parent="minecraft:block/block"):
    write(os.path.join(ASSETS, "models", "block", name + ".json"), {"parent": parent, "textures": textures, "elements": elements})


def boiler(lit):
    front = "%s:block/boiler_front_lit" % MOD if lit else "%s:block/boiler_front" % MOD
    textures = {
        "particle": "%s:block/boiler_side" % MOD,
        "side": "%s:block/boiler_side" % MOD,
        "front": front,
        "top": "%s:block/boiler_top" % MOD,
    }
    elements = [
        element([0, 0, 0], [16, 14, 16], all_faces("#side", north=face("#front"), up=face("#side"))),
        element([1, 14, 1], [15, 16, 15], all_faces("#side", up=face("#top", [1, 1, 15, 15]))),
    ]

    block_model("boiler_lit" if lit else "boiler", textures, elements)


def tank(level):
    textures = {
        "particle": "%s:block/tank_side" % MOD,
        "side": "%s:block/tank_side" % MOD,
        "top": "%s:block/tank_top" % MOD,
        "gauge": "%s:block/tank_gauge_%d" % (MOD, level),
    }
    body = all_faces("#side", up=face("#top"), down=face("#top"))
    gauge_uv = [0, 0, 4, 16]
    elements = [
        element([1, 0, 1], [15, 16, 15], body),
        element([0, 1, 2], [16, 15, 14], body),
        element([2, 1, 0], [14, 15, 16], body),
        element([6, 2, -0.5], [10, 14, 0], {"north": face("#gauge", gauge_uv), "up": face("#gauge", [0, 0, 4, 1]), "east": face("#gauge", [0, 0, 1, 16]), "west": face("#gauge", [0, 0, 1, 16])}),
        element([6, 2, 16], [10, 14, 16.5], {"south": face("#gauge", gauge_uv), "up": face("#gauge", [0, 0, 4, 1]), "east": face("#gauge", [0, 0, 1, 16]), "west": face("#gauge", [0, 0, 1, 16])}),
        element([16, 2, 6], [16.5, 14, 10], {"east": face("#gauge", gauge_uv), "up": face("#gauge", [0, 0, 4, 1]), "north": face("#gauge", [0, 0, 1, 16]), "south": face("#gauge", [0, 0, 1, 16])}),
        element([-0.5, 2, 6], [0, 14, 10], {"west": face("#gauge", gauge_uv), "up": face("#gauge", [0, 0, 4, 1]), "north": face("#gauge", [0, 0, 1, 16]), "south": face("#gauge", [0, 0, 1, 16])}),
    ]

    block_model("expansion_tank_%d" % level, textures, elements)


def radiator_elements():
    return [
        element([0, 2, 10], [16, 14, 16], {
            "north": face("#front", [0, 2, 16, 14]),
            "south": face("#back"),
            "east": face("#side", [4, 2, 10, 14]),
            "west": face("#side", [6, 2, 12, 14]),
            "up": face("#back"),
            "down": face("#back"),
        }),
    ]


def radiator(lit):
    textures = {
        "particle": "%s:block/radiator_back" % MOD,
        "front": "%s:block/radiator_on" % MOD if lit else "%s:block/radiator" % MOD,
        "side": "%s:block/radiator_side" % MOD,
        "back": "%s:block/radiator_back" % MOD,
    }

    block_model("radiator_lit" if lit else "radiator", textures, radiator_elements())


def thermostat_elements():
    return [
        element([3, 3, 13], [13, 13, 16], {
            "north": face("#front", [0, 0, 16, 16]),
            "south": face("#side"),
            "east": face("#side"),
            "west": face("#side"),
            "up": face("#side"),
            "down": face("#side"),
        }),
    ]


def thermostat():
    textures = {
        "particle": "%s:block/thermostat_side" % MOD,
        "front": "%s:block/thermostat_front" % MOD,
        "side": "%s:block/thermostat_side" % MOD,
    }

    block_model("thermostat", textures, thermostat_elements())


def centered_item(name, source_textures, elements, shift):
    moved = copy.deepcopy(elements)

    for item in moved:
        item["from"][2] += shift
        item["to"][2] += shift

    write(os.path.join(ASSETS, "models", "item", name + ".json"), {
        "parent": "minecraft:block/block",
        "textures": source_textures,
        "elements": moved,
        "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
            "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
            "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.9, 0.9, 0.9]},
            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.5, 0.5, 0.5]},
            "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.45, 0.45, 0.45]},
        },
    })


def blockstates():
    facing_rotation = {"north": 0, "east": 90, "south": 180, "west": 270}

    for name, unlit, lit in (("boiler", "boiler", "boiler_lit"), ("radiator", "radiator", "radiator_lit")):
        variants = {}

        for facing, rotation in facing_rotation.items():
            for state, model in (("false", unlit), ("true", lit)):
                entry = {"model": "%s:block/%s" % (MOD, model)}

                if rotation:
                    entry["y"] = rotation

                variants["facing=%s,lit=%s" % (facing, state)] = entry

        write(os.path.join(ASSETS, "blockstates", name + ".json"), {"variants": variants})

    variants = {}

    for facing, rotation in facing_rotation.items():
        entry = {"model": "%s:block/thermostat" % MOD}

        if rotation:
            entry["y"] = rotation

        variants["facing=%s" % facing] = entry

    write(os.path.join(ASSETS, "blockstates", "thermostat.json"), {"variants": variants})

    write(os.path.join(ASSETS, "blockstates", "expansion_tank.json"), {
        "variants": {"level=%d" % level: {"model": "%s:block/expansion_tank_%d" % (MOD, level)} for level in range(5)}
    })


def item_models():
    for name, parent in (("boiler", "boiler"), ("expansion_tank", "expansion_tank_2")):
        write(os.path.join(ASSETS, "models", "item", name + ".json"), {"parent": "%s:block/%s" % (MOD, parent)})

    radiator_textures = {
        "particle": "%s:block/radiator_back" % MOD,
        "front": "%s:block/radiator" % MOD,
        "side": "%s:block/radiator_side" % MOD,
        "back": "%s:block/radiator_back" % MOD,
    }
    thermostat_textures = {
        "particle": "%s:block/thermostat_side" % MOD,
        "front": "%s:block/thermostat_front" % MOD,
        "side": "%s:block/thermostat_side" % MOD,
    }

    centered_item("radiator", radiator_textures, radiator_elements(), -5)
    centered_item("thermostat", thermostat_textures, thermostat_elements(), -6.5)

    for name in ("pipe", "pipe_sleeve"):
        write(os.path.join(ASSETS, "models", "item", name + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/%s" % (MOD, name)}})

    write(os.path.join(ASSETS, "models", "item", "screwdriver.json"), {"parent": "minecraft:item/handheld", "textures": {"layer0": "%s:item/screwdriver" % MOD}})


def lang():
    entries = {
        "itemGroup.%s" % MOD: "Homeostatic: Heating",
        "block.%s.boiler" % MOD: "Boiler",
        "block.%s.expansion_tank" % MOD: "Expansion Tank",
        "block.%s.radiator" % MOD: "Radiator",
        "block.%s.thermostat" % MOD: "Thermostat",
        "item.%s.pipe" % MOD: "Copper Pipe",
        "item.%s.pipe_sleeve" % MOD: "Pipe Sleeve",
        "item.%s.screwdriver" % MOD: "Screwdriver",
        "tooltip.%s.pipe" % MOD: "Place on a wall, floor or ceiling. Pipes join automatically.",
        "tooltip.%s.sleeve" % MOD: "Place inside a wall block to let a pipe pass through it.",
        "tooltip.%s.screwdriver" % MOD: "Hold to reveal pipes as lines. Use on a pipe to fasten or unfasten it. Remove an unfastened pipe with a pickaxe.",
        "container.%s.boiler" % MOD: "Boiler",
        "container.%s.thermostat" % MOD: "Thermostat",
        "message.%s.pipe_fastened" % MOD: "Pipe fastened",
        "message.%s.pipe_unfastened" % MOD: "Pipe unfastened",
        "message.%s.pipe_needs_pickaxe" % MOD: "Use a pickaxe to remove the pipe",
        "message.%s.pipe_still_fastened" % MOD: "Unfasten the pipe with a screwdriver first",
        "message.%s.tank_level" % MOD: "Water: %s / %s mB",
        "gui.%s.water" % MOD: "Water: %s / %s mB",
        "gui.%s.radiators" % MOD: "Radiators: %s/%s",
        "gui.%s.status.idle" % MOD: "Idle",
        "gui.%s.status.no_tank" % MOD: "No expansion tank",
        "gui.%s.status.no_water" % MOD: "No water",
        "gui.%s.status.no_fuel" % MOD: "No fuel",
        "gui.%s.status.heating" % MOD: "Heating",
        "gui.%s.status.no_radiators" % MOD: "No radiators",
        "gui.%s.temperature" % MOD: "Now: %s °C / %s °F",
        "gui.%s.no_reading" % MOD: "Now: --",
        "gui.%s.setpoint" % MOD: "Target: %s °C / %s °F",
        "gui.%s.output" % MOD: "Output: %s%%",
        "gui.%s.thermostat_radiators" % MOD: "Radiators in range: %s (%s m)",
    }

    write(os.path.join(ASSETS, "lang", "en_us.json"), entries)
    russian = {
        "itemGroup.%s" % MOD: "Homeostatic: Heating",
        "block.%s.boiler" % MOD: "Котёл",
        "block.%s.expansion_tank" % MOD: "Расширительный бак",
        "block.%s.radiator" % MOD: "Радиатор",
        "block.%s.thermostat" % MOD: "Термостат",
        "item.%s.pipe" % MOD: "Медная труба",
        "item.%s.pipe_sleeve" % MOD: "Проходная гильза",
        "item.%s.screwdriver" % MOD: "Отвёртка",
        "tooltip.%s.pipe" % MOD: "Ставится на стену, пол или потолок. Трубы соединяются автоматически.",
        "tooltip.%s.sleeve" % MOD: "Ставится внутрь блока стены, чтобы труба могла пройти сквозь неё.",
        "tooltip.%s.screwdriver" % MOD: "В руке показывает трубы линиями. Использовать на трубе, чтобы закрепить или открепить её. Открепленную трубу снимают киркой.",
        "container.%s.boiler" % MOD: "Котёл",
        "container.%s.thermostat" % MOD: "Термостат",
        "message.%s.pipe_fastened" % MOD: "Труба закреплена",
        "message.%s.pipe_unfastened" % MOD: "Труба откреплена",
        "message.%s.pipe_needs_pickaxe" % MOD: "Чтобы снять трубу, нужна кирка",
        "message.%s.pipe_still_fastened" % MOD: "Сначала открепите трубу отвёрткой",
        "message.%s.tank_level" % MOD: "Вода: %s / %s мБ",
        "gui.%s.water" % MOD: "Вода: %s / %s мБ",
        "gui.%s.radiators" % MOD: "Радиаторы: %s/%s",
        "gui.%s.status.idle" % MOD: "Простой",
        "gui.%s.status.no_tank" % MOD: "Нет расширительного бака",
        "gui.%s.status.no_water" % MOD: "Нет воды",
        "gui.%s.status.no_fuel" % MOD: "Нет топлива",
        "gui.%s.status.heating" % MOD: "Нагрев",
        "gui.%s.status.no_radiators" % MOD: "Нет радиаторов",
        "gui.%s.temperature" % MOD: "Сейчас: %s °C / %s °F",
        "gui.%s.no_reading" % MOD: "Сейчас: --",
        "gui.%s.setpoint" % MOD: "Цель: %s °C / %s °F",
        "gui.%s.output" % MOD: "Мощность: %s%%",
        "gui.%s.thermostat_radiators" % MOD: "Радиаторов в зоне: %s (%s м)",
    }

    write(os.path.join(ASSETS, "lang", "ru_ru.json"), russian)


def ingredient(name):
    return {"item": name}


def shaped(name, pattern, key, result, count=1):
    write(os.path.join(DATA, "recipes", name + ".json"), {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": pattern,
        "key": {k: ingredient(v) for k, v in key.items()},
        "result": {"item": "%s:%s" % (MOD, result), "count": count},
    })


def recipes():
    shaped("pipe", ["CCC"], {"C": "minecraft:copper_ingot"}, "pipe", 6)
    shaped("screwdriver", ["I", "S"], {"I": "minecraft:iron_ingot", "S": "minecraft:stick"}, "screwdriver")
    shaped("boiler", [" G ", "IFI", "FCF"], {"G": "minecraft:glass", "I": "minecraft:iron_ingot", "F": "minecraft:furnace", "C": "minecraft:copper_ingot"}, "boiler")
    shaped("expansion_tank", ["ICI", "IGI", "III"], {"I": "minecraft:iron_ingot", "C": "minecraft:copper_ingot", "G": "minecraft:glass"}, "expansion_tank")
    shaped("radiator", ["PIP", "III", "III"], {"P": "%s:pipe" % MOD, "I": "minecraft:iron_ingot"}, "radiator")
    shaped("thermostat", ["GR", "IC"], {"G": "minecraft:glass", "R": "minecraft:redstone", "I": "minecraft:iron_ingot", "C": "minecraft:copper_ingot"}, "thermostat")

    write(os.path.join(DATA, "recipes", "pipe_sleeve.json"), {
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": [ingredient("%s:pipe" % MOD), ingredient("minecraft:iron_nugget")],
        "result": {"item": "%s:pipe_sleeve" % MOD, "count": 1},
    })


def loot_tables():
    for name in ("boiler", "expansion_tank", "radiator", "thermostat"):
        write(os.path.join(DATA, "loot_tables", "blocks", name + ".json"), {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, name)}],
                "conditions": [{"condition": "minecraft:survives_explosion"}],
            }],
        })


def tags():
    blocks = ["%s:%s" % (MOD, name) for name in ("boiler", "expansion_tank", "radiator", "thermostat")]

    write(os.path.join(MC_DATA, "tags", "blocks", "mineable", "pickaxe.json"), {"replace": False, "values": blocks})
    write(os.path.join(MC_DATA, "tags", "blocks", "needs_stone_tool.json"), {"replace": False, "values": blocks[:3]})


def radiation():
    for name, value in (("radiator", 12000.0), ("boiler", 4000.0)):
        write(os.path.join(DATA, "environment", "block_radiation", name + ".json"), {"block": "%s:%s" % (MOD, name), "max_radiation": value})


def main():
    boiler(False)
    boiler(True)

    for level in range(5):
        tank(level)

    radiator(False)
    radiator(True)
    thermostat()
    blockstates()
    item_models()
    lang()
    recipes()
    loot_tables()
    tags()
    radiation()


main()
