# Homeostatic: Heating

Hydronic central heating addon for the Homeostatic Minecraft mod. Adds a boiler, an expansion tank, pipes, radiators and a thermostat.

## Dependencies

- Minecraft 1.20.1
- Forge 47.4.8 or newer, or Fabric Loader 0.15 or newer with Fabric API
- Homeostatic (optional at load time, required for radiators and boilers to affect body temperature)
- JDK 17 to build
- Python 3 with Pillow to regenerate textures and data files

## Build

```
./gradlew build
```

The jars are written to `Forge/build/libs` and `Fabric/build/libs`.

Textures, models, recipes and language files are generated:

```
python3 tools/gen_textures.py
python3 tools/gen_data.py
```

## Usage

- A boiler burns any furnace fuel. It heats the circuit only while a connected expansion tank contains water and at least one radiator is calling for heat.
- An expansion tank is filled with water buckets or bottles. Water is consumed while the boiler burns.
- A lit radiator and a burning boiler are registered as heat sources through Homeostatic block radiation data.
- Pipes are not blocks. They are placed on the face of an existing block and do not occupy the block they are placed against. Neighbouring pipes, boilers, tanks and radiators connect automatically.
- A pipe sleeve placed inside a wall block lets a pipe pass through the wall.
- Pipes are hidden until a screwdriver is held, then they are drawn as lines. A screwdriver fastens or unfastens a pipe. An unfastened pipe is removed with a pickaxe. The block behind the pipe is not affected.
- A thermostat controls radiators within 8 blocks. It uses its own room temperature estimate, based on the biome, time of day and nearby lit radiators, and sets the share of open radiators in proportion to the missing heat.

## Acknowledgments

Homeostatic by wendall911 (https://github.com/wendall911/Homeostatic).

## License

MIT. See LICENSE.
