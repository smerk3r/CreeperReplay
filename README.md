# CreeperReplay

Client-side recording foundation for Minecraft Java 1.21.11 + Fabric, Java 21.

## Current features

- F9 starts capture, F10 stops, and 0 opens the controls (all keybinds can be remapped in Controls).
- Saves a lightweight camera-path file in `.minecraft/creeperreplay/replays`.
- Captures the visible Minecraft desktop window during recording at 5 FPS.
- The **Export MP4** button opens a save dialog so the user can choose the destination and filename.
- MP4 encoding uses JCodec and runs on a background thread. Captured frames are downscaled to a maximum width of 1280 pixels.

## Important limitations

The current MP4 is a video capture of the visible Minecraft window while recording. The `.crp` file currently stores camera coordinates and rotation only; it does not yet contain a complete world snapshot, entity/block events, or a replay playback engine. Therefore this is not yet a render-after-recording cinematic replay export.

Keep the Minecraft window visible while recording. Desktop screen capture may include anything displayed over the game window. Captured temporary frames are stored under `.minecraft/creeperreplay/video-frames`.

Iris/Sodium/VulkanMod compatibility is a test target, not a guarantee. Renderer combinations must be verified independently.

## Build

Requires JDK 21. Run `gradle build`. The mod JAR is produced in `build/libs/`.
