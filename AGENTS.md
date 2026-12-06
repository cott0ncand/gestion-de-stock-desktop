# AGENTS.md — ProjetIHM2

Desktop stock-management dashboard (Compose Multiplatform, JVM target). French school project (IHM); README and user-facing UI strings are in **French**.

## Build system: Kotlin CLI (Amper) — NOT Gradle

- No `gradlew`, no `build.gradle*`. All commands go through the wrapper: `./kotlin <command>` (Unix) or `kotlin.bat` (Windows).
- Project config is **`module.yaml`** at the root (`product: jvm/app`, `settings.compose: enabled`). To add a library, add a Maven coordinate under `dependencies:` there — e.g. `io.github.koalaplot:koalaplot-core` for Koala Plot (announced in README, **not yet declared** in `module.yaml`).
- The wrapper pins Kotlin Toolchain 0.14.1 and auto-provisions JDK 25 — no local JDK setup needed.
- If `JAVA_HOME` points to an **invalid** JDK home (e.g. `C:\Program Files\Java\jdk1.8.0_202\bin` — note the `\bin`), Amper fails with « Couldn't find a valid JDK home ». The wrappers `kotlin` / `kotlin.bat` now detect that and unset `JAVA_HOME` automatically (a valid JDK home is kept). To fix the machine itself: `setx JAVA_HOME "C:\Program Files\Java\jdk-23"`, then open a **new** console.
- On JDK 24+, Skiko (Compose Desktop) triggers restricted-native-access **warnings** from the JVM. The wrappers `kotlin` / `kotlin.bat` therefore inject `--jvm-args=--enable-native-access=ALL-UNNAMED` automatically into `kotlin run` (skipped if you pass your own `--jvm-args`). Manual equivalent: `./kotlin run --jvm-args=--enable-native-access=ALL-UNNAMED`.

## Commands

- `./kotlin build` — compile everything
- `./kotlin run` — launch the desktop app (opens a window; needs a display)
- `./kotlin test` — run tests (module task `:ProjetIHM2:testJvm`); test sources live in **`test/`** (flat, like `src/`), kotlin-test is provided by default
- `./kotlin check` / `./kotlin clean` / `./kotlin package`
- IDE run config "🔥ProjetIHM2 with Hot Reload" runs with Compose Hot Reload; CLI equivalent for agents: `./kotlin compose-hot-reload-mcp-server`

## Layout & entrypoint

- Single module; sources live **directly in `src/`** (flat: `src/main.kt`), not `src/main/kotlin` or `src/jvmMain`.
- Entrypoint: `main()` in `src/main.kt` → `application { Window(onCloseRequest = ::exitApplication) { App() } }` (fenêtre 1280x800, titre « Gestion de stock »). `App()` (dans `App.kt`) héberge la sidebar + la navigation par état.
- `$compose.material3` est déclaré dans `module.yaml` (les écrans utilisent `androidx.compose.material3.Text`) — ne pas le retirer.
- `build/` and `.idea/` are gitignored build output — never edit them.

## Architecture (per README — the project is still at template stage)

- Simplified MVC: **Model** = data classes (`Product`, `Order`, `User`, `Supplier`...), **View** = one Compose file per screen, **Controller** = ViewModel + `StateFlow`.
- Navigation by state: a `sealed class Screen` in `App.kt`, no external navigation library.
- Data is 100% in-memory mocks (`MockRepository`) — no database, no network.
- Charts (sales, top products) via Koala Plot once added to `module.yaml`.
