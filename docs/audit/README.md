# Phase 02.9.1 — Static skill audit

Source snapshot: 5e6a67c6a69a858881247c0d5ca200485722b7a6. Documentation only; no gameplay changes, builds, or runtime tests.

## Scope
67 active YAML definitions in nine groups; 68 Java files under class Skills directories (including disabled TrongLucTien). Liệt Hoả Tiễn and Trọng Lực Tiễn are commented out in xathu.yml. Counts: Kị Sĩ 10, Kiếm Khách 10, Mục Sư 10, Tân Thủ 3, Nhạc Công 2, Pháp Sư Nguyên Tố 10, Thuật Sĩ 10, Triệu Hồi Sư 2, Xạ Thủ 10. Per-group reports contain YAML and source call-site extracts with original line numbers; not a complete semantic or runtime proof.

## Confirmed static findings / priority
| Priority | Finding | Evidence / action |
|---|---|---|
| P0 | Skill activation global by name rather than player | Skill.java:83–88,127–134; SkillManager.java:367–374. Scope to character/session; test concurrent casts. |
| P0 | Huyết Linh Thuật directly subtracts HP | HuyetLinhThuat.java:69,114; use validated damage/lifesteal path preserving original drain formula and actual damage. |
| P0 | Party mana restoration reads caster instead of recipient | LoiChucPhucCuaThan.java:71–86; use member data and display actual MP delta, preserve 5/15/29% levels. |
| P1 | Nhạc Công normal attack incomplete | NhacCongListener.java:20,65,93–96; no Listener interface, wrong class check, no damage dispatch at end; verify registration and intended weapon mechanics before implementing. |
| P1 | Bộc Phá splash bypasses attributed RPG damage | BocPha.java:199–207; preserve fixed 5 splash damage intention, exclude invalid targets and use common validation. |
| P1 | Viêm Tiễn Truy Tung uses separate reflection branch | ViemTienTruyTung.java:141–153; reconcile with DamageSystem reflection, preserve projectile behavior. |
| P1 | Cast state can suppress earlier projectile/DoT damage | DamageSystem.java:33; separate normal attack guard from previously authorized cast context; bind delayed tasks to character session. |
| P1 | Skill vs normal attack flag inconsistent | KiemKhach skill call sites and ThanhQuang.java:216; flag determines elemental bonus in DamageSystem.java:60. Do not blindly change balance. |
| P1 | Passive direct stat increments | CoThu, KiemVuTinhThong, TinhHoaPhapThuat, KhiTheBungNo; verify delta/idempotency at upgrade and login. |
| P1 | Native fire/poison lacks unified damage attribution | BongLua, HuyetPhe, UHonDeoBam, LoanKichTien, PhanHoaTien; preserve duration and independent effects; audit protection and kill attribution. |
| P2 | Direct heal / inaccurate hologram | ThuatHoiMau, QuyAm, HuyetLinhThuat; route effective heal and threat carefully. |
| P2 | Cooldown zero or one on active skills | Several wizard/warlock YAMLs, e.g. AmDaPhiAnh, MuaSaoBang, KhongDoTuyetDoi, DichChuyen, TuTinhQuangLao, HuyetPhe, MuiTenNguyenRua, HuyetLinhThuat, UHonDeoBam. Ask balance owner before changing. |
| P2 | Multiple scheduled tasks and entity displays | Audit cleanup on quit, death, world change, switch character; especially ThienPhat, AnhSangPhuocLanh, HoaDiemBaoDan, ThienHoaLoanTien. |
| P2 | Skill effects may occur even if damage fails | ThuanKich stun before damage, other knockback/potions after damage; preserve intended independent control rules. |
| P2 | Resurrection and pet lifecycle | LinhHonBatDiet death-state and grave consistency; summoned wolf/griffin owner attribution, cleanup and protection. |

## Next implementation
02.9.2: isolated cast/skill execution context; fix incorrect mana recipient, direct HP drain and unattributed splash, normal attack registration; then migrate damage calls with explicit type, skill identity and verified policy. Preserve names, cast patterns, prerequisites, animation, existing stats, unique skill behavior. Do not auto-enable disabled skills. Test two simultaneous players, character switch during flight, death/logout, PvP/party/WorldGuard, pet owner, dummy/aggro, multi-hit, and resource/cooldown consumption. Follow with YAML migration and balance only after baseline data.

## Reports
- [kisi](02.9.1-kisi.md)
- [kiemkhach](02.9.1-kiemkhach.md)
- [mucsu](02.9.1-mucsu.md)
- [newbie](02.9.1-newbie.md)
- [nhaccong](02.9.1-nhaccong.md)
- [phapsunguyento](02.9.1-phapsunguyento.md)
- [thuatsi](02.9.1-thuatsi.md)
- [trieuhoisu](02.9.1-trieuhoisu.md)
- [xathu](02.9.1-xathu.md)
