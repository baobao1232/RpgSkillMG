# Item Core Final (03.6.1–03.9)

New content-pack gear rolls rarity on identification; existing items remain unchanged. Default weights 550/280/120/45/5. Extra unique affixes 0–4 subject to pool size. Set definitions in item-core-sets.yml, existing itemsets.yml entries override. 32 class/level sets. Wear one per successful normal damage pipeline hit by default, repair scroll on cursor. Enhancement uses base stat, tier rates 20/30/40%. Salvage /it salvage then /it salvage UUID, rejects upgraded/socketed items, restores inventory on insufficient space. No new models. Configs only exported if missing.

Manual QA required: build Maven; identify each class gear; inspect affix and UUID; wear 2/4 set; remove and relog; damage at durability 6/5/1; repair with stack of 2; salvage with full inventory; check upgraded/socketed refusal; character switch and shop close. No cross-store crash transaction guarantee. Existing historical stat corruption is not migrated.
