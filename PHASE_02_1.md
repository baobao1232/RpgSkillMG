# Phase 02.1 — Stat Engine compatibility foundation

- Typed read-only snapshots of 21 existing stat keys; effective stored totals remain authoritative.
- Native armor and set deltas are already included in stored totals; the debug report separates the tracked contribution without applying it twice.
- Weapon bonuses for AP/STR/DEX/DEF/ID/EVA use the same legacy PDC keys and calculation as DamageSystem.
- DamageSystem uses snapshots; existing damage formulas, evade behavior, skill configurations and other legacy paths remain unchanged. Known issues (attacker EVA used for dodge, double DEF subtraction) are reserved for Phase 02.2.
- Admin: /rpg stats debug [player] (rpgtest.rpg.admin). Unclassified includes base, passive, buffs, and any other legacy contributions; it is not a reconstructed base stat.
- Guard null/nonfinite stat mutations and offline SPD updates.
- No automatic data migration, no changes to skill stats, no new writable store. Full source attribution, modifiers, and buff lifecycle migration remain future work.
- Owner builds and tests locally. Verify equip/unequip, weapon swap, set activation, relog, character switch, and damage parity before next phase.
