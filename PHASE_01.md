# Phase 01 - Core Stability

- Shared manager instances, synchronous online-player loading and shutdown skin persistence.
- Missing skill configurations no longer abort startup; install original server skill YAMLs to enable skills. No invented balance values.
- Empty default itemsets.yml is bundled; existing server configuration is preserved.
- MarketSkinLibrary source path matches its existing package.
- Skill initialization is idempotent. Command registration reports missing declarations.
- /vantieu remains reserved: implementation is not complete.
- Death and Bard listeners remain disabled pending gameplay regression tests; no new death penalties enabled.
- Build/runtime verification still required. Existing Java 17/Spigot 1.20.4 compile target and 1.21.4 runtime declaration are unchanged pending dependency validation.
