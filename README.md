# Main Hand Wizardry

An addon for [Electroblob's Wizardry](https://www.curseforge.com/minecraft/mc-mods/electroblobs-wizardry) that requires player-held wands to be wielded in the main hand to cast spells, select spells, and display the wand spell selection HUD.

## Documentation

- Player-facing description: [MOD-PAGE.md](MOD-PAGE.md)
- Release history: [CHANGELOG.md](CHANGELOG.md)
- License: [LICENSE](LICENSE)

## Mod Identity And Runtime

- **Mod ID:** `mainhandwizardry`
- **Target:** Minecraft 1.12.2 (Forge / Cleanroom, Java 8 target bytecode)
- **Required dependencies:** `ebwizardry@[4.3.19,)`, `mixinbooter@[11.18,)`
- **Installation side:** Required on the server to enforce the main-hand rule (`acceptableRemoteVersions = "*"`). Installing on both client and server is recommended so the client hides the wand spell selection HUD and suppresses local offhand casting and cycling feedback.
- **Configuration:** None. The restriction applies universally with no config file.

## Scope Boundaries

- Applies to player-held `electroblob.wizardry.item.ItemWand` items and subclasses (including compatible addon wands).
- Interrupts an active cast (charged or continuous) immediately if the casting wand leaves the main hand, including swaps between identical wands.
- Preserves vanilla block interactions (such as opening chests or using doors), Wizardry ally toggling, and non-wand spellcasting items such as spell scrolls, artefacts, and non-wand `ISpellCastingItem` gear.
- Guards [Ancient Spellcraft](https://www.curseforge.com/minecraft/mc-mods/ancient-spellcraft)'s server-side radial spell-selection packet via an optional Mixin when Ancient Spellcraft is installed, degrading gracefully if a future build changes that internal class.
- Does not add items, blocks, recipes, keybindings, or persistent NBT data.

## License

MIT. See [LICENSE](LICENSE).
