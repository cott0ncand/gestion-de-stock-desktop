# AGENTS.md — ProjetIHM2

Desktop stock-management dashboard (Compose Multiplatform, JVM target). French school project (IHM); README and user-facing UI strings are in **French**.

## Build system: Kotlin CLI (Amper) — NOT Gradle

- No `gradlew`, no `build.gradle*`. All commands go through the wrapper: `./kotlin <command>` (Unix) or `kotlin.bat` (Windows).
- Project config is **`module.yaml`** at the root (`product: jvm/app`, `settings.compose: enabled`). To add a library, add a Maven coordinate under `dependencies:` there — e.g. `io.github.koalaplot:koalaplot-core` for Koala Plot (announced in README, **not yet declared** in `module.yaml`).
- The wrapper pins Kotlin Toolchain 0.14.1 and auto-provisions JDK 25 — no local JDK setup needed.

## Commands

- `./kotlin build` — compile everything
- `./kotlin run` — launch the desktop app (opens a window; needs a display)
- `./kotlin test` — run tests (module task `:ProjetIHM2:testJvm`)
- `./kotlin check` / `./kotlin clean` / `./kotlin package`
- IDE run config "🔥ProjetIHM2 with Hot Reload" runs with Compose Hot Reload; CLI equivalent for agents: `./kotlin compose-hot-reload-mcp-server`

## Layout & entrypoint

- Single module; sources live **directly in `src/`** (flat: `src/main.kt`), not `src/main/kotlin` or `src/jvmMain`.
- Entrypoint: `main()` in `src/main.kt` → `application { Window(onCloseRequest = ::exitApplication) { App() } }`. Currently a Hello-World template.
- `build/` and `.idea/` are gitignored build output — never edit them.

## Architecture (per README — the project is still at template stage)

- Simplified MVC: **Model** = data classes (`Product`, `Order`, `User`, `Supplier`...), **View** = one Compose file per screen, **Controller** = ViewModel + `StateFlow`.
- Navigation by state: a `sealed class Screen` in `App.kt`, no external navigation library.
- Data is 100% in-memory mocks (`MockRepository`) — no database, no network.
- Charts (sales, top products) via Koala Plot once added to `module.yaml`.
