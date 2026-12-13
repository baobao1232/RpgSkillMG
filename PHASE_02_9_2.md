# Phase 02.9.2 — P0 execution and damage fixes

- Active skill state scoped by player UUID; cast sessions invalidated on lifecycle clear; stale cast callbacks reject changed character, recheck weapon on successful input.
- Lời Chúc Phúc Của Thần restores each eligible party member's own mana, preserving 5/15/29% and showing actual delta.
- Huyết Linh Thuật preserves current-health percentage formula, uses validated fixed damage, heals actual drain, cannot drain dummy simulated HP. Bộc Phá preserves fixed 5 splash input with attributed damage validation.
- Common validation checks PvP protection, party, own pet, death, target validity. Reflection runs after event acceptance. Actual damage return capped by victim health. Fixed damage does not add STR/AP/DEF/crit/soul or normal durability/knockback effects.
- Existing YAML, skill names, animations and prerequisites unchanged. Legacy delayed tasks outside CastHandler remain to migrate; no universal cast context for projectiles yet. Nhạc Công normal attack, passive stats, native fire/poison, reflection-specific skill branches and other legacy skills remain pending. No build/runtime tests; verify synthetic damage event interaction, NPC behavior, party mana, concurrent casting, fixed damage and character switching on server.

## Mana formula correction
Lời Chúc Phúc Của Thần calculates one restore amount from the caster's maximum MP (5/15/29% by skill level), applies it once per eligible recipient including the caster, caps by each recipient's own maximum MP, and displays the actual delta. No cooldown, cast, or percentage changes.
