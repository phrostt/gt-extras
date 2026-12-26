<div align="center">

# GT Extras

**Mana, Source, Blood and Demonic Will for GregTech CEu Modern, configurable linked Bridge hatches, a Create Rotation Interface and smarter recipe pages.**

Minecraft 1.20.1 · Forge 47+ · GTCEu 7.5.x · version 0.97

</div>

---

## Ids

Everything the mod adds has a `gtceu:` id, like the rest of GregTech: `gtceu:mana_input_hatch_hv`, `gtceu:meteor_platform`, `gtceu:rotation_interface`. The mod itself is still called `gtextras`, and so are its config files, its KubeJS class and its overlay textures.

Up to version 0.86 the ids began with `gtextras:`. **Old worlds are moved over by themselves.** When a world made with an older version loads, every hatch, block and item keeps its place, contents, settings and links under its new id, in the world and in every inventory. Parts of the world nobody visits are moved when they load. The old Hatch Link Tool turns into an iron screwdriver.

* This goes one way. A world opened with 0.87 or newer loses these blocks if it is opened with an older version again, so make a backup first.
* Scripts, quests and datapacks have to use the new ids. Recipes of the mod have new ids as well. The two ingredient types, `forestry_individual` and `bridge_item`, still work under their old names.
* Saved schematics with old hatches in them paste without those hatches.

## What it adds

* **Resource hatches** for Botania mana, Ars Nouveau Source, Blood Magic blood and the five types of Demonic Will, LV to UV, usable as multiblock parts and in KubeJS recipes.
* **FE Dynamo Hatch**, LV to OpV: lets a multiblock make Forge Energy instead of EU, a fixed amount per recipe set in KubeJS, and sends it on by itself.
* **Laser hatches anywhere**: `GTX.laserInput(...)` lets any multiblock, GregTech's own too, take laser target hatches in place of energy hatches.
* **Entangled singularities from machines**: every pair of AE2 Quantum Entangled Singularities a GregTech machine makes gets its own frequency, so it links two quantum rings. Without it they come out as invalid.
* **Bridge hatches**: pairs of linked hatches that send named packets (items, fluids, tags or plain data) between two multiblocks, with a resonance value that can speed up or boost a machine. Bridges are defined in a JSON file, so you can add as many as you like.
* **Linking with a screwdriver**: any GregTech screwdriver links mana and source hatches to pools, spreaders and jars, and bridge hatches to each other, with visual feedback.
* **ME network support** for source (Ars Énergistique) and mana (Applied Botanics), and fluid and item exposure on blood and will hatches.
* **Sterile Cleaning Maintenance Hatch**: an automatic maintenance hatch that gives a multiblock a Sterile Cleanroom, so it can run Sterile Cleanroom recipes without a cleanroom structure.
* **Create Rotation Interface**: one block that is set to Input (consumes rotation) or Output (generates rotation) next to a Create gearbox.
* **Bowls and orbs that stand up**: Occultism's bowls, Powah's Energizing Orb and other blocks that can face six ways stand upright in multiblock previews and when the terminal builds them, and turn upright once a multiblock built by hand forms.
* **Hatches next to the controller**: the terminal gives hatches their places first, as close to the controller as the structure allows, open to the outside and on the front if there is room. Maintenance comes first, then energy, then the rest: one of every kind of bus and hatch you carry, and up to the limit of those that have one, such as energy and parallel hatches. In creative mode one of each comes on its own. A hatch that is needed but not in your inventory leaves its place empty. Works for every multiblock, GregTech's own included, and changes no structures.
* **What is wrong with a structure**: below "Invalid structure" on a controller's screen, every multiblock lists what is missing, what is in the wrong place, which hatches it still needs and where they can go, hatches that are too many and hatches that belong to another multiblock. Equal blocks are counted together, so an empty one shows a list of its parts.
* **Show me where**: the button below that line closes the screen and puts a glowing red block where the first wrong or missing block is. Its outline is visible through walls. A wrong block gets the red one around it. A yellow one marks a good place for a hatch that is still needed. Chat gives the coordinates, and the line above the hotbar says how many are left and what belongs there. Once you fix it, the marker moves on to the nearest remaining one. It goes away when the structure is complete, after 90 seconds, or with the same button. The marker is one of the game's own display entities that only you see. It is never added to the world and can't be picked up or bumped into.
* **Meteor platform**: a fully automatic Blood Magic meteor multiblock. It runs the ritual from an input bus and a Blood Orb, stops the meteor in a tractor beam and takes it apart with mining lasers.
* **Steam multiblocks**: ten machines of bronze and bricks that run the recipes of GregTech's own machines on steam, eight at a time. Three of them have a hydraulic cylinder that moves while they work.
* **Basin generators**: a multiblock that makes power from the difference between a basin of hot blocks and a basin of cold ones. Which blocks, which tiers and how much power is all set in a script.
* **Ore routes**: recipes that take an ore through several machines at once, worked out from the recipes those machines have.
* **Machine effects**: beams, orbs, rings, floating items, flashes and even a rocket that lifts off or plants that grow for any GregTech multiblock, described in a few lines of KubeJS and drawn while the machine works. A button on the controller turns them off.
* **Recipe viewer extras** for EMI and JEI: coil and research badges, a requirement grid for the new resources, an icon row (dimension, research, coil, circuit, voltage) that also frees the circuit's item slot, Blood Magic meteor and ritual tabs.
* **GregTech fluid tooltips in the JEI ingredient list.** Hovering a fluid, gas or plasma in the JEI list (or in any non-GregTech JEI recipe) now shows the GregTech lines: chemical formula, state (liquid, gas, plasma), temperature, cryogenic note, fluid attributes and the ingot conversion when Shift is held.
* **Forestry individual ingredient**: a recipe ingredient (`gtceu:forestry_individual`) that names a Forestry species and life stage, so a recipe can hand out a specific bee (a Pirate drone, a Steadfast princess) that keeps its genome when the recipe is copied, saved or sent to the client.
* **Pipez energy push**: a GregTech energy converter in EU to FE mode whose front touches a Pipez energy (or universal) pipe delivers straight into the pipe network, with no Extract face, upgrade or transfer cap needed on that pipe. It reaches every connected block that accepts Forge Energy, limited only by the converter's own voltage and amps. A pipe face set to Extract is left to Pipez, and an Extract face can still pull from a converter in EU to FE mode.

Every other mod is optional. A feature turns on when the mod it needs is installed.

## Installation

1. Install Minecraft 1.20.1 with Forge 47 or newer and GregTech CEu Modern 7.5.x.
2. Drop the GT Extras jar into `mods/`, along with whichever optional mods you want features for (see below).
3. Start the game once. The configs are written on first launch.

## Requirements

| Feature | Needs |
|---|---|
| Hatches, resources, recipe cards | GregTech CEu Modern 7.5.x |
| Coil, research and circuit icons | EMI, or JEI when EMI is absent |
| Mana hatches | Botania |
| Mana on the ME network | Applied Botanics |
| Source hatches | Ars Nouveau |
| Source on the ME network | Ars Énergistique |
| Blood and Will hatches | Blood Magic |
| Meteor and ritual tabs | Blood Magic, and EMI or JEI |
| Meteor Platform | Blood Magic |
| Rotation parts | Create |
| Recipes that use the resources | KubeJS |
| Forestry individual ingredient | Forestry |

---

## Hatches

All hatches come in **LV to UV** (for example `gtceu:mana_input_hatch_hv`) and work as multiblock parts and in KubeJS recipes. Right click a hatch to open its screen. Hatches only work while they are part of a formed multiblock, and all hatches of one kind in a multiblock share one buffer, as large as the smallest of them.

### Hatch screen

Every hatch opens a screen with the buffer bar and amount, the maximum transfer rate, the passive drain readout and the buttons below.

* **Passive operation** (ON by default). ON means the hatch also pulls and pushes by itself, up to its rate. OFF means it does nothing by itself and only moves what a running or waiting recipe asks for, at its design rate.
* **Passive drain** shows the most EU/t the hatch can draw from the multiblock's energy hatches for that, from `euPerOperation` in the config (0 by default).
* **Empty buffer** voids the buffer after a second click.
* Mana and source hatches show a list of linked targets (up to 10), an x button per target, **In order** and **Round robin** distribution, and **Clear all links**.
* Blood output hatches show a scrolling list to pick the output fluid. Will output hatches show buttons to pick the type.

### Linking with a screwdriver

Mana, source and blood hatches only use targets you link. Nothing nearby is used automatically. Any GregTech screwdriver does it, electric ones too.

| | |
|---|---|
| Select | Right click a hatch. |
| Link | Right click a target within 6 blocks of the hatch: a Mana Pool, Spreader or other mana receiver, an Ars Source Jar, ME Source Jar or other source tile, or a Blood Altar (blood hatches, within 10 blocks). Right click it again to remove the link. |
| Deselect | Sneak right click in the air. |
| Clear all links | The **Clear all links** button on the hatch's screen. |
| Feedback | While you hold the screwdriver, lines are drawn between the selected hatch and its targets. Linked hatches also show orbs while they transfer, unless `transferParticles` is off. |

Sneak right click on an output hatch still changes its output fluid. On a side with a cover the screwdriver opens the cover, as on any machine. Everything else a screwdriver does stays the same while a hatch is selected.

The Wand of the Forest (mana) and the Dominion Wand (source) link hatches the same way. Creative pools and jars count as unlimited sources and sinks.

### FE Dynamo Hatch

A dynamo hatch for multiblocks that make **Forge Energy** instead of EU. One for every tier from LV to OpV (UHV without GregTech's high tiers), each with 1, 4 or 16 amps.

* What it can carry is the voltage of its tier turned into FE, at the `euToFeRatio` of GregTech's own config, times its amps. At the default of 4 FE for 1 EU that is:

| | 1A | 4A | 16A |
|---|---|---|---|
| LV | 128 FE/t | 512 | 2,048 |
| MV | 512 | 2,048 | 8,192 |
| HV | 2,048 | 8,192 | 32,768 |
| EV | 8,192 | 32,768 | 131,072 |
| IV | 32,768 | 131,072 | 524,288 |

  and four times as much for each tier after that.
* Every tick it gives its energy to all blocks next to it that take FE. Pipes and cables of other mods can take energy out of it as well.
* It holds ten seconds of its output. When it is full the machine waits, and goes on where it was once there is room.
* A recipe that makes more than the dynamo carries does not run, and the machine's screen says by how much. Several dynamos on one machine add up. A dynamo belongs to one machine and can't be shared.
* A soft mallet turns it off. Its screen shows what it holds and what it is sending.

The ids are `gtceu:fe_dynamo_hatch_<tier>`, `gtceu:fe_dynamo_hatch_4a_<tier>` and `gtceu:fe_dynamo_hatch_16a_<tier>`. The mod has no recipes for them, those are up to the pack.

### Mana Input / Output Hatch
*Needs Botania.*

| | |
|---|---|
| Input | Pulls from linked Mana Pools and accepts spreader bursts. Also takes mana fluid from adjacent tanks. |
| Output | Pushes into linked pools, sparks and spreaders, or mana fluid into an adjacent tank. |
| Screwdriver | Sneak right click on the output cycles the fluids on the mana list. |
| ME network | Link the hatch to an Applied Botanics Fluix Mana Pool (it is connected to the ME network and works on the network's mana). An output hatch fills the network through it and an input hatch draws from it. Applied Botanics has no mana buses (needs Applied Botanics). |
| Capability | `GTX.MANA` |
| Ability | `GTX.MANA_INPUT`, `GTX.MANA_OUTPUT` |

| Tier | Buffer | Per tick | Per second |
|---|---|---|---|
| LV | 100,000 | 100 | 2,000 |
| MV | 200,000 | 200 | 4,000 |
| HV | 400,000 | 400 | 8,000 |
| EV | 800,000 | 800 | 16,000 |
| IV | 1,600,000 | 1,600 | 32,000 |
| LuV | 3,200,000 | 3,200 | 64,000 |
| ZPM | 6,400,000 | 6,400 | 128,000 |
| UV | 12,800,000 | 12,800 | 256,000 |

### Source Input / Output Hatch
*Needs Ars Nouveau.*

| | |
|---|---|
| Input | Pulls from linked Source Jars, ME Source Jars and other source tiles. Also takes source fluid from adjacent tanks. |
| Output | Pushes into linked source tiles, or source fluid into an adjacent tank. |
| Screwdriver | Sneak right click on the output cycles the fluids on the Source list. |
| ME network | Ars Énergistique source buses can import into and export from the hatch (needs Ars Énergistique). An output hatch fed by a bus pushes what it receives on to its links, so it works as a relay. |
| Capability | `GTX.SOURCE` |
| Ability | `GTX.SOURCE_INPUT`, `GTX.SOURCE_OUTPUT` |

| Tier | Buffer | Per tick | Per second |
|---|---|---|---|
| LV | 10,000 | 40 | 800 |
| MV | 20,000 | 80 | 1,600 |
| HV | 40,000 | 160 | 3,200 |
| EV | 80,000 | 320 | 6,400 |
| IV | 160,000 | 640 | 12,800 |
| LuV | 320,000 | 1,280 | 25,600 |
| ZPM | 640,000 | 2,560 | 51,200 |
| UV | 1,280,000 | 5,120 | 102,400 |

### Blood Input / Output Hatch
*Needs Blood Magic.*

| | |
|---|---|
| Input | Takes the blood fluids on the list from adjacent tanks and from linked Blood Altars, and eats blood items such as condensed blood from adjacent inventories. |
| Output | Pushes the fluid picked on the screen into adjacent tanks and into linked Blood Altars. |
| Linking | Screwdriver: right click the hatch, then a Blood Altar within 10 blocks of it. Up to 10 altars, with In order or Round robin distribution. |
| Pipes and buses | The hatch exposes a fluid handler, so pipes and fluid buses can fill an input hatch and drain an output hatch. Input hatches also accept the listed blood items. An item that does not fit completely is not taken. |
| Screwdriver | Sneak right click on the output cycles the blood fluid. |
| Capability | `GTX.BLOOD` |
| Ability | `GTX.BLOOD_INPUT`, `GTX.BLOOD_OUTPUT` |

| Tier | Buffer | Per tick | Per second |
|---|---|---|---|
| LV | 20,000 | 200 | 4,000 |
| MV | 40,000 | 400 | 8,000 |
| HV | 80,000 | 800 | 16,000 |
| EV | 160,000 | 1,600 | 32,000 |
| IV | 320,000 | 3,200 | 64,000 |
| LuV | 640,000 | 6,400 | 128,000 |
| ZPM | 1,280,000 | 12,800 | 256,000 |
| UV | 2,560,000 | 25,600 | 512,000 |

### Fluid recipes on resource hatches
Mana, Source, Blood and Will hatches also act as fluid tanks for recipes. A recipe fluid input or output that matches a fluid in the hatch's fluid list (see `gtextras-fluids.toml`) is paid from or added to the hatch buffer at the configured ratio, so a multiblock needs no separate fluid hatch for them. For example `.inputFluids('#forge:blood 500')` takes 500 blood from a Blood Input Hatch, and `.inputFluids('#forge:demon 400')` takes 400 raw will from a Will Input Hatch.

### Fluid hatch fallback
Mana, Source, Blood (including the Orb Holder Hatch) and Will input hatches draw from the multiblock's ordinary fluid input hatches when their own buffer cannot cover a recipe. Any fluid on the matching list in `gtextras-fluids.toml` (for example `gtceu:mana_essence` for `GTX.MANA`) is drained from the fluid input hatches at that entry's ratio (1 mB = 1 unit by default). The multiblock still needs the resource hatch itself in its pattern.

The hatch also refills its own buffer: while the controller is not running, each input hatch looks at the recipes the controller last tried and failed, works out the most of its resource any of them needs, and tops its buffer up to that amount from the fluid input hatches. Nothing is drained beyond what a recipe needs, and the amount stays in the hatch buffer. The log line `hatch refill: needed ... drew ...` in `latest.log` shows what a hatch found, which helps when a multiblock still will not start.

### Orb Holder Hatch
`gtceu:orb_holder_hatch_<tier>` (LV to UV, `GTX.ORB_HOLDER`) holds one bound Blood Magic Blood Orb. It fills like a Blood Input Hatch (adjacent tanks, blood items, linked altars) and, while the orb is in the slot, adds that Life Essence to the orb owner's soul network up to the orb's capacity. Rates per tier (LP per tick) are set under `orb` in `gtextras-hatches.toml`. With KubeJS, `StartupEvents.registry('item', e => e.create('my_orb', 'blood_orb').tier(6).capacity(30000000).fillRate(100))` creates a custom Blood Orb the hatch accepts (needs Blood Magic).

### Will Input / Output Hatch
*Needs Blood Magic.* Five separate buffers, one per type: raw, corrosive, destructive, vengeful, steadfast. 1 will is 1 unit.

| | |
|---|---|
| Input | Drains tartaric gems, Demon Will items, demon crystals and the extra gem items from the `willItems` config in adjacent inventories, plus will fluids from adjacent tanks. |
| Output | Pushes will fluid into adjacent tanks, or fills tartaric gems in adjacent inventories. |
| Pipes and buses | An input hatch accepts will fluids and will items. An output hatch exposes the active type as a fluid and its crystals (144 will each) as items. Tartaric gems are not accepted through the item side, since a gem's will cannot be partly taken. |
| Screwdriver | Sneak right click on the output cycles which kind of will it outputs. Next to a tank it pushes the fluid, next to an inventory it fills tartaric gems, and drops will gems worth 144 only when the inventory has no tartaric gem at all. |
| Capabilities | `GTX.WILL_RAW`, `GTX.WILL_CORROSIVE`, `GTX.WILL_DESTRUCTIVE`, `GTX.WILL_VENGEFUL`, `GTX.WILL_STEADFAST` |
| Ability | `GTX.WILL_INPUT`, `GTX.WILL_OUTPUT` |

| Tier | Buffer | Per tick | Per second |
|---|---|---|---|
| LV | 20,000 | 200 | 4,000 |
| MV | 40,000 | 400 | 8,000 |
| HV | 80,000 | 800 | 16,000 |
| EV | 160,000 | 1,600 | 32,000 |
| IV | 320,000 | 3,200 | 64,000 |
| LuV | 640,000 | 6,400 | 128,000 |
| ZPM | 1,280,000 | 12,800 | 256,000 |
| UV | 2,560,000 | 25,600 | 512,000 |

A tartaric gem holds one type. An empty gem takes whichever type fills it first. Converting between types is done in a recipe: take one type in, give another out, and let the energy be the cost.

### Bridge Hatches (Einstein-Rosen Bridge)

A bridge is a named link between two multiblocks. One machine sends packets through an **output** hatch and another receives them in an **input** hatch. Nothing physical travels. A packet is only a kind, a name and an amount, and the recipes on both ends decide what goes in and what comes out. The first bridge, `einstein_rosen`, is built in. More are defined in a JSON file and each gets its own hatches, abilities and link channel.

| | |
|---|---|
| Tiers | LV to UV, chosen per bridge with `tiers`. Input and output |
| Hatches | `gtceu:<bridge>_input_hatch_<tier>` and `gtceu:<bridge>_output_hatch_<tier>`, with `_<n>a` after the tier for rated hatches. The tiers a bridge registers come from its `tiers` setting |
| Linking | Screwdriver: right click the **output** hatch, then right click an **input** hatch of the same bridge. Up to 10 inputs per output, in order or round robin, within the bridge's `range` (24 blocks by default). A link always runs from an output hatch to an input hatch, and a bridge needs one link per direction for a loop. |
| Beams | A line of particles along every link while packets move. The colour comes from the bridge definition: `color` for the forward link and `returnColor` for the return link. The hatch screen has a **Beam colour** button to choose which one an output hatch uses. |
| Buffer | Input hatches store received packets until a recipe uses them (10,000,000 per packet name). Output hatches hold packets produced by a recipe until they have been sent. |
| Screen | Shows the stored packets, the links (output hatches), the resonance bar (input hatches) and an **Empty buffer** button that asks for a second click. |

**Packets.** A packet is written as one string: `'<bridge> <kind> <name> [amount]'`. The amount can be left out and then counts as 1.

| Kind | Example | Meaning |
|---|---|---|
| `item` | `'einstein_rosen item minecraft:cobblestone 64'` | A count of one item id |
| `fluid` | `'einstein_rosen fluid minecraft:water 1000'` | An amount of one fluid id |
| `tag` | `'einstein_rosen tag forge:ingots/iron 8'` | As an **input**, accepts any `item` packet whose item is in the tag |
| `data` | `'einstein_rosen data mass 640'` | A named number with no item behind it |

Packets match on kind and name, so a recipe asking for `item minecraft:cobblestone` takes exactly that. A recipe can only take a packet that really arrived.

**Resonance.** `data resonance` is special. An input hatch holds it as a level with a capacity of `resonanceCap` times the hatch tier (LV 1x up to UV 8x), and it drains at `resonanceDecayPerSecond`. Nothing consumes it automatically. A machine opts in by adding a modifier to its recipe modifiers, which read the highest resonance level among its input hatches:

| Modifier | Effect |
|---|---|
| `GTX.bridgeYield('einstein_rosen', 'resonance', 0.5)` | Multiplies the recipe's outputs by up to 1.5 at a full resonance bar, scaling linearly. Packets are whole numbers, so the leftover part of the bonus is applied by chance and the average output is exact |
| `GTX.bridgeSpeed('einstein_rosen', 'resonance', 0.5)` | Shortens the recipe duration by up to 50% at a full resonance bar |

Both leave a recipe unchanged at zero resonance. Any other `data` name can be used the same way.

**Defining bridges.** Bridges are read at startup from `kubejs/config/gtextras_bridges.json`, or from `config/gtextras-bridges.json` if the first file is missing. A default file with `einstein_rosen` is written on first start. A restart is needed after changing it.

```json
{
  "einstein_rosen": {
    "displayName": "Einstein-Rosen Bridge",
    "color": "000000",
    "returnColor": "FFFFFF",
    "resonanceCap": 10000,
    "resonanceDecayPerSecond": 1,
    "range": 24,
    "tiers": ["uv"],
    "hatchItem": "#gtceu:circuits/uxv",
    "energy": { "enabled": false }
  },
  "wireless_energy": {
    "displayName": "Wireless Energy",
    "color": "FFC94A",
    "returnColor": "3A2A08",
    "range": 64,
    "tiers": ["uv"],
    "hatchItem": "#gtceu:circuits/opv",
    "energy": {
      "enabled": true,
      "range": 64,
      "lossPercent": 0,
      "maxAmperage": 0,
      "bufferTicks": 20,
      "bufferSize": 0,
      "allowTierMismatch": false,
      "amperages": [1, 2, 4, 8, 16]
    }
  }
}
```

| Field | Default | Meaning |
|---|---|---|
| `displayName` | the id, prettified | Name shown on the hatches |
| `color` | `6FD3FF` | Beam colour of the forward link (hex RGB) |
| `returnColor` | same as `color` | Beam colour of the return link |
| `resonanceCap` | 1000 | Resonance capacity of an LV input hatch |
| `resonanceDecayPerSecond` | 5 | Resonance lost per second |
| `tiers` | all of LV to UV when the field is missing, `["uv"]` in the generated default file | List of hatch tiers to register, for example `["mv", "hv"]`. Valid names are lv, mv, hv, ev, iv, luv, zpm, uv. An empty or missing list registers every tier |
| `hatchItem` | `minecraft:ender_eye` | Item placed above the hull in the crafting recipe of every hatch of this bridge. An item id (`minecraft:ender_eye`, or a custom one from KubeJS) or an item tag written with a leading `#` (`#gtceu:circuits/uxv`), in which case any item in the tag works in the recipe. Something that is not an item or tag logs a warning and falls back to the Eye of Ender. It is a direct field of the bridge, next to `range` |
| `range` | 24 | Link range in blocks for packets |
| `energy.enabled` | true (the built-in `einstein_rosen` sets false) | Turns wireless energy transfer on or off for this bridge. When off, hatches carry packets only |
| `energy.range` | 64 | Link range in blocks for energy (4 chunks). The screwdriver allows the larger of `range` and `energy.range` |
| `energy.lossPercent` | 0 | Percentage of energy lost in transit, 0 to 99 |
| `energy.maxAmperage` | 0 | Amps one hatch can take in or push out per tick. 0 means no cap |
| `energy.bufferTicks` | 20 | Ticks of throughput the hatch can store. Buffer size is hatch voltage times amps times this value, using 1,024 amps when `maxAmperage` is 0 |
| `energy.bufferSize` | 0 | Exact buffer size of an energy hatch in EU. 0 means automatic from `bufferTicks`. When the buffer is full the hatch accepts no more energy |
| `energy.allowTierMismatch` | false | Energy only flows between hatches of the same tier unless this is true. Packets are not affected |
| `energy.amperages` | none | Hatch ratings to register: any of 1, 2, 4, 8, 16. Each tier then gets `<bridge>_<input\|output>_hatch_<tier>_<n>a` hatches in place of the plain ones. A higher rating is crafted from two hatches of half the rating plus the `hatchItem` |

**Energy.** The built-in `wireless_energy` bridge (Wireless Energy hatches, amber) is for power, and `einstein_rosen` has energy turned off. Any bridge can carry energy by setting `energy.enabled` to true. On a bridge with energy enabled, every hatch also carries energy. An output hatch accepts EU from cables or machines next to it at its tier voltage and sends it along its links to input hatches of the same bridge, up to `energy.range` blocks away. An input hatch pushes the energy it receives into any adjacent cable or machine at its tier voltage. No recipe is needed, the hatches work on their own, placed anywhere. Both ends must be in loaded chunks. Energy shares the output hatch's links with packets. The hatch screen shows the energy buffer. Energy only flows between hatches of the same tier unless `energy.allowTierMismatch` is set, so a UV output hatch cannot feed an LV input hatch. When a hatch's buffer is full it accepts no more energy. Hatches can carry a rating of 1, 2, 4, 8 or 16 amps through `energy.amperages`. A multiblock energy hatch only accepts energy through its front face, so a bridge input hatch has to touch that face, or touch a cable that leads to it.

The full reference for bridges, with worked examples and troubleshooting, is in [docs/BRIDGES.md](docs/BRIDGES.md).


A new bridge needs its hatch models and textures in a resource pack or the pack's `kubejs/assets/gtceu` folder: `models/block/machine/<bridge>_<input|output>_hatch_<tier>.json`, `blockstates/<same>.json`, `models/item/<same>.json`, `models/block/machine/part/<bridge>_<input|output>_hatch.json` and the two overlay textures it names. Copy the `einstein_rosen` files and rename them. In each copied crafting recipe, set the `X` ingredient to `{"type": "gtceu:bridge_item", "bridge": "<bridge>"}` so it takes the bridge's `hatchItem`. The overlay colour is part of the texture, so recolour the PNGs to match the bridge. Beams use the `color` setting.

### Sterile Cleaning Maintenance Hatch

| | |
|---|---|
| Id | `gtceu:sterile_cleaning_maintenance_hatch` (UV tier) |
| Ability | Maintenance. It maintains the multiblock automatically, like GregTech's Cleaning Maintenance Hatch. |
| Cleanroom | Gives the multiblock a Sterile Cleanroom. Because a sterile room is also a clean room, plain Cleanroom recipes run too. |
| Note | GregTech only ships the plain Cleaning Maintenance Hatch. It needs no cleanroom structure around the machine. |
| Recipe | 2 Sterilizing Filter Casings, 4 UV circuits, 2 UV Electric Pumps and a Cleaning Maintenance Hatch (`CSC` / `PHP` / `CSC`: four circuits, two casings, two pumps). |

### Meteor Platform
*Needs Blood Magic.*

`gtceu:meteor_platform` is a complete multiblock: a round pad, 15 blocks across, on four legs that stand over Blood Magic's Mark of the Falling Tower ritual. A catalyst in the input bus is all it takes. The platform pays the LP, calls the meteor, stops it above the pad and sends every block to the output buses.

Build the ritual first, then the platform around it. All 108 ritual stones and the master ritual stone are part of the structure, which is 17 by 17 and 9 high. The recipe viewer shows the whole layout. Hatches and buses replace Clean Stainless Steel Casings; the legs are the easy place to reach them. The platform needs exactly one maintenance hatch, one ULV input bus and one Orb Holder Hatch, one or two energy hatches (HV or better) and one to ten output buses of any tier. The terminal places all of them. Pipes and cables can run through every gap.

| Made in an assembler at HV | Inputs |
|---|---|
| 2 Tractor Beam Casings | Stainless steel frame, HV field generator, 2 HV circuits, 6 umbral steel plates (steel if the pack has no umbral steel), 2 demonic slates, 4,000 mB of a `forge:blood` fluid |
| 2 Mining Beam Emitters | Stainless steel frame, 2 HV emitters, 2 HV circuits, 2 ruby lenses, 4 stainless steel plates, 288 mB soldering alloy |
| Meteor Platform | HV machine hull, 2 HV sensors, 2 Tractor Beam Casings, 4 Mining Beam Emitters, 4 demonic slates, 16,000 mB of a `forge:blood` fluid |

The recipe ids are `gtceu:assembler/tractor_beam_casing`, `gtceu:assembler/mining_beam_emitter` and `gtceu:assembler/meteor_platform`, so a pack can remove them and add its own.

| Part | Use |
|---|---|
| Tractor Beam Casing (`gtceu:tractor_beam_casing`) | Marks the middle of the pad. The meteor is held over it. |
| Mining Beam Emitter (`gtceu:mining_beam_emitter`) | Each one burns its own block: the nearest one in the lowest layer. The platform has 16. |
| Orb Holder Hatch | Holds the bound Blood Orb whose owner pays for the meteors. |
| ULV input bus, energy hatches, output buses | Catalysts in, EU in, drops out. A ULV output bus has a single slot, so use a bigger one. |

| | |
|---|---|
| Calling a meteor | Any item with a `bloodmagic:meteor` recipe works, including ones added with KubeJS or a datapack. One is used per meteor, together with the recipe's LP and the ritual's activation cost (250,000 LP) from the orb owner's soul network: a 4,000,000 LP meteor costs 4,250,000. Nobody has to activate the ritual and no activation crystal is needed. |
| Before it calls | The pad has to be clear, the sky above it open, the LP available and the energy hatch charged enough for the stop. Until then nothing is used and the screen says what is missing. |
| Stopping | The meteor is slowed over about 3 seconds and formed whole with 5 empty blocks between it and the pad. It does not explode. It has to fit under the build limit. |
| Harvesting | Layer by layer from below. Drops are what a netherite pickaxe would give. Only blocks the meteor placed are taken. |
| Other meteors | One called by a normal ritual is caught too. If the pad is busy it is stored, and forms once the pad is clear. Breaking the controller drops the catalysts of stored meteors. |
| Tier | HV or better. |
| Speed | Set by the energy tier: every beam needs 4 s for a block at HV, 3 s at EV, 2 s at IV, 1.5 s at LuV, 1 s at ZPM, 0.75 s at UV and 0.5 s at UHV and above. With 16 beams that is 16 blocks per interval. `meteorBeamTicks` in `gtextras-hatches.toml` sets the ticks for each tier. |
| Power | One recipe's worth of EU/t at the hatch's tier while harvesting, one and a half times that while stopping a meteor. A single hatch fed one amp is enough. Nothing while idle. |
| Shield | While it has power and is switched on, no explosion can break the structure. |
| Power loss | While harvesting, it pauses and continues later. While stopping a meteor, the meteor falls and explodes as normal, and the shield is down. |
| Full output | Harvesting pauses until there is room. Nothing is voided. |
| Restarts | A falling meteor, a stop, a harvest and stored meteors all carry on after a restart. |

A pack that wants another shape can still register its own multiblock with `com.gtextras.gt.meteor.MeteorPlatformMachine` as the machine class.

### Rotation Interface
*Needs Create.*

One block that connects a GregTech multiblock to a Create kinetic network. Each interface is fixed to one type, set from its screen: **Output** (generates rotation, the default) or **Input** (consumes rotation). An Output never loads or accepts rotation, and an Input never generates it. A multiblock that both needs and makes rotation uses one of each.

| | |
|---|---|
| Block | `gtceu:rotation_interface` (recipe: Create gearbox plus HV machine casing, shapeless) |
| Pattern | `Predicates.blocks('gtceu:rotation_interface')` and `Predicates.blocks('create:gearbox', 'create:vertical_gearbox')` |
| Breaking | Wrench or pickaxe. It drops itself. |
| Setting the type | Right click the interface (not with a Create wrench) to open its screen, then press the type button. |
| Orientation | The interface has a shaft on all six faces, so it does not matter which way it faces. It connects to any Create shaft or gearbox side that touches it. A Create gearbox has shafts on its four sides but not on the two faces along its own axis, so the interface must touch one of those four sides (or a vertical gearbox's sides). |

**Screen.** The type, the status, the controller machine, the recipe progress and EU/t, the target or required RPM, the network speed, the su provided or consumed, and the network stress with an OVERSTRESSED warning. When a recipe is paused it also shows the reason in short text.

| Recipe has | Interface does |
|---|---|
| `GTX.minRpm(n)` | Input only: loads the Create network with a stress that grows with the recipe EU/t. The recipe runs only while the network spins at n RPM or more, and pauses below that. |
| `GTX.damageItem(item, n)` | Works on any GT machine or multiblock: the recipe needs that item (or `#tag`) with at least n durability left in an input slot, and takes n durability from it as soon as the recipe starts. After that the item can be taken out and the recipe keeps running. A broken item is removed. Pair it with `.notConsumable(item)` so JEI shows the tool, and with `GTX.damageItemLabel(item)` to put the item name on its own row under the condition text. |
| `GTX.outputRpm(n)` | Output only: drives the network at n RPM (maximum 256), with a stress capacity that grows with the recipe EU/t. |
| the other kind of recipe | The interface stays idle. |
| Network already driven | If the network is already spinning from another source when a generating recipe starts, the Output does not start and the screen shows Blocked. Create destroys a generator whose rotation conflicts with the network. |

A wrong type for a recipe gives a short, clear message in the controller's status panel instead of silently doing nothing.

Recipe pages (EMI and JEI) show "Consumes rotation: needs N+ RPM, needs an INPUT Rotation Interface" or "Generates rotation: N RPM, needs an OUTPUT Rotation Interface", with the su involved and a speedometer badge. A recipe with no item or fluid output still explains itself.

---

## KubeJS

```js
const GTX = Java.loadClass('com.gtextras.api.GTX')
```

### Recipe methods

| Method | Meaning |
|---|---|
| `.input(GTX.MANA, n)` | Takes `n` at the start of the recipe |
| `.output(GTX.MANA, n)` | Gives `n` at the end of the recipe |
| `.input(GTX.MANA, n).perTick(true)` | Draws `n` every tick while running |
| `.output(GTX.MANA, n).perTick(true)` | Produces `n` every tick while running |
| `.input(GTX.BRIDGE, '<bridge> <kind> <name> [amount]')` | Takes a packet from the machine's bridge input hatches |
| `.output(GTX.BRIDGE, '<bridge> <kind> <name> [amount]')` | Sends a packet through the machine's bridge output hatches |
| `.addCondition(GTX.minRpm(n))` | Consumes rotation: needs an **Input** Rotation Interface in the multiblock and a network spinning at `n` RPM or more; the recipe pauses below that |
| `.addCondition(GTX.damageItem('modid:tool', 1))` | Uses 1 durability of the item (or `'#modid:tag'`) from any input slot as soon as the recipe starts, after which the item can be removed; the recipe will not start without a usable one. Add `.notConsumable('modid:tool')` too so the item shows in JEI and is not consumed, and `.addCondition(GTX.damageItemLabel('modid:tool'))` to show its name on a second row |
| `.addCondition(GTX.outputRpm(n))` | Generates rotation: needs an **Output** Rotation Interface, which drives the network at `n` RPM (maximum 256) with stress from the recipe's real EU/t |

`perTick(true)` applies to the input or output written just before it. Capabilities: `GTX.MANA`, `GTX.SOURCE`, `GTX.BLOOD`, `GTX.WILL_RAW`, `GTX.WILL_CORROSIVE`, `GTX.WILL_DESTRUCTIVE`, `GTX.WILL_VENGEFUL`, `GTX.WILL_STEADFAST`.

Parallel hatches work: the draw scales with the parallel count, and the count is limited by what the input hatches hold and the free space in the output hatches. Overclocking changes EU and duration only, so upfront amounts stay the same and per tick amounts are drawn for a shorter time.

```js
event.recipes.gtceu.my_machine('example')
    .itemInputs('minecraft:iron_ingot')
    .input(GTX.MANA, 50).perTick(true)
    .input(GTX.WILL_RAW, 144)
    .output(GTX.WILL_CORROSIVE, 144)
    .addCondition(GTX.minRpm(64))
    .duration(100)
    .EUt(GTValues.VA[GTValues.LV])
```

### Forge Energy from recipes

| Method | Does |
|---|---|
| `.outputFE(amount)` | Makes this much FE **every tick** while the recipe runs |
| `.outputTotalFE(amount)` | Makes this much FE once, when the recipe finishes |

```js
allthemods.recipes.gtceu.my_generator('kubejs:lava_to_fe')
    .inputFluids('minecraft:lava 1000')
    .duration(200)
    .outputFE(128)
```

`EUt` is not needed. The recipe viewer shows the FE and, on the line below, the lowest dynamo of each size that carries it, such as HV 1A / MV 4A / LV 16A. In a startup script the machine takes the hatch with `Predicates.abilities(GTX.FE_OUTPUT)`:

```js
const GTX = Java.loadClass('com.gtextras.api.GTX')
// ...
.where('C', Predicates.blocks('gtceu:solid_machine_casing')
    .or(Predicates.abilities(GTX.FE_OUTPUT).setMinGlobalLimited(1).setMaxGlobalLimited(2)))
```

`GTX.maxFE(tier)` is what a 1A dynamo of that tier carries, for example `GTX.maxFE(GTValues.HV)`. With a parallel hatch, parallels stop at what the dynamos carry together.

### Laser hatches for any multiblock

`GTX.laserInput(...)` lets multiblocks take laser target hatches wherever they take energy hatches. It works on scripted multiblocks and on GregTech's own, so nothing in a pattern has to change. One laser hatch is enough, even when a structure asks for two energy hatches. Use it in a startup script:

```js
GTX.laserInput('star_forge', 'gtceu:mega_blast_furnace')
```

### Ore routes

`GTX.oreRoutes(recipeType)` gives a machine recipes that take an ore through several other machines at once. They are worked out from the recipes those machines really have, each time recipes load and after scripts have changed them. New ores, removed recipes and other byproducts need no work.

```js
GTX.oreRoutes('ore_processing_plant')
    .route(1, 'macerator', 'ore_washer', 'thermal_centrifuge', 'macerator')
    .route(2, 'macerator', 'chemical_bath', 'thermal_centrifuge', 'macerator')
    .route(3, 'macerator', 'ore_washer', 'sifter')
    .duration(6)
    .EUt(GTValues.V[GTValues.ZPM])
```

The number is the programmed circuit that picks the route. Each recipe takes one ore, so parallels work from the first ore on. Fluids and byproducts of every step are added up, and chances stay what they are. If a machine has several recipes for the same thing it takes the one that gives the most, and of those the one that runs on water. Ores that give the same share one recipe, whatever stone they are in, without the dust of that stone. An ore that can't go through every machine of a route has no recipe for it. The recipe type needs room for two item inputs, one fluid and about twelve outputs.

### Staged recipes

`.stage(chance, successItem, repeat, failItem)` turns any GregTech recipe into a recipe that runs in stages. Call it once per stage, in order.

| Argument | Meaning |
|---|---|
| `chance` | Percent chance 0 to 100 that the stage succeeds. 100 is guaranteed. |
| `successItem` | A string, `null`, or a list of strings (`['2x a:b', 'minecraft:water 500']`) paid out together on success, then the next stage starts. `null` for nothing. Item: `'2x gtceu:lead_plate'`, or `'gtceu:lead_plate'` for 1. Fluid: `'minecraft:water 1000'` (the amount after the id is required and marks it as a fluid). |
| `repeat` | true: a failure gives nothing and the stage repeats. false: a failure ends the recipe. |
| `failItem` | Same forms as `successItem`. Paid out when the stage fails and `repeat` is false. `null` for nothing. |

Duration and EUt are the cost of every attempt. Inputs are taken when the recipe starts. All parallel copies share one roll per stage and the payout is multiplied by the parallels. The stage is saved with the machine, shown as `Stage 2/5` on its progress line, and listed under the recipe in JEI: the chance of each stage, whether a failure retries or ends the recipe, and what each stage gives on success or failure. On recipes that also need a coil, the temperature line comes after the last stage. The card shows the time of one try (`Each try`), the average time and number of tries of the whole recipe (`Full time`), and the average total EU. A `~` marks an average. They follow the voltage you pick on the card. Stage items are the only outputs and show as chanced outputs with their cumulative chance.

### Steam multiblocks

Built of bronze and bricks, they run on steam and use the recipe types of ordinary machines as they are, so new recipes work without any change.

| Machine | Id | Recipes | Needs Create |
|---|---|---|---|
| Large Bronze Blender | `gtceu:large_bronze_blender` | Mixer | no |
| Large Bronze Hydraulic Press | `gtceu:large_bronze_hydraulic_press` | Compressor | no |
| Large Bronze Stamp Mill | `gtceu:large_bronze_stamp_mill` | Forge hammer | yes |
| Large Bronze Crucible | `gtceu:large_bronze_crucible` | Alloy smelter | yes |
| Large Bronze Separator | `gtceu:large_bronze_separator` | Centrifuge | yes |
| Large Bronze Sluice | `gtceu:large_bronze_sluice` | Ore washer | yes |
| Large Bronze Alembic | `gtceu:large_bronze_alembic` | Extractor | yes |
| Large Bronze Drawing Bench | `gtceu:large_bronze_drawing_bench` | Wiremill | yes |
| Large Bronze Rolling Mill | `gtceu:large_bronze_rolling_mill` | Bender | yes |
| Large Bronze Turning Mill | `gtceu:large_bronze_turning_mill` | Lathe | yes |

* They take every recipe up to LV (32 EU/t), up to eight at once, and give all of its outputs.
* Each recipe runs 1.5 times as fast as in an LV machine. `steamMultiSpeed` in `config/gtextras.json` changes that.
* They use at most 64 mB of steam a tick, as much as GregTech's Steam Grinder.
* They need a steam input hatch and steam buses. The Blender, Separator and Alembic also take fluid hatches.
* **The Sluice washes with the water in its own basin.** Fill the basin with water blocks once. It never runs out, and the machine takes no fluid hatch.
* The pot of the Crucible is filled with lava blocks. They are part of the structure and are not used up.
* Eight of them are built with blocks of Create and are only there when Create is installed. Copper shingles count in every colour they turn, waxed or not, and so does a worn anvil.
* The Hydraulic Press, Stamp Mill and Rolling Mill have a piston that moves while they work. The Stamp Mill strikes a real anvil, with its sound.
* The **Hydraulic Casing** (`gtceu:hydraulic_casing`) is the block their cylinders are made of. Ones in a row join into one long cylinder, standing or lying.
* The mod has no crafting recipes for the machines or the casing. Add them in a script.
* Machines placed under their first names, such as `gtceu:steam_presser` or `gtceu:bronze_blender`, turn into the new ones as the world loads. They have to be built again, because their shapes changed.

### Basin generators

A generator with a hot basin and a cold basin. The blocks in them are never used up. The machine looks at them once a second, so they can be swapped while it stays built.

```js
const GTX = Java.loadClass('com.gtextras.api.GTX')

const basins = GTX.basins('geothermal_generator')
    .doubleEvery(100)
    .lining(GTValues.LV, 'gtceu:steel_basin_lining')
    .lining(GTValues.MV, 'gtceu:aluminium_basin_lining')
    .hot(GTValues.LV, 500, 'minecraft:lava', 'minecraft:magma_block')
    .hot(GTValues.MV, 650, 'botania:blaze_block')
    .cold(GTValues.LV, 0, 'minecraft:water')
    .cold(GTValues.MV, -50, 'minecraft:ice')

GTCEuStartupEvents.registry('gtceu:machine', event => {
    GTX.basinGenerator(event.create('geothermal_generator', 'multiblock'), basins)
        .rotationState(RotationState.NON_Y_AXIS)
        .recipeType('geothermal_generator')
        // .appearanceBlock, .pattern and the model as for any multiblock
})
```

| | |
|---|---|
| `GTX.basins(name)` | Starts a setup. The name is the one of the machine and of its recipe type, which needs four item inputs. |
| `.hot(tier, degrees, ...blocks)`, `.cold(...)` | Blocks for one side. Liquids count when they are source blocks. |
| `.lining(tier, block)` | The block that has to lie under a basin to hold sources up to that tier. |
| `.doubleEvery(degrees)` | How many degrees between hot and cold double the power. No difference makes 1 EU/t, 500 degrees at the default of 100 make 32. |
| `basins.hotBlock()`, `coldBlock()`, `liningBlock()` | Pattern blocks. The lining goes straight under each hot and cold block. |

How it works:

* The degrees of a side are the average of all its blocks. Power is 2 to the power of (hot - cold) / `doubleEvery`.
* No block may be more than one tier away from any block on the other side, and none may be of a higher tier than the weakest lining under its basin. Otherwise the machine stops.
* The energy hatch caps the output, and what it can't carry is lost. The machine takes EU output hatches or FE dynamos.
* The screen names both sources, what they make, and what is wrong: a basin that isn't full, a block that doesn't belong, a lining that is too weak, two sides too far apart, or a hatch that is too small.
* The recipe viewer shows every pair that works, made from the setup.

### Machine effects

Beams, lightning, spirals, magic circles, sparks, floating items and more for any GregTech multiblock, drawn while it works. The multiblock itself stays a normal KubeJS or addon machine. Effects are listed in a **startup** script with `MachineEffects`:

```js
const fx = MachineEffects.create('gtceu:empowerer', 6, 1, 12)
fx.beam(3, 3.6, 2, 6, 4.4, 6, 0xFF2A2A).highlight('restonia')
fx.ring(6, 3, 6, 1.1, 0xFFD98A).tilt(18)
fx.item(6, 3, 6, 0.9)
fx.flash(6, 3, 6, 1.6, 0xFFD98A)
```

**Positions** are those of the machine's own pattern, all counted from 0: the character in the string, the string in the `aisle(...)` call, and the number of the aisle. The three numbers of `create` say where the controller is. A whole number is the middle of a block, so the block's edges are at half a block to each side. Effects follow the machine when it is turned or flipped. This is for patterns made with `FactoryBlockPattern.start()` without other directions, and without repeating aisles.

| Method | Draws |
|---|---|
| `beam(x1, y1, z1, x2, y2, z2, color)` | A beam with bright pulses running from the first point to the second |
| `orb(x, y, z, radius, color)` | A glowing ball |
| `ring(x, y, z, radius, color)` | A turning ring |
| `item(x, y, z, size)` | The first item output of the running recipe, floating and turning, growing with the progress |
| `flash(x, y, z, radius, color)` | A burst when a recipe finishes, at most once a second |
| `helix(x1, y1, z1, x2, y2, z2, radius, color)` | Strands that wind around the line between two points. With `.taper` it becomes a funnel, with `.rungs` a DNA ladder. |
| `hoops(x1, y1, z1, x2, y2, z2, radius, color)` | Rings that travel from the first point to the second |
| `arc(x1, y1, z1, x2, y2, z2, color)` | Lightning between two points |
| `motes(x, y, z, radius, color)` | Sparks that circle a point, each on its own path |
| `rise(x, y, z, radius, height, color)` | Sparks that drift up inside a round column. A negative height makes them fall. |
| `sigil(x, y, z, radius, color)` | A turning magic circle with a star in it |
| `runes(x, y, z, radius, 'text', color)` | Letters standing in a turning circle. `.width` is their height in blocks, 0.5 by default. |
| `cube(x, y, z, size, color)` | The edges of a tumbling cube |
| `gem(x, y, z, size, color)` | A cut crystal that floats and turns |
| `ripple(x, y, z, radius, color)` | Rings that spread outwards over and over |
| `rays(x, y, z, radius, color)` | Spikes of light around a point |
| `sweep(x1, y1, z1, x2, y2, z2, dx, dy, dz, color)` | A bar of light between two points that sweeps back and forth by `dx, dy, dz` blocks |

These three are made for box-shaped machines. The position is the middle of the box, except for `frame`, where `y` is its lowest point. A box one tenth of a block bigger than the machine sits right on its faces.

| Method | Draws |
|---|---|
| `frame(x, y, z, wide, deep, height, color)` | A square frame around the machine that slides up and down over `height` blocks |
| `zaps(x, y, z, wide, height, deep, color)` | Lightning that jumps off the faces of the box and strikes back into it |
| `trace(x, y, z, wide, height, deep, color)` | Lights that run along the edges of the box. With one side 0 they run around the outline of that flat shape instead: `.count(1).stretch(7)` is a single beam that keeps circling. |

And one for launch pads:

| Method | Draws |
|---|---|
| `rocket(x, y, z, radius, tall, band)` | A solid 3D rocket standing on the point given. It takes off when a recipe starts, is away while the recipe runs, and lands as it ends. `radius` is that of its body, its fins and boosters reach about 1.9 times as far. `band` is the colour of its stripes and fins. |

```js
fx.rocket(3, 0.5, 4, 1.2, 17.5, 0xAAB1BD)
    .sound('ad_astra:rocket_launch', 'ad_astra:rocket')
    .look('ship_mk1', 0xAAB1BD, 0xFFA030, false)
    .look('ship_mk3', 0x58C070, 0x28C060, true)
```

Taking off takes 13 seconds and landing 9. In a recipe shorter than that the rocket finishes its trip before it leaves again. It needs a clear shaft up to the sky to look right, but it never touches blocks. It stays parked after a trip until you leave the area.

Steam, for chimneys and cooling towers:

| Method | Draws |
|---|---|
| `steam(x, y, z, radius, speed)` | Steam that drifts up out of a round opening. It is made of the game's own smoke, follows the Particles video setting, and lasts a few seconds after the machine stops. `.count(n)` is how many puffs a second, 12 by default. |

And two for things that grow:

| Method | Draws |
|---|---|
| `plant(x, y, z, height, color)` | A small plant standing on the point given that grows with the recipe and is picked when it finishes. It is whatever the recipe grows: crops go through their own growth stages, saplings become little trees with their own log and leaves, flowers and the like grow from small to full size, and a recipe without a plant in it grows a fern. `height` is how tall it gets in blocks, `color` that of the seeds that fly off when it is picked. |
| `vine(x1, y1, z1, x2, y2, z2, radius, 'mod:block')` | Vines made of small copies of a block, such as leaves, that climb around the line between the two points while the machine works |

```js
fx.plant(3, 1.5, 4, 1.6, 0x9CFF6A).to(0xFFE88A)
fx.vine(6, 1.5, 6, 6, 3.4, 6, 0.6, 'minecraft:flowering_azalea_leaves').count(2)
```

Plants of one machine each start a little later and grow to a slightly different size. In a recipe shorter than five seconds they keep growing at their own pace instead of flickering. They are only drawn: nothing is placed in the world, so leave the space where they grow empty.

Things that belong to the machine's own blocks. They look for those blocks in the finished structure, so no positions are needed:

| Method | Draws |
|---|---|
| `coils()` | Heat, sparks and small arcs that come off the machine's coils, coloured by how hot the coils in it get |
| `blocks('casing_name', color)` | Light over every block with this name. `.towards(x, y, z)` makes it run that way, `.from(x, y, z)` makes it start at a block and follow those that touch, `.mode('flow')` spreads the two colours over the whole machine. |

Light and energy:

| Method | Draws |
|---|---|
| `pulse(color, x1, y1, z1, x2, y2, z2, ...)` | Pulses that run along a line through any number of points |
| `tunnel(radius, color, x1, y1, z1, x2, y2, z2, ...)` | A tube of rings and strands along such a line |
| `collide(x, y, z, radius, color, x1, y1, z1, ...)` | Two beams that race around a flat ring in opposite directions, with a shower of curling tracks at each of these points when they meet there. `.to(color)` colours the second beam, `.taper(radius)` adds a small booster ring in the middle, `.spread(blocks)` is how far the tracks fly and `.count(n)` how many there are. The points sit where the ring crosses the x and z axes |
| `wave(x1, y1, z1, x2, y2, z2, height, color)` | A wave between two points. `.turns` is how many, `.axis` the way it swings, `.decay()` keeps it strongest in its middle. |
| `field(x1, y1, z1, x2, y2, z2, radius, color)` | Field lines that bulge out between two points |
| `swarm(x1, y1, z1, x2, y2, z2, radius, color)` | Specks that fly from the first point and gather around the second |
| `jet(x1, y1, z1, x2, y2, z2, radius, color)` | A jet out of a nozzle |
| `expose(x1, y1, z1, x2, y2, z2, radius, color)` | A cone of light from a lens onto a spot |
| `launch(x1, y1, z1, x2, y2, z2, radius, color)` | A coil gun that charges up and fires. `.period` is how many ticks that takes. |
| `burst(x, y, z, radius, color)` | Streaks that shoot out of a point |
| `absorb(x, y, z, radius, color)` | Specks drawn into a point |
| `sparks(x, y, z, wide, height, deep, color)` | Bursts of sparks inside a box, or on its sides with `.surface()` |
| `corona(x, y, z, radius, color)` | A halo around something round |
| `hole(x, y, z, radius, color)` | A black hole that shrinks as the recipe goes on |
| `disk(x, y, z, inner, outer, color)` | A disk of hot matter around a black hole. Its far side is bent over the hole, whichever way you look at it. `.stretch` is the size of the hole itself, a smooth black ball that covers its blocks and makes way when a player comes close, `.spread` how far the middle of the hole is above the disk. `.dense(radius, height)` makes its inner part solid out to that radius, to hide the blocks it runs around. With `.mode('out')` it is a white hole: a ball of light that matter streams away from. |
| `cherenkov(x, y, z, radius, height, color)` | Cones of light that particles leave in a tank |
| `digits(x, y, z, radius, color)` | Ones and zeros drawn into a point |
| `bits(x, y, z, wide, height, color)` | Code on a flat screen. `.points` is letters across, `.turns` lines. |
| `answer(x, y, z, wide, height, color)` | A dark screen that thinks, and has the answer at the end |
| `holo(x, y, z, radius, color)` | A globe with a route drawn over it |
| `voidpit(x, y, z, radius, color)` | A pit without a floor |
| `gas(x, y, z, radius, height, color)` | Gas that is squeezed together |

Liquids and clouds:

| Method | Draws |
|---|---|
| `liquid(x, y, z, wide, height, deep, color)` | A body of liquid with waves and `.count` bubbles. `.round()` for round tanks, `.clear(0 to 1)` is how solid it looks. |
| `fall(x1, y, z1, x2, z2, height, color)` | Drops that fall from a line |
| `flocs(x, y, z, wide, height, deep, color)` | Flakes that sink and stick together |
| `globe(x, y, z, radius, color)` | A floating ball of water |
| `cloud(x, y, z, radius, height, color)` | Clouds pulled down into an opening |
| `mist(x, y, z, radius, height, color)` | Mist that rises |

Solid things:

| Method | Draws |
|---|---|
| `bees(x, y, z, wide, height, deep)` | Bees. `.taper(0 to 1)` keeps them out of the middle. |
| `drone(x, y, z, size, yaw, color)` | A drone that flies off and comes back with a load |
| `rotor(x, y, z, radius, height, color)` | A rotor with `.count` blades |
| `hammer(x, y, z, reach, yaw, color)` | A hammer that strikes the point |
| `piston(x1, y1, z1, x2, y2, z2, radius, color)` | A polished steel rod that slides from the first point to the second and back, in any direction. `.width` is the length of its head, `.taper` how thick that is, `.to` its colour and `.yaw` the side the light comes from. `.mode('strike')` slams it down and lifts it slowly, and `.sound('minecraft:block.anvil.land')` plays a sound on every blow in place of the usual working sound. |
| `slab(x, y, z, wide, height, deep, dx, dy, dz, color)` | A block that moves back and forth, or strikes with `.mode('press')` |
| `debris(x, y, z, wide, deep, height, color)` | Rubble that falls. A negative height makes it float up, `.as('iron_ore', 'gold_ore')` makes it of real blocks. |
| `drum(x, y, z, radius, wide, height, color)` | Honeycombs in a drum |
| `wafers(x1, y1, z1, x2, y2, z2, radius, step, ticks, color)` | Wafers on their way from one point to the other |
| `logs(x1, y, z, x2, radius, color)` | Logs that turn into charcoal |
| `build(x, y, z, size)` | Something put together piece by piece |
| `brain(x, y, z, radius, color)` | A brain |
| `capsule(x, y, z, radius, height, color)` | A capsule that is cut open |

Shapes that follow the progress of a recipe play at their own pace when a recipe is shorter than six seconds, so fast machines don't flicker.

Each of them returns the part, which has these settings:

| Setting | Meaning |
|---|---|
| `.width(blocks)` | Thickness of a beam or ring, from the middle to the edge. Default 0.08. |
| `.speed(n)` | Pulse and turning speed. Default 1, negative turns or flows the other way. |
| `.tilt(degrees)` | Leans a ring, sigil or ripple over, so it tumbles around the machine's vertical axis. For motes, the most their paths lean. |
| `.to(color)` | A second colour. Shapes with two ends run from one to the other, shapes with several pieces take turns, and the rest fade between the two. |
| `.count(n)` | How many strands, vines, seeds, hoops, bolts, sparks, rays, ripples, frames or nested cubes, up to 64. |
| `.axis('x')` | What a round shape turns around: `x` along the strings, `y` up (the default) or `z` along the aisles. |
| `.taper(radius)` | Radius at the far end of a helix or of hoops. |
| `.turns(n)` | Full turns of a helix or a vine from end to end. |
| `.rungs()` | Joins the first two strands of a helix like a ladder. |
| `.points(n)` | Points of a sigil's star, or letters across a screen of code, 3 to 64. |
| `.orbit(radius)` | Moves an orb, item, gem, cube, sigil, ring, ripple, motes or rays in a circle around its position. A negative radius starts on the other side. |
| `.stretch(blocks)` | Length of the trail behind sparks. Turns a `rise` into streaks such as rain or steam. |
| `.grow()` | Starts at a quarter of its size and is full size when the recipe finishes. For orbs, rings, motes, sigils, cubes, gems, ripples and rays. |
| `.alt()` | Draws runes in the enchanting table's alphabet. |
| `.opacity(0 to 1)` | Default 1. |
| `.delay(0 to 1)` | When it appears while the machine starts up, which takes two seconds. Without it, beams light up one after another in the order they are listed and the rest is there from the start. |
| `.dark()` | Black in the middle with the colour around the edge. For beams, orbs and rings. |
| `.highlight('text')` | Thicker while the id of the running recipe contains the text, and the other beams with a highlight dim. Pulses stay bright on all of them. |
| `.phase(0 to 1)` | Starts a repeating shape part of the way in, so several don't move together. |
| `.size(n)`, `.spread(n)` | Size of sparks and exposures; how far drops and specks scatter. |
| `.turn(index, count, ticks)` | Takes turns with other shapes: this is number `index` of `count`, each for so many ticks. |
| `.beat(start, length, every)` | Shown from tick `start` for `length` ticks, out of every `every`. |
| `.on('block_name')` | Repeats the shape on every block of the machine with this name. Its position is then counted from that block. |
| `.smoke(color)` | Smoke of this colour instead of steam. |
| `.always()` | Shown whenever the multiblock is formed, not only while it works. |
| `.look('text', band, flame, boosters)` | Paints a rocket for recipes whose id or item inputs contain the text. `flame` is the colour of its exhaust, `boosters` puts one on each side. The first one that matches is used. |
| `.sound('launch', 'landing')` | Sounds of a rocket taking off and coming back. Muffling the machine turns them off. |

Everything fades out when the machine stops or waits for power. It works with and without shaders, and costs nothing for machines that are out of range or out of view. It is client side only: recipes and machines behave the same with it turned off. **On or off for one machine:** the screen of every multiblock that has effects gets a button with sparks on it. It is saved with the machine and counts for everyone who sees it. `/gtextras_effects` turns all of them off or back on in game and remembers it, which is the same as `machineEffects` in `config/gtextras.json`. Calling `create` again for the same machine replaces its effects. The faces of the newer shapes are kept and drawn again until they change, at most sixty times a second and less often further away.

### Forestry individual ingredient

A Forestry bee keeps its genome in capability data, not in its plain item NBT. Forge writes only the plain NBT when a recipe is copied, sent to the client or saved again, so a recipe that names a bee with `forge:nbt` can lose the genome on the way and end up as a Forest drone. This ingredient names the species instead, and builds the real stack from Forestry's own API each time it is needed.

```json
{ "type": "gtceu:forestry_individual", "species": "forestry:bee_pirate", "stage": "drone" }
```

| Field | Meaning |
|---|---|
| `species` | The species id, for example `forestry:bee_pirate` (required) |
| `stage` | The life stage: `drone` (default), `princess`, `queen` or `larvae` |
| `species_type` | The species type, `forestry:bee` by default |

Use it anywhere a recipe takes an ingredient, for example as the `ingredient` inside a `gtceu:sized` content entry of a GregTech recipe added as datapack JSON (`ServerEvents.highPriorityData` and `event.addJson`). It matches only a stack of that species and stage, and it is sent to the client as just the three ids, so the client builds the real bee itself. It needs Forestry; without Forestry it is not registered.

### Multiblock abilities

Used in a pattern like `Predicates.abilities(GTX.MANA_INPUT)`.

| Ability | Hatch |
|---|---|
| `GTX.FE_OUTPUT` | FE dynamo hatches |
| `GTX.MANA_INPUT`, `GTX.MANA_OUTPUT` | Mana hatches |
| `GTX.SOURCE_INPUT`, `GTX.SOURCE_OUTPUT` | Source hatches |
| `GTX.BLOOD_INPUT`, `GTX.BLOOD_OUTPUT` | Blood hatches |
| `GTX.WILL_INPUT`, `GTX.WILL_OUTPUT` | Will hatches |
| `GTX.bridgeInput('<bridge>')`, `GTX.bridgeOutput('<bridge>')` | Bridge hatches of the named bridge |

Working examples, including rotation recipes for both interface types, are in `examples/test_multiblock/`.

---

## Configuration

| File | Type | Content |
|---|---|---|
| `gtextras-fluids.toml` | server | Fluid lists for blood, mana, Source and the five will types, and the `willItems` list. Entries are fluid ids or `#tags`, optionally `=ratio`. |
| `gtextras-trades.toml` | common | `ignoreItems` (item ids or `#tags`; drops any villager or wandering trader trade that sells or asks for them; by default Productive Bees' advanced hives, expansion boxes and honey treats, PneumaticCraft's basic drones and printed circuit boards, Forestry's proven frame and the Eye of Ender), `ignoreProfessions` (profession ids that get no trades), `applyToWanderingTrader`, `listVersion` (which version of the mod's own list the file has; missing entries are added to an existing file once per version, set it to 0 to get them again). Example: `ignoreItems = ["productivebees:advanced_oak_beehive"]`. Applies to trades generated after the change. |
| `gtextras-hatches.toml` | server | Storage and rate per resource and tier (rate is per tick; an existing world keeps its old values, so delete the file to pick up new defaults), `euPerOperation` (EU drawn from the multiblock's energy hatches each time the hatch moves something on its own, default 0), `transferParticles` to turn the Ars style orbs on mana and source hatches off, and `meteorBeamTicks` for the ticks one beam of the Meteor Platform needs per block at each tier. |
| `config/gtextras.json` | client | Coil and research badge settings, `machineEffects` (draws the [machine effects](#machine-effects) of scripts, on by default, `/gtextras_effects` switches it in game) and `machineEffectsDistance` (how many blocks away they are drawn, default 64). |
| `kubejs/config/gtextras_bridges.json` | startup | Bridge definitions: name, beam colours, resonance capacity and decay, link range, energy transfer settings. Falls back to `config/gtextras-bridges.json`. |

Server configs are per world and sync to players. Put copies in `defaultconfigs/` to set them for new worlds. Fluids that are not installed are skipped.

---

## Faster world loading
All of this happens before the world opens, nothing is moved to after joining. Each part does nothing when its mod is missing. Unless noted, the result is the same as without GT Extras.

* **GregTech recipe generation:** GregTech looks up the material of a fluid through a table that is still empty while recipes are generated, and went through every material again for each lookup. The empty table is remembered until the fluid tags change.
* **GregTech recipe lookup:** for every machine type GregTech went through every recipe in the pack to find that machine's. Recipes are grouped by type once, and counting how often an ingredient is used takes one table search instead of three.
* **Almost Unified:** its duplicate check compared each recipe with every other recipe of its type. Only recipes whose fields can match are compared now. A hash of the compared fields picks them, and Almost Unified's own comparison still decides, so two recipes that happen to share a hash are not mixed up. This also speeds up `/reload`.
* **KubeJS:** a script asking for recipes of one `type` (`forEachRecipe`, `recipeStream`, `remove` and the others) went through every recipe in the pack. Recipes are grouped by type once.
* **MEGA Cells:** bulk compression compared every compressing recipe with every decompressing one. They are looked up by item.
* **Powah:** its guide went through all crafting recipes twice for each Powah item. It takes one pass.
* **Create in JEI:** the Bulk Blasting tab compared every smelting recipe with every blasting one. Only recipes for the same item are compared.
* **GregTech in JEI:** JEI builds every recipe page once to read its ingredients. Those pages are built without text and buttons, and each machine's saved screen is read once. Pages you open are built in full.
* **JEI search:** JEI wrote its search indexes (names, tooltips, tags, mods and so on) one after another. Each is written on its own thread, and JEI waits for all of them.
* **Two JEI tabs are left out:** Grindstone, and Create's copy of all normal crafting recipes under the Mechanical Crafter. Mechanical Crafters still make those recipes, and Create's own mechanical crafting recipes keep their tab. Set `hideGrindstoneTab` or `hideCreateCraftingCopies` to `false` in `config/gtextras.json` to bring them back.

After the recipe scripts have run, the log has a "Recipe scripts took" entry that lists the slowest ones.

## Ores of other mods
GregTech makes the first ore processing step only for its own ore blocks. Its ore processing page in JEI lists every ore with the right tag, so another mod's ore looks supported and then no machine takes it.

GT Extras gives those ores GregTech's macerator and forge hammer recipes, with the same time, power and byproducts. After that step the ore is GregTech's own crushed ore, so everything else already works.

* An ore is picked up when it is in the `forge:ores/<material>` item tag of a GregTech material that has ore processing. That includes materials registered by scripts, nothing has to be listed anywhere.
* Ores that already have a recipe in that machine keep it. Removing GregTech's own recipe for a material removes the copies too.
* Ores with `deepslate`, `nether` or `end` in their name copy the recipe of GregTech's ore in that rock.
* `/reload` makes them again. The log says how many recipes were added.

Settings in `config/gtextras.json`:

| Setting | Meaning |
|---|---|
| `modOreRecipes` | Set to `false` to turn this off. |
| `oreTagMaterials` | Tag names that mean a material with another name. Default: `aluminum` is aluminium, `niter` is saltpeter, `peridot` is olivine, `quartz` is nether quartz. |
| `oreYields` | Ores worth several normal ones. Default: Powah's uraninite ore 2 and dense uraninite ore 4, the same as their drops. |

## Machines with fewer modes than before
A GregTech machine with several recipe types saves the selected one as a number. When a pack update takes a recipe type away from a machine, that number can point past the end of the list in worlds made before the update, and GregTech crashes the world every time it is opened ("Index 2 out of bounds for length 2"). With GT Extras the machine goes back to its first mode, and the player picks the mode again. This covers multiblocks and single block machines, and needs no setting.

## ElementalCraft fixes
ElementalCraft 6.0.1 is the last version for Minecraft 1.20.1. GT Extras fixes these bugs in it, most of them fixed by its author in versions for newer Minecraft. ElementalCraft's jar is not changed, and nothing happens without it.

* Right clicking a Water Mill or Air Mill wood saw crashed the game.
* The Spring Shrine never worked. Ones placed before this fix have to be broken and placed again.
* Hitting something with a Kirin jewel crashed the game. It now does magic damage, 5 or 10 against undead.
* Element beams, pumps, valves and priority rings dropped nothing when removed from a pipe.
* Pipes stayed connected to a block that had been replaced by one without elements.
* The guide book stayed locked. Its entries now open as you pick up the items they ask for.
* Drawing pipe covers and shrine previews disturbed particles nearby.
* The missing element valve model warning is gone.

ElementalCraft's purified ores are left out: an extra item for every ore in the pack, recipes for each of them, and seconds of loading. The Ore Purifier has nothing to do without them, and purified ores you already have can't be smelted. Set `removePurifiedOres` to `false` in `serverconfig/gtextras-hatches.toml` to bring them back.

## JEI freeze and crash on long recipe lists
JEI puts the recipes you can craft right now at the front of the list, and builds every recipe in it to find them. The uses of a crafting table, or of ProjectE's Philosopher's Stone, are all crafting recipes in the pack. With tens of thousands of them the game stands still for close to a minute and times out of its own world.

GT Extras skips that sorting for lists with more than 500 recipes, so they open right away in their normal order. Shorter lists still show craftable recipes first, and bookmarked recipes always come first. `jeiCraftableSortLimit` in `config/gtextras.json` changes the limit, `0` always sorts.

JEI 15.75 also closes the game when a recipe on the page shows an item that is not in the item registry, with "item has no key in the Item registry: air". Forge rebuilds the registries when a singleplayer world closes, so the freeze above could end in that crash. GT Extras leaves the slot empty. If an item is missing while the world is open, the log has its class and the recipes it is in.

## Recipe viewer

GregTech only shows coil and temperature requirements natively for the Electric Blast Furnace, Cracker and Pyrolyse Oven. Custom multiblocks registered through KubeJS show nothing, and research requirements are not shown outside the Assembly Line's own UI. The recipe viewer half of this mod fills both gaps.

* **Coil requirement:** the coil list is read from the block registry at runtime, so coils added by KubeJS (`event.create('x_coil_block', 'gtceu:coil')`) show up automatically. The requirement is read from the recipe's own data tag, the value set with `.addData("RequiredTemp", 1000)`.
* **Research requirement:** a recipe with a GregTech `ResearchCondition` (`.scannerResearch(...)` or `.stationResearch(...)`) shows the data item it demands (data stick, orb or module) next to the coil icon. Assembly Line recipes are skipped since GregTech already shows this.
* **Resource grid:** mana, Source, blood, will and RPM requirements are drawn as a grid of cells, red for inputs and green for outputs, with `/t` for per tick amounts. Hover a cell for the full number. The cells also work as recipe lookups (R and U) on EMI and JEI.

### JEI

When EMI is not installed the same info is drawn by a JEI category decorator. GregTech's recipe type ids are discovered by reflection; list any that are missed under `jeiRecipeTypes`. `jeiEnabled` turns the JEI side off.

### Recipe order in JEI

GregTech recipe pages in JEI are sorted by power, so the recipes a machine tier can run come first. The order is voltage, then total EU/t (voltage times amperage), then duration, then recipe id, all ascending. Generator recipes are sorted by the power they produce. Only the display order changes: circuits, inputs and the way machines pick a recipe stay the same.

### Copy ids from JEI

For pack development. On JEI's recipe screen, hold Shift and left click a recipe's output slot to copy that recipe's id, or hold Alt and left click any slot, input, output or catalyst, to copy that slot's item id (a fluid slot copies the fluid's id). The copied id is also printed in chat. This works for every recipe category, and it is turned off by `copyRecipeId` in `config/gtextras.json`. The hovered recipe id can also be copied with the "Copy hovered recipe id" key (default I).

### Blood Magic meteor tab

Adds a "Blood Magic Meteor" tab to EMI (or JEI) for every `bloodmagic:meteor` recipe, the ones behind the Mark of the Falling Tower ritual: the ritual, the catalyst item, the blood the meteor costs with the ritual's activation included, the explosion and meteor radius, and every layer with its radius and blocks. Turn it off with `meteorTab`; `meteorActivationCost` sets the activation cost added to that figure (250,000 LP by default). Meteors are sorted by blood, cheapest first, and so is the Blood Magic Rituals tab. If another meteor EMI addon is installed you will see two tabs, so disable one.

### Icon row (research, coil, circuit, voltage)

The voltage box is drawn by this mod as a coloured tier badge (each tier has its own colour, the name is scaled to fit so ZPM, LuV and UHV no longer overflow). It reads the tier from GregTech's widget, so clicking to step the overclock tier still updates it.

The Assembly Line never gets a research box from this mod; GregTech's own research slot stays where it is. Every other category with research (for example a prototype assembler) gets the research box in the row.


Categories where GregTech draws its own coil icon (for example the Electric Blast Furnace) have that icon moved into the coil box so it does not overlap the row.
Recipes that need a coil, a research data item or a programmed circuit get a row of equal boxes at the bottom right of the recipe page, left to right: **research, coil, circuit, voltage**. A box is only drawn when the recipe has that info; the others keep their place, so the voltage box is always the rightmost one.

* **Research:** the data item (stick, orb or module) the recipe's research condition asks for. If the research is for a specific item, that item is named in the tooltip.
* **Coil:** the coil requirement, cycling through every coil that qualifies, with the temperature, level or tier in the tooltip. `Coil:` and the name of the lowest coil that works are written to the left of the row, unless GregTech already writes the coil itself.
* **Circuit:** the recipe's programmed circuit, drawn as the circuit item with its number. GregTech lists the circuit as an item input, so a recipe that already uses every item slot (a Large Chemical Reactor with three inputs, say) had no slot left for it and it disappeared from the page. The circuit is now taken out of the item input slots and shown here instead, for every GregTech recipe type with no per-recipe setup. Hover it for "Set the machine's circuit to N". On JEI the box is an input slot, so R or U on the circuit still lists the recipes that use it.
* **Voltage:** GregTech's own tier label (EV, HV and so on), moved into the last box. Clicking it still steps the overclock tier like before.

The row only appears for categories that have at least one recipe with research, a coil or a circuit; other categories look as GregTech draws them. The circuit only leaves the item slots when its box will be drawn. Turn the circuit box off with `showCircuitBadge` in `config/gtextras.json`; it is also off whenever `enabled` or `showExtraBadges` is false, or `jeiEnabled` is false with EMI absent, and the circuit then shows in its item slot as GregTech draws it.

### Badge configuration

`config/gtextras.json` is written on first launch. After an update, settings it does not have yet are added with their defaults and the rest is left as it is.

```json
{
  "enabled": true,
  "namespaces": ["gtceu", "kubejs"],
  "autoDetect": true,
  "autoDetectKeys": ["ebf_temp", "RequiredTemp", "required_temp", "coil_temp", "temperature"],
  "categories": {
    "gtceu:electric_blast_furnace": { "dataKey": "ebf_temp", "mode": "temperature" }
  },
  "showResearchIcon": true,
  "researchExcludedCategories": ["gtceu:assembly_line"],
  "showCircuitBadge": true,
  "offsetX": 0,
  "offsetY": 0
}
```

To wire up your own multiblock, add its recipe category id and the data key your recipes use. `mode` picks which coil property the number is compared against:

| mode | matched against | used by |
|---|---|---|
| `temperature` | coil temperature in K | Electric Blast Furnace and co. |
| `level` | coil level | Multi Smelter parallels |
| `tier` | coil tier | Pyrolyse Oven, Cracking Unit |

If a category has no entry, `autoDetectKeys` is tried in order. `showResearchIcon` is a master toggle for the research badge, `researchExcludedCategories` lists categories to skip, and `showCircuitBadge` turns the programmed circuit box on or off.

---

## Known issues

* The Rotation Interface and the controller status fix in 0.19.4 have not been tested in game by the author.
* Bridge hatches, packets, resonance (0.20.0) and wireless energy (0.21.0) have not been fully tested in game by the author.
* If another EMI addon also adds a Blood Magic meteor tab, you will see two tabs. Turn one off.

---

## Building

JDK 17. Put the dependency jars in `libs/` (see `libs/README.md`), then run `./gradlew build`. The jar lands in `build/libs/`.

## Card height log

The client log prints `[gtextras] card sizing active, version X` once and `[gtextras] card extra: <type> = N` for each recipe type. N is the extra height this mod adds to that type's card; 0 means the card is not stretched by this mod.
