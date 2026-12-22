# CreeperReplay

Client-side replay and cinematic camera mod for Minecraft Java 1.21.11 + Fabric.

## Current development stage

This first milestone establishes the Fabric client mod, left-side recording controls, a lightweight camera-path recorder, and replay-file export. It is not yet a full world-state replay engine: entity, block, and world event capture plus faithful replay playback are planned for later milestones.

## Planned features
- Left-side recording controls: Start, Pause/Resume, Stop.
- Camera path capture and .crp replay files.
- Cinematic camera editor with smooth interpolation or instant cuts.
- Timeline and keyframes.
- Compatibility testing with Sodium + Iris and a separate VulkanMod test path.

## Build

Requires JDK 21. Run `gradle build`. The mod jar is produced in `build/libs/`.

## Compatibility notes

Iris/Sodium/VulkanMod compatibility is a test target, not a guarantee. Renderer combinations must be verified independently.