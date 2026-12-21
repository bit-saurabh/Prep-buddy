# Study content review

## Baseline and reader

- The 1.0.0 baseline is eight subjects and 133 leaves. `seed-keys.txt` records all 141 keys in import order. The test-only `seed-v1` fixtures retain the original text, normalizing line endings and trailing whitespace. They are excluded from the app.
- ContentStructureTest reads the real 01–08 files. It compares original H1/H2 titles and order, rejects H3 or unsupported heading levels and unclosed fences, and checks original blocks in order. Changed lessons must have at least 500 words excluding headings and fenced code. During 1.0 drafting only the untouched suffix can be short. Move `completedThrough` with each batch to guard against reverting finished work. All topics are checked once the version changes.
- The reader supports H4, bold labels, inline code, bullets, numbered lists, quotes, tables and fences. Keep labels simple. Avoid pipes inside table cells. Tables and code pan independently. The repository indexes the bundled files off the main thread and caches each topic's blocks on demand. Re-sync replaces the index.
- TopicNotesTest used 350 sections with 5,250 prose words, 1,050 lazy items and a following topic. After one warm-up the median of five JVM runs was 2.473 ms for slicing and indexing and 2.482 ms for parsing. The test also checks object reuse. These measurements exclude Compose layout and frame timing. Scrolling speed and memory on the X300 remain unmeasured.

## Example execution and claims

C0 checked syntax handling and reading. It did not execute the original snippets. Execution records follow as topics are expanded. No content claims were added at C0.
