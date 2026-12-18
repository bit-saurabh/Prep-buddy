# Prep Buddy implementation plan

## Seed proposal for review

The full UTF-8 scan of all 11 files in `"study material/"` found one H1 in each, no headings deeper than H3 and balanced fences. Counts below exclude fenced content. Display titles here omit the numeric prefix pending approval.

| File | H1 title | H2 | H3 | Fenced blocks |
|---|---|---:|---:|---:|
| 01-dsa.md | DSA patterns | 28 | 0 | 28 |
| 02-oop-and-design-patterns.md | OOP and design patterns | 13 | 0 | 13 |
| 03-dbms-and-sql.md | DBMS and SQL | 14 | 0 | 14 |
| 04-operating-systems-and-networks.md | Operating systems and networks | 13 | 0 | 13 |
| 05-system-design.md | System design | 16 | 0 | 16 |
| 06-web-development.md | Web development | 17 | 0 | 17 |
| 07-ai-engineering.md | AI engineering | 17 | 0 | 17 |
| 08-aptitude-introduction-and-hr.md | Aptitude and communication | 15 | 0 | 10 |
| 09-one-page-cheat-sheet.md | Interview recall sheet | 0 | 0 | 0 |
| BLUEPRINT.md | Interview prep handbook · Blueprint | 6 | 14 | 1 |
| OUTLINE.md | Interview revision outline | 10 | 20 | 0 |

Track 01–08 in file order. H1 becomes a subject, H2 a topic, H3 a sub-topic, ignoring H4 and deeper. That gives 8 subjects, 133 topics, 0 sub-topics, 141 nodes and 133 equally weighted leaves. Arrays and Two pointers are siblings. The questions, tables, practice problems and bold labels in a topic are body text. File 08's title comes from its heading.

Exclude 09 because it condenses the material into a single recall table. BLUEPRINT proposes a different 11-module handbook, including separate OS and networking modules. OUTLINE lists writing progress and repeats content grouped by priority. Its checked boxes say nothing about study completion. Keep these three files as repository references only.

In P2-02 a Gradle Copy task will stage only the agreed files from `"study material/"` into generated assets under build/, cleaning that output on input removal. No source edits, reader or runtime filesystem access. On first launch and Settings → Re-sync, read the complete asset set and run a pure line parser. Track opening backtick or tilde fence and length, skip through a matching close, recognize ATX headings outside it, and retain empty sections. Attach a skipped level to its nearest shallower ancestor (H1 → H3 becomes a topic). Reject missing roots, duplicate roots per file, unreadable assets and malformed input before changing data.

Proposed display cleanup strips leading numbers, separator, decoration and Markdown formatting while preserving meaningful punctuation, casing and original order. Generate each seedKey from normalized path components (locale-independent lowercase, punctuation runs to hyphens), e.g. `dsa-patterns/two-pointers`. Disambiguate same-parent collisions in source order with reserved suffixes like `~2`. Keep user nodes keyless. Validate keys against the prior asset inventory when shipping changes. A rename, move or reordered duplicate can change identity. Map confirmed old paths to new ones explicitly in the release, including descendant keys. Never fuzzy-match progress.

In one Room transaction match keys including archived rows, insert new nodes, update source titles while retaining local title overrides and manual order, restore returning keys, and archive removed seed rows. Keep ancestry visible where needed for surviving custom children. Preserve leaf history through structural changes. On ambiguous identity, retain old progress on the archived row and flag for review. Commit the import marker last. A failed import leaves the previous tree intact. Test real assets twice, interrupted sync, removal, return, manual edits, duplicates, odd jumps, empty sections and hash lines inside both fence types.
