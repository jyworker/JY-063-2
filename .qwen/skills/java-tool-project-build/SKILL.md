---
name: java-tool-project-build
description: Building a pure Java project (no Maven/Gradle) with javac and jar, generating build.sh, and updating .gitignore
source: auto-skill
extracted_at: '2026-06-09T13:53:27.491Z'
---

## Context

This skill applies when the user asks to compile, build, or package a Java project that uses no build tool (no pom.xml, no build.gradle). The project may have its own bundled JRE, resources (images, music, text files), and a custom MANIFEST.MF.

## Steps

1. **Discover project structure** — List the `src` directory, glob for `*.java`, check for `pom.xml`/`build.gradle` to confirm no build tool is present.
2. **Find the main class** — Read `src/META-INF/MANIFEST.MF` (if present) for `Main-Class` entry, and search for `public static void main` in Java files as fallback.
3. **Compile** — Run `javac -d out/production -sourcepath src src/code/<MainClass>.java`. Pass `-Xlint:deprecation` if warnings are acceptable. The output directory is `out/production/`.
4. **Copy resources** — If the project has a `src/resource` directory with images, music, or data files, copy them into the output directory: `cp -r src/resource out/production/resource`.
5. **Package JAR** — Use `jar cfm <jar-name>.jar src/META-INF/MANIFEST.MF -C out/production .` to create an executable JAR with the manifest.
6. **Generate build.sh** — Write a `build.sh` script that:
   - Takes an optional `clean` argument to remove `out/` and the JAR.
   - Creates the output directory, compiles, copies resources, and packages the JAR.
   - Uses `set -e` for fail-fast behavior.
   - Is made executable with `chmod +x`.
7. **Update .gitignore** — Add entries for IDE files (`.idea/`, `*.iml`), build output (`out/`, `*.class`, `*.jar`), OS files (`.DS_Store`, `Thumbs.db`), and bundled JRE if present (`jre/`).

## Tips

- Always read the MANIFEST.MF first — it contains the exact Main-Class entry needed for the JAR.
- If no MANIFEST.MF exists, use `jar cfe <jar-name>.jar <main-class> -C out/production .` instead (the `e` flag embeds the main class).
- For projects with dependencies, list them on the javac classpath with `-cp` and bundle them into the JAR's `Class-Path` manifest attribute.
- When generating build.sh, ensure paths are relative to the script's directory using `$(cd "$(dirname "$0")" && pwd)` for portability.