# Changelog

All notable changes to Main Hand Wizardry will be documented in this file.

## [1.0.0] - 2026-12-08

### Added

- Restricted player-held Electroblob's Wizardry wands (`ItemWand` and subclasses) to main-hand-only spell casting and spell selection.
- Added silent, side-effect-free offhand blocking so blocked attempts do not consume wand mana, trigger cooldowns, or play casting animations or sounds.
- Hid the wand spell selection HUD when no eligible wand is held in the main hand.
- Added immediate interruption of active charged and continuous wand casts when the casting wand leaves the main hand, including swaps between identical wands.
- Added server-side enforcement for wand spell-cycling and quick-access packets, plus an optional guard for Ancient Spellcraft's radial spell-selection packet.

### Compatibility

- Verified baseline: Electroblob's Wizardry `4.3.19` and MixinBooter `11.18+` (Cleanroom `0.7.19-alpha` with built-in MixinBooter `12.6`).
- Verified coexistence with Just Another Wizardry Mana System `1.5.0`, Wizardry Stat Bridge `1.0.0`, WizardryUtils `1.3.1`, Ancient Spellcraft `1.8.3`, Tool Slots `1.1.0`, Threatworks `1.2.0`, Stealthworks `1.0.0`, Ashen Skills `1.0.0`, and RLCombat `2.2.6`.
- Preserved non-wand spellcasting items (such as spell scrolls and Ancient Spellcraft non-wand gear), vanilla block interactions, and Wizardry ally toggling.
