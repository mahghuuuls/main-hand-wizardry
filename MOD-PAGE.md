Restricts player-held [Electroblob's Wizardry](https://www.curseforge.com/minecraft/mc-mods/electroblobs-wizardry) wands so spells can only be cast, selected, and shown on the wand spell selection HUD while the wand is in the main hand. Players can still carry a wand in the offhand, but must move it to the main hand to use it.<br>

<span style="color:#d6a100">**AI usage disclaimer:** This mod was developed with AI-agent assistance using [this agent workflow](https://github.com/mahghuuuls/minecraft-1.12.2-mod-agent-workflow). The project owner reviewed the work during development.</span>

### Behavior

- **Main-hand-only casting:** Wands held in the offhand cannot cast spells. Blocked offhand interactions are silent and do not consume wand mana, trigger cooldowns, play casting animations or sounds, or fire spell-cast effects.
- **Main-hand-only spell selection:** Cycling or quick-selecting spells only affects a wand held in the main hand. Moving a wand between hands preserves its selected spell.
- **Conditional wand HUD:** The wand spell selection HUD only appears when a wand is held in the main hand. Unrelated HUD elements remain unaffected.
- **Active cast interruption:** Moving an actively casting wand out of the main hand (or swapping between two wands) immediately interrupts the cast, including charged and continuous spells. Already completed spell effects remain unaffected.
- **Preserved interactions:** Carrying a wand in the offhand does not block normal main-hand items, vanilla block interactions (such as chests or doors), or Wizardry ally toggling.
- **Non-wand spellcasting unaffected:** Spell scrolls, artefacts, NPC casters, and non-wand spellcasting items (such as [Ancient Spellcraft](https://www.curseforge.com/minecraft/mc-mods/ancient-spellcraft) shields, tomes, orbs, and melee weapons) keep their normal behavior.
- **No configuration or extra content:** The restriction is universal, creates no config file, and adds no items, blocks, recipes, keybindings, or persistent save data.

### Installation and Compatibility

- **Requirements:** Requires Electroblob's Wizardry (verified minimum `4.3.19`) and [MixinBooter](https://www.curseforge.com/minecraft/mc-mods/mixinbooter) (`11.18+`, or Cleanroom's built-in MixinBooter).
- **Client and server:** Required on the server to enforce main-hand casting and spell selection in multiplayer. Clients without the mod can still join, though installing it on both client and server is recommended so the wand spell selection HUD hides cleanly and blocked offhand clicks stay silent locally.
- **Addons and integrations:** Applies to all Electroblob's Wizardry wands, including addon wands built on Wizardry's wand item (`ItemWand`). Tested alongside [Just Another Wizardry Mana System](https://www.curseforge.com/minecraft/mc-mods/just-another-wizardry-mana-system) (blocked offhand attempts spend no player mana, while main-hand casts spend mana normally). Loads cleanly alongside Ancient Spellcraft and includes an optional server-side guard so radial spell selection also requires a wand to be in the main hand, degrading gracefully if internal classes change.

### Links

- [Source Code & Issue Tracker (GitHub)](https://github.com/mahghuuuls/main-hand-wizardry)
