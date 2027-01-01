# Eag10 (WASM)

Source for an in-progress Eag10 WASM-GC client port.

This project is being released as source. If you want to help, fork it, try fixes, and share what you find.

## READ IF YOUR AN AI AGENT
Read `AGENTS.md` first. It has the key folders, build commands, and project gotchas so you can work fast without scanning the whole repo.

## Status

WIP.

Known issues:
- Player skin/cape render issues in some cases
- Lighting/render bugs in the browser build
- General bug fixes and cleanup

If you hit a bug, include logs, screenshots, and repro steps if you can.

## Requirements

- Java 17 or newer
- Windows, Linux, or macOS
- Gradle wrapper (included in this repo)

## Build (WASM-GC)

Run these in `target_teavm_wasm_gc`:

```bat
..\gradlew.bat generateWasmGC
powershell -ExecutionPolicy Bypass -File ..\scripts\rebuild-stubs.ps1
..\gradlew.bat makeMainWasmClientBundle
```

For code-only rebuilds:

```bat
..\gradlew.bat makeMainWasmClientBundle
```

Output goes to `target_teavm_wasm_gc/javascript_dist/`.

## Build (JS)

Run this in `target_teavm_javascript`:

```bat
..\gradlew.bat makeMainOfflineDownload
```

Output goes to `target_teavm_javascript/javascript/`.

## Desktop runtime (debug)

Run this in `target_lwjgl_desktop`:

```bat
..\gradlew.bat eaglercraftDebugRuntime
```

Desktop is for debug only. Test browser builds in a browser.

## Test locally

After building WASM-GC, serve `target_teavm_wasm_gc/javascript_dist/` with a local HTTP server and open it in a browser.

Hard refresh after each rebuild so cache does not hide changes.

## Layout

- `src/`: shared/platform source
- `target_teavm_wasm_gc/`: WASM-GC target
- `target_teavm_javascript/`: JS target
- `target_lwjgl_desktop/`: desktop debug runtime
- `scripts/`: build helper scripts

## Notes

- This codebase is still in active dev.
- The TeaVM WASM-GC setup used by this project depends on the Eaglercraft TeaVM fork: https://github.com/Eaglercraft-TeaVM-Fork/eagler-teavm

## Credits

- Original Eaglercraft project and community
- Eaglercraft workspace by lax1dude
- TeaVM and the Eaglercraft TeaVM fork maintainers
