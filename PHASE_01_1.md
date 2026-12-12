# Phase 01.1 — Dynamic Skill Tree GUI

Adapted from the supplied KongGuildsSky JAR's GuiSkillTree: 54 slots, 9x5 viewport, X/Y camera, orthogonal links and model IDs 10001–10004.
Open /skill, then Cây kỹ năng (slot 17). Bottom row: 45 points, 46 discard pending edits, 47 left, 48 up, 49 reset, 50 down, 51 right, 52 confirm, 53 return.
Left-click queues +1, right-click removes one queued point. Closing inventory discards the session. Skills must already be learned under the existing RPG rules; prerequisites are checked against committed levels. Confirm validates the entire batch before mutating character data.
Edit plugins/RPGTest/skilltree/<class>.yml; exact skill names, node x/y, camera origin and explicit visual links. Empty layouts export deterministic positions from existing skills. Missing nodes are placed automatically. Auto-connections derive from configured prerequisites; explicit links do not change gameplay requirements. Reopen menu to reload layout. Duplicate coordinates fall back to automatic positioning.
Existing resource pack must provide PAPER custom models 10001/10002 (inactive) and 10003/10004 (active); set lane.use-models false for vanilla panes. No new external plugin dependency.
Original list and six equipped skill slots retained. Existing JSON save API and passive routines reused; disk writes are not transactional. No skill balance values generated. Build and server integration tests still required.
