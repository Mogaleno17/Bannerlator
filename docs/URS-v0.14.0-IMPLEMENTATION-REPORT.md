# URS v0.14.0 — Development Source Patch

## Basis
This is an overlay patch for the user-provided `Bannerlator-urs-test.zip` repository.
It does not replace the repository with upstream Bannerlator and does not include the earlier
unverified URS v0.14.0 patch.

## Included changes

1. **GPU driver selection**
   - New containers on Adreno try an available Turnip driver (the existing `turnip-sdk36`
     id first, then the bundled `turnip25.1.0` asset) and keep it only if the Android driver
     probe succeeds.
   - New containers on Mali prefer an already-installed Android PanVK driver whose id or
     metadata name identifies PanVK, and only if the real probe succeeds.
   - Xclipse defaults to the System Vulkan driver. Compatible custom Android drivers can be
     selected if their real probe succeeds.
   - Turnip is not offered on Mali/Xclipse; Qualcomm proprietary driver packages are not probed
     on non-Adreno GPUs. Failed custom-driver probes that silently fall back to System are rejected.
   - No driver package is downloaded or invented by this patch.

2. **BCn default**
   - New-container BCn default changes from `auto` to `none`.
   - X11 and Wayland graphics-settings fallbacks also show `none`.
   - Users can still explicitly select `auto`, `partial`, or `full`; saved per-container choices
     are not rewritten.

3. **URS X11 build packaging**
   - Adds a dedicated `ursX11Only` Gradle task for CI builds carrying `urs-project.json`.
   - It removes the bundled Wayland-only `wayland/aio` and `wayland/adapter` driver payloads.
   - The local Bannerlator source tree is not pruned by this task. Optional `ursSlim` remains separate.

4. **Existing setup/container flow**
   - The existing `UrsActivity` first-run setup flow is left intact.
   - The existing `imagefs.tar.zst` download and SHA-256 verification are unchanged.
   - Existing game/container settings are not mass-migrated.

## Important limitations

- The repository does not contain the PanVK Android r11 driver package. PanVK auto-selection
  therefore works only when a compatible Android PanVK package has already been imported.
  This patch does not auto-download it because no verified repository/asset URL or checksum is
  present in the supplied source.
- Xclipse remains System by default. Custom drivers are exposed only when the driver metadata and
  native probe show that the Android ICD actually loads; no dedicated Xclipse driver is bundled.
- Adreno Turnip auto-selection is probe-gated. If neither the configured Turnip id nor the bundled
  asset can be installed and loaded, the new container remains on System.
- The patch does not claim that every GPU/game combination is playable.

## Validation status

- Source archive was readable and its ZIP integrity check passed during initial inspection.
- The changed source files, a pure-Java GPU policy helper, and JVM policy tests are included in this patch.
- A full Android Gradle build and physical-device tests have not been completed in this environment.
- GTA IV runtime behavior was not re-tested; existing runtime files and imagefs assets are not
  changed by this overlay.

## Apply

1. Make a backup of the `Bannerlator-urs-test` repository.
2. Extract this ZIP into the repository root, preserving the `app/...` paths and allowing the
   included files to overwrite their matching originals.
3. Run `./gradlew :app:testDebugUnitTest` and then the project's normal Android APK build.
4. Test separately on Adreno, Mali with an imported PanVK Android driver, and Xclipse with System
   and a compatible custom Android driver.

This is a development patch, not a release APK.
