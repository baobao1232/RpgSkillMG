# Optional GameUI 0.0.36 quest adapter

The user-supplied GameUI JAR exposes Java 21 public API. Its inspected server backend map includes 1.21.11 and 26.x, not 1.21.8. The adapter deliberately activates only on 1.21.11 with 0.0.36. Existing RPG and other dependencies still need a separate compatibility test on 1.21.11. No server upgrade is performed. No GameUI JAR is committed or redistributed.

For an ordinary Paper 1.21.8 build: mvn clean package. This uses native fallback. For the optional adapter, copy your existing GameUI-0.0.36.jar to libs/GameUI-0.0.36.jar, then mvn -Pgameui clean package. Install GameUI separately on a compatible test server.

Set backend: gameui in RPGTest/dialog-layout.yml to require the engine, or auto to allow native fallback. Set GameUI/config.yml dialog.showWarningIcon: false and restart if desired. The engine's pack must be rebuilt and loaded by clients with the registered layout; use GameUI's own pack workflow. GameUI background-image and portrait-image accept pre-registered GameUI sprite names; empty defaults to rectangles. This is not automatic skin lookup. Existing portrait PNGs remain untouched.

The adapter registers a fixed layout, uses public RectElementPart, ImageElementPart, dynamic TextElementPart, LEFT alignment, HoverStyle, clickId, AbstractDialogGui.setPlainText/setVisible/update. Same NPC page changes reuse an open view; actual no-flash behavior depends on GameUI/client. Quest validation is delegated to existing token checks. No shared vanilla button texture overrides are generated or applied. Remove any old quest-text-buttons-test pack from client.

This is an initial integration implementation; no full Maven build or server/client test was performed. Verify actual layout coordinates, hover wash, dynamic text (especially Vietnamese), pack registration and close lifecycle on compatible server before deploying. It is not a port of GameUI to Paper 1.21.8.
