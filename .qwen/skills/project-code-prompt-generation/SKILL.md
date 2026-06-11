---
name: project-code-prompt-generation
description: Analyzing a Java project's source code to generate categorized programming prompts (code generation, feature, bug fix, etc.)
source: auto-skill
extracted_at: '2026-06-09T13:53:27.491Z'
---

## Context

This skill applies when the user asks to generate programming prompts/tasks based on an existing project's backend code. The prompts should be difficult, 80-150 characters each, and organized into specific categories.

## Steps

1. **Read all source files** — Read every `.java` file in the project's `src` directory to understand the full backend logic: data structures, algorithms, game rules, AI logic, file I/O, threading, and UI coupling.
2. **Identify core mechanics** — Extract the key domain logic:
   - Data structures (board representation, piece states, score tracking)
   - Rules engine (move validation, capture detection, win/loss/draw conditions)
   - AI/algorithm (search strategies, evaluation functions, decision trees)
   - State management (turn switching, undo/redo, game lifecycle)
   - Persistence (file I/O, serialization, leaderboard)
   - Audio/threading (sound playback, thread safety issues)
3. **Identify pain points and extension opportunities** — Look for:
   - Hardcoded values that could be configurable
   - Tight coupling between UI and logic
   - Deprecated API usage (e.g., `Thread.stop()`)
   - Missing features common in similar projects
   - Potential bugs (recursion without termination, encoding issues, race conditions)
4. **Generate prompts by category** — For each category, create prompts that:
   - **0-1 Code Generation**: New subsystems that extend the project (network server, AI engine, database, API, localization framework)
   - **Feature Iteration**: Incremental enhancements on existing code (difficulty levels, undo stack, timers, export, observer pattern)
   - **Bug Fix**: Specific reproducible bugs found in the code (infinite recursion, resource leaks, incorrect counters, encoding bugs)
   - **Code Understanding**: Deep analysis of a complex algorithm's execution flow
   - **Code Refactoring**: Architectural improvements (layered architecture, dependency injection, event-driven design)
   - **Engineering**: Build tool migration, CI/CD pipeline, dependency management
   - **Testing**: Unit test suites covering edge cases and core logic
5. **Format output** — Write to a `prompts.md` file with markdown headers per category, each prompt as a numbered list item. Ensure each prompt is 80-150 characters and references specific classes/methods from the project.

## Tips

- Read every file before generating prompts — surface-level understanding leads to generic prompts.
- For bug fix prompts, verify the bug is reproducible by tracing the code path mentally.
- For 0-1 code generation prompts, ensure they are grounded in the project's domain (e.g., don't suggest a "shopping cart" for a chess game).
- Keep prompts concise but specific — mention exact class names, method names, and data structures so the developer knows exactly what to modify.
- The "difficult" requirement means prompts should require multi-step implementation, not single-line changes.