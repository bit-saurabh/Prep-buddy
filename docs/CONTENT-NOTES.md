# Study content review

## Baseline and reader

- The 1.0.0 baseline is eight subjects and 133 leaves. `seed-keys.txt` records all 141 keys in import order. The test-only `seed-v1` fixtures retain the original text, normalizing line endings and trailing whitespace. They are excluded from the app.
- ContentStructureTest reads the real 01–08 files. It compares original H1/H2 titles and order, rejects H3 or unsupported heading levels and unclosed fences, and checks original blocks in order. Changed lessons must have at least 500 words excluding headings and fenced code. During 1.0 drafting only the untouched suffix can be short. Move `completedThrough` with each batch to guard against reverting finished work. All topics are checked once the version changes.
- The reader supports H4, bold labels, inline code, bullets, numbered lists, quotes, tables and fences. Keep labels simple. Avoid pipes inside table cells. Tables and code pan independently. The repository indexes the bundled files off the main thread and caches each topic's blocks on demand. Re-sync replaces the index.
- TopicNotesTest used 350 sections with 5,250 prose words, 1,050 lazy items and a following topic. After one warm-up the median of five JVM runs was 2.473 ms for slicing and indexing and 2.482 ms for parsing. The test also checks object reuse. These measurements exclude Compose layout and frame timing. Scrolling speed and memory on the X300 remain unmeasured.

## Example execution and claims

C0 checked syntax handling and reading. It did not execute the original snippets. Execution records follow as topics are expanded. No content claims were added at C0.

## C1 · DSA style sample

Python 3.12.3 ran all six fenced blocks in topic order, with each lesson's original definition followed by its companion example. The largest block has 23 lines and the widest line has 58 characters. No examples skipped within C1.

| Topic | Words | Checks run |
|---|---:|---|
| Big O | 870 | Compared enumeration and formula for sizes 0–100, checked 10,000 by formula and verified rejection of a negative size. |
| Arrays | 908 | Compared both functions with exhaustive contiguous slices on all 19,530 arrays of lengths 1–6 over −2 through 2. Verified tie rule and empty-input error in best_span. |
| Strings | 931 | Ran normalization and case-fold examples, eight extra palindrome inputs, and a punctuation-insensitive key collision. |

No JDK or SQL examples occur in these three lessons. Later examples have not been run. No unresolved factual claims identified in this batch. Original practice tables supply five hinted exercises per topic. Each lesson adds two answered questions.
