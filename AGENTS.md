# AGENTS.md

Quick notes for coding agents working in this repo.

## What this is
- Eag10 (WASM): in-progress Eaglercraft 1.10.2 WASM-GC client port.
- Source release for community fixes. Expect bugs.

## Key dirs
- `src/`: shared/platform source code.
- `target_teavm_wasm_gc/`: WASM-GC target (main browser build).
- `target_teavm_javascript/`: JS target.
- `target_lwjgl_desktop/`: desktop debug runtime.
- `scripts/`: build helpers (includes stub patch script).

## Build (WASM-GC)
Run from `target_teavm_wasm_gc` (use Java 17):
1. `..\gradlew.bat generateWasmGC`
2. `powershell -ExecutionPolicy Bypass -File ..\scripts\rebuild-stubs.ps1`
3. `..\gradlew.bat makeMainWasmClientBundle`

Code-only rebuild: `..\gradlew.bat makeMainWasmClientBundle`

Output: `target_teavm_wasm_gc/javascript_dist/`

## Other builds
- JS (from `target_teavm_javascript`): `..\gradlew.bat makeMainOfflineDownload` -> `target_teavm_javascript/javascript/`
- Desktop debug (from `target_lwjgl_desktop`): `..\gradlew.bat eaglercraftDebugRuntime`

## Known issues / gotchas
- Skin/cape render issues in some cases.
- Lighting/render bugs in browser build.
- After rebuild, hard refresh browser (cache can hide changes).
- WASM build needs the stub patch step after `generateWasmGC`.

## Rules
- Do not revert or overwrite unrelated user changes.
- Do not commit logs, build output, IDE files, or local junk.
- Keep fixes small and test the right target.
