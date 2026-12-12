# Runtime stability hotfix

- Resolve missing/unknown Main-World to the player's loaded world or first loaded world; add default config.
- Resolve Vault service and PlayerPoints dynamically; display N/A for unavailable currencies in inventory. Money mutation helpers reject unavailable providers and failed transactions.
- Skip inventory refresh until character exists; reject login if character data did not load.
- Add soft dependencies for optional integrations.
- Original skills/*.yml files are absent from the repository. Restore the original nine files from a working server's RPGTest/skills folder. Do not substitute skilltree layout files or fabricate skill statistics. Existing configurations are preserved.
- Runtime and Maven verification pending on the owner's server. Other direct economy calls and optional integration paths require further audit.
