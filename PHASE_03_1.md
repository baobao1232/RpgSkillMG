# Phase 03.1 — Item Core Stability

- Weapon upgrade read once; armor uses aggregate base/upgrade/rune stats; rune readers use configured slot count (bounded 64, legacy default 3).
- Mythic multi-item drops roll separate items instead of cloning one generated instance. Existing duplicate IDs are not rewritten.
- Upgrade selects positive existing base stats, preserves original rates and stone level ranges; checks stone category, protection and chance items, single equipment instance and output vacancy; per-player countdown bound to open inventory; consume one of each supplied material, including protection on success or failure, return protected equipment unchanged on failure, reset unprotected on failure. Block drag.
- Rune output vacancy, single item, identified gear, valid rune, consume one rune only after metadata changes, remove unsafe fallback branches, block drag.
- Member command whitelist; admin operations remain restricted.

No build or runtime test. Legacy accessory stat application, existing UUID duplicates, complete item factory, title-based GUI identification, all identify/seller/skin transaction paths, and malformed YAML still require further audit. Test +9 cap, concurrent players, full inventory, close during countdown, protected failure, rune slot 4+, and normal player permissions.
