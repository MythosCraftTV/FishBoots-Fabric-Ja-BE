from PIL import Image

COLORS = {
    "o": (28, 52, 82, 255),
    "b": (70, 130, 180, 255),
    "s": (176, 200, 220, 255),
    "w": (232, 244, 252, 255),
    "f": (120, 210, 235, 230),
    ".": (0, 0, 0, 0),
}

ICON = [
    "................",
    "................",
    "..oooo....oooo..",
    "..owso....oswo..",
    "..obbo....obbo..",
    "f.osso....osso.f",
    "ffobbo....obboff",
    "fffsso....ossfff",
    ".ffbbo....obbff.",
    "..ossoo..oosso..",
    ".obbbbo..obbbbo.",
    "obsssso..osssbo.",
    "oooooo....oooooo",
    "................",
    "................",
    "................",
]

SIDES = [
    ["f...", "ff..", "fffb", "ffbs", "bsbs", "oooo"],
    ["bwwb", "bssb", "bbbb", "bssb", "sbbs", "oooo"],
    ["...f", "..ff", "bfff", "sbff", "sbsb", "oooo"],
    ["bbbb", "bssb", "bbbb", "bssb", "bbbb", "oooo"],
]


def paint(image, rows, left, top):
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            image.putpixel((left + x, top + y), COLORS[key])


icon = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
paint(icon, ICON, 0, 0)

armor = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
for index, rows in enumerate(SIDES):
    paint(armor, rows, index * 4, 26)
paint(armor, ["oooo", "obbo", "obbo", "oooo"], 8, 16)

import os

targets = {
    "java-resourcepack/assets/flyingfishboots/textures/item/flying_fish_boots.png": icon,
    "bedrock-resourcepack/textures/items/flying_fish_boots.png": icon,
    "java-resourcepack/assets/flyingfishboots/textures/entity/equipment/humanoid/flying_fish.png": armor,
    "bedrock-resourcepack/textures/models/armor/flying_fish.png": armor,
    "java-resourcepack/pack.png": icon,
    "bedrock-resourcepack/pack_icon.png": icon,
}
for path, image in targets.items():
    os.makedirs(os.path.dirname(path), exist_ok=True)
    image.save(path)
