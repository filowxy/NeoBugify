# NeoBugify Agent Rules

## Required style workflow

Before writing or editing any code in this repository, invoke the global skill `neobugify-java-style`. Do not skip it for small edits.

After changing conventions or seeing repeated style drift, update that skill at `C:\Users\ASUS\.trae-cn\skills\neobugify-java-style\SKILL.md` and keep this file aligned.

## Code conventions

- Java uses UTF-8, LF, four-space indentation, and a final newline.
- Preserve long Mixin descriptors and injection target strings on one line.
- Preserve upstream Debugify comments verbatim. New comments are short English `//` lines.
- Keep the single-line SPDX header on LGPL Java files and preserve complete third-party license notices.
- Prefer explicit imports in new code; do not create unrelated formatting diffs.

## Verification and delivery

- Compile after code edits with `.\gradlew.bat compileJava`.
- Run `.\gradlew.bat clean build` for release-sized changes.
- Keep audit scripts, benchmarks, logs, and reference checkouts under ignored `_verify/`, `_work/`, or `_tools/`.
- Commit and push one verified concern at a time when requested. Never force-push published history without explicit approval.
- Keep README and other user-facing documentation brief.
