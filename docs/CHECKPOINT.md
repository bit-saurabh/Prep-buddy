# Phase 4 · verify, docs, release and study content
## Scope and rules
Owner authorized this phase after E+F+X (M7 c5bd1c2). Step 0 clean, incremental debug and unit checks up to date. Owner reports Phases 1–3 passed on vivo X300.
Read AGENTS.md, checkpoint and latest progress. Section 15 applies with this phase's overrides. No new features, schema changes (stop), edits to instruction.md, device tools, emulator, new key, secrets or history rewrites. APK file copy only.
Overwrite checkpoint before/after milestones and each 4–6 topic batch. Log ~8 lines incl Not verified and commit once each. WIP if budget low. No clean, long logs or polling. Stop on widget blocker or second identical test failure.
Filtered tests only except release gates E4/C10: assembleRelease, all JVM, androidTest compile, lint (stop/log if stalled >5m). Recheck only failures then repeat gate. Raise versionCode, original signing identity, verify signature, permissions and SHA-256.
Expand only 01–08 in order. Preserve all facts, questions, tables, code, exact H1/H2 and seed keys. No H3. H4 or bold labels. 600–1500 words, floor 500. Plain phone-friendly original examples, ≤4 columns, short code. Teach intuition, trace, trade-offs, mistakes, answered questions and 3–5 hinted exercises. Run available examples and record coverage and uncertainty in CONTENT-NOTES.
C1 ONLY first 3 DSA topics then STOP for approval. After approval C2–9 batches run content structure + seed tests only. Last completed topic (seedKey): dsa-patterns/strings.
## Milestones
- E1 Audit requirements and PLAN → GAPS with phone links — done · d84402b
- E2 Fix bugs, lint, tests, permissions, UI and lists — done · 4a98844
- E3 DEVICE-TEST, TEST-REPORT, README, SETUP — done · eee2aab
- E4 Privacy scrub, ignore checks, 1.0.0 release and eight-step update — done · 960203b
- C0 Reader tests, caching, timing, tree snapshot and content checks — done · 2b8a8da
- C1 First three DSA topics and style stop — in progress
- C2 Remaining DSA — not started
- C3 OOP and patterns — not started
- C4 DBMS and SQL — not started
- C5 OS and networks — not started
- C6 System design — not started
- C7 Web development — not started
- C8 AI engineering — not started
- C9 Aptitude, introduction and HR — not started
- C10 Corpus, re-sync preserving progress, 1.1.0 gate, docs and six-step update, stop — not started
## Now
WAITING FOR OWNER: style approval
- Big O, Arrays and Strings verified.
- Stop before Hashing. No sample APK.
- Apply requested edits to these three first. Re-ask only if requested.
## Uncommitted work
Yes — C1 sample, guard, notes and log awaiting this milestone commit.
## Next action
Wait for “approved” or changes before C2, which starts with dsa-patterns/hashing.
## Decisions
- Prior phase phone checks passed by owner report. Separate Phase 4 device checks remain open.
- Owner permits only name in instruction.md §0 and root path in BLUEPRINT to be redacted. Done, seed tests passed.
- Keep seed-v1 and seed-keys frozen. Advance ContentStructureTest.completedThrough each batch. Only untouched 1.0 suffix exempt. 1.1.0 checks all.
- C10 test re-sync with old snapshot plus statuses, progress and revision data. Update README, TEST-REPORT, CONTENT-NOTES and progress. Stop after C10.
## Not verified yet
Phase 4 X300 checklist and instrumentation execution. X300 Phase 4 checks, instrumentation execution, remaining 130 topics and 1.1.0. Signed 1.0.0 (13) at app/build/outputs/apk/release/app-release.apk · SHA-256 39987F72176F0B940B016705A92F10DE034AB15C49EA8C914153847F9FD5E365.
