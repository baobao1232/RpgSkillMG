# Quest Stage Engine
/rpg quest editor > Stage & Objective > Chuyển sang Stage Engine. Existing quests retain legacy single-group behavior until converted. Stages contain up to 32 objectives and 32 stages per quest. Modes ALL, ANY, SEQUENTIAL. Only active stage eligible for event progress. Existing inventory and level requirements are snapshots, not newly acquired items. Each stage has name, dialogue pages, completion message, objective waypoints. Stage order stored explicitly. Auto completion default for staged quests, optional manual final claim. Delivery consumes at stage transition, durable reservation locks interrupted delivery for review. Final rewards use existing claim reservation; inventory full or combat can delay auto claim. No per-stage reward grant yet. Incompatible edits to active quest definitions require manual migration; don't reorder/convert live quests while players are active. Test on Paper 1.21.8 before production. Build/runtime not verified.
Example:
```yaml
stage-order: [intro, hunt, report]
stages:
  intro:
    name: Gặp NPC
    mode: ALL
    objectives:
      talk:
        type: TALK_NPC
        target: "0"
        amount: 1
  hunt:
    name: Săn quái
    mode: ALL
    objectives:
      kill:
        type: KILL_MOB
        target: ZOMBIE
        amount: 5
      collect:
        type: COLLECT_ITEM
        target: wolf_fang
        amount: 2
  report:
    name: Báo cáo
    mode: ALL
    objectives:
      talk:
        type: TALK_NPC
        target: "0"
        amount: 1
completion:
  automatic: true
  message: Đã hoàn thành!
```
