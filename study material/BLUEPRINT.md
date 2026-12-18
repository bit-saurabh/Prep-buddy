# Interview prep handbook · Blueprint

**Phase 1 · Awaiting approval**  
**Root** `C:\Users\Admin\Desktop\19-12`  
**Audience** Final-year candidate preparing for software engineering, full-stack and AI engineering roles across Indian campus placements, startups and product companies.

The handbook will support three entry points. Look up a forgotten pattern in under a minute, practise it against tests, then explain the choice and its limits aloud. The default study day is five hours. This file specifies what will be built. Module content, repository initialization and tests wait for approval.

## 1. Scope at a glance

| Module | Tested tasks | Guided drills | Main output |
|---|---:|---:|---|
| 01 · DSA | 144 | 0 | 26 pattern folders with graded problems |
| 02 · OOP and design | 22 | 0 | Pillars, refactors, patterns and five low-level designs |
| 03 · DBMS and SQL | 61 | 0 | 50 SQL questions and 11 database exercises |
| 04 · Operating systems | 13 | 0 | Scheduling, memory and concurrency labs |
| 05 · Computer networks | 11 | 0 | Local clients, servers and protocol traces |
| 06 · System design | 14 | 6 | Small working components and six design documents |
| 07 · Practical development | 13 | 0 | One offline task per topic |
| 08 · AI engineering | 24 | 0 | Local retrieval, evaluation and optimization pipeline |
| 09 · Projects | 0 | 35 | Four project interviews, STAR and explanation rehearsal |
| 10 · Aptitude and communication | 28 | 9 | Quantitative drills, HR preparation and coding narration |
| 11 · Revision system | 0 | 28 | Two-page summary, quiz, cards, roadmap and mocks |
| **Total** | **330** | **78** | **408 assigned activities** |

**Counting rule.** One tested task has one public entry point or class contract, one practice file, one reference solution and a matching test group. A guided drill is a spoken, written or review activity with a rubric. Counts exclude worked examples, templates, supporting utilities, individual flashcards and the separate DSA roadmap supplement described in section 5. Priority sets study order. All listed topics will be built, including Optional ones.

## 2. Final folder tree

The tables in section 3 are the directory manifest. In each module, replace `<topic>` with each numbered slug in its table. The tree shows shared layouts once. Extra documents are listed explicitly.

```text
19-12/
├── BLUEPRINT.md
├── AGENTS.md
├── README.md
├── PROGRESS.md
├── requirements.txt
├── conftest.py
├── .gitignore
├── tools/
│   └── verify_module.py
├── 01-dsa/
│   └── <topic>/                         [tested layout]
├── 02-oop-and-design/
│   └── <topic>/                         [tested layout]
├── 03-dbms-sql/
│   ├── seed.py
│   ├── fixtures/{schema.sql,seed.sql}
│   ├── demos/{index_plan.py,rollback.py}
│   └── <topic>/                         [tested layout]
├── 04-operating-systems/
│   ├── demos/race_and_lock.py
│   └── <topic>/                         [tested layout]
├── 05-computer-networks/
│   ├── fixtures/{dns.json,http_messages.json}
│   └── <topic>/                         [tested layout]
├── 06-system-design/
│   ├── <topic>/                         [tested layout]
│   └── designs/
│       ├── TEMPLATE.md
│       ├── url-shortener.md
│       ├── rate-limiter.md
│       ├── chat-app.md
│       ├── news-feed.md
│       ├── notification-service.md
│       └── file-storage.md
├── 07-practical-development/
│   ├── <topic>/                         [tested layout]
│   ├── examples/{react,node,express}/    [optional JavaScript companions]
│   └── fixtures/                        [local service contracts and config samples]
├── 08-ai-engineering/
│   ├── <topic>/                         [tested layout]
│   ├── fixtures/{corpus.jsonl,queries.jsonl,provider_responses.json}
│   ├── providers/{base.py,offline.py,optional_http.py}
│   └── run_pipeline.py
├── 09-projects/
│   ├── {01-eduquest,02-tracer,03-codelens-ai,04-daily-brew}/
│   │   ├── notes.md
│   │   └── PROJECT_QA.md
│   ├── 05-star/{notes.md,STAR.md}
│   └── 06-explanation/{notes.md,PROJECT_TEMPLATE.md}
├── 10-aptitude-and-communication/
│   ├── 01–07 topic folders              [tested layout]
│   └── 08–10 topic folders              [guided layout]
└── 11-revision-system/
    ├── CHEATSHEET.md
    ├── ROADMAP.md
    ├── DSA_SUPPLEMENT.md
    ├── flashcards/{01-dsa.jsonl,...,11-revision-system.jsonl}
    ├── tools/quiz.py
    ├── tests/{test_quiz.py,test_cards.py,test_roadmap.py}
    └── <topic>/                         [guided layout]
```

| Layout | Files inside the topic |
|---|---|
| Tested | `notes.md`, `template.py` where a reusable pattern helps, `practice/t01_<slug>.py`, `solutions/t01_<slug>.py` and `tests/test_t01_<slug>.py`. Repeat the triplet up to the stated count. |
| Guided | `notes.md` with prompts, self-check criteria and a retry rule. The named documents or tools above hold the full activity where applicable. |
| Design reviews | The six documents in `06-system-design/designs/` are the six guided drills. Each links to related tested topics. |
| Local state | Generated only when used. Ignore `.venv/`, Python and pytest caches, temporary databases, quiz history under `.local/` and credentials. Never overwrite learner work during verification. |

## 3. Topic manifest

### 01-dsa · 144 tested tasks

Very high and High both map to **Must-know**, Medium to **Good-to-know**, Low to **Optional**. Topics without a supplied band default to High. Difficulty counts are easy / medium / hard. The two lower-band splits are proposed defaults.

| Topic folder | Priority | Band | Tasks | E / M / H | Main focus |
|---|---|---|---:|---|---|
| 01-big-o | Must-know | High | 6 | 2 / 2 / 2 | Growth, nested loops, recursion, amortization, auxiliary space |
| 02-arrays | Must-know | Very high | 6 | 2 / 2 / 2 | In-place updates, scans, subarrays |
| 03-strings | Must-know | Very high | 6 | 2 / 2 / 2 | Parsing, matching, frequency patterns |
| 04-hashing | Must-know | Very high | 6 | 2 / 2 / 2 | Membership, grouping, complements, collisions |
| 05-two-pointers | Must-know | Very high | 6 | 2 / 2 / 2 | Converging and same-direction pointers |
| 06-sliding-window | Must-know | Very high | 6 | 2 / 2 / 2 | Fixed and adaptive windows, invariants |
| 07-binary-search | Must-know | Very high | 6 | 2 / 2 / 2 | Bounds, duplicates, monotone answer spaces |
| 08-prefix-sums | Must-know | High | 6 | 2 / 2 / 2 | Range queries, difference arrays, prefix counts |
| 09-sorting | Must-know | High | 6 | 2 / 2 / 2 | Elementary sorts, merge, partition, stability, keys |
| 10-recursion | Must-know | High | 6 | 2 / 2 / 2 | Base cases, call stacks, divide and conquer |
| 11-backtracking | Good-to-know | Medium | 4 | 1 / 2 / 1 | Enumeration, pruning, undoing state |
| 12-linked-lists | Must-know | High | 6 | 2 / 2 / 2 | Reversal, cycles, merging, sentinels |
| 13-stacks-and-queues | Must-know | High | 6 | 2 / 2 / 2 | LIFO, FIFO, deques, monotonic structures |
| 14-heaps | Must-know | High | 6 | 2 / 2 / 2 | Priority queues, top-k, stream merging |
| 15-binary-trees | Must-know | High | 6 | 2 / 2 / 2 | Traversals, paths, height, ancestors |
| 16-bsts | Must-know | High | 6 | 2 / 2 / 2 | Ordering, validation, rank and updates |
| 17-tries | Optional | Low | 3 | 1 / 1 / 1 | Prefix indexing, search, deletion |
| 18-graphs | Must-know | High | 6 | 2 / 2 / 2 | Adjacency, BFS, DFS, components, cycles |
| 19-topological-sort | Good-to-know | Medium | 4 | 1 / 2 / 1 | Prerequisites, indegrees, cycle detection |
| 20-dijkstra | Good-to-know | Medium | 4 | 1 / 2 / 1 | Weighted paths, stale entries, restrictions |
| 21-union-find | Optional | Low | 3 | 1 / 1 / 1 | Components, path compression, union by size |
| 22-dynamic-programming | Must-know | High | 6 | 2 / 2 / 2 | State, transitions, memoization, tabulation, 1D and 2D |
| 23-greedy | Must-know | High | 6 | 2 / 2 / 2 | Local choices, proof, counterexamples |
| 24-bit-manipulation | Must-know | High | 6 | 2 / 2 / 2 | Masks, XOR, shifts, signed integers |
| 25-matrices | Must-know | High | 6 | 2 / 2 / 2 | Traversals, transformations, grid search |
| 26-intervals | Must-know | High | 6 | 2 / 2 / 2 | Overlap, endpoints, merging, sweep lines |

**Check** · 21 × 6 + 3 × 4 + 2 × 3 = 144, comprising 47 easy, 50 medium and 47 hard. Each problem gets an original statement, constraint and example, progressive hints, a pattern label and a one-line real-world use. Familiar problem names may be cross-references only.

### 02-oop-and-design · 22 tested tasks

| Topic folder | Priority | Tasks | Practice coverage |
|---|---|---:|---|
| 01-oop-pillars | Must-know | 4 | One each for encapsulation, abstraction, inheritance and polymorphism. Include composition comparisons. |
| 02-solid | Must-know | 5 | One refactor per SRP, OCP, LSP, ISP and DIP, preserving behavior under tests |
| 03-singleton | Good-to-know | 1 | Lifecycle and test isolation |
| 04-factory | Must-know | 1 | Object creation by configuration |
| 05-observer | Must-know | 1 | Subscription and event delivery |
| 06-strategy | Must-know | 1 | Interchangeable policies |
| 07-decorator | Good-to-know | 1 | Layered behavior |
| 08-builder | Good-to-know | 1 | Validated construction |
| 09-adapter | Good-to-know | 1 | Interface compatibility |
| 10-command | Optional | 1 | Reversible actions |
| 11-parking-lot | Must-know | 1 | Allocation, tickets, release and capacity |
| 12-lru-cache | Must-know | 1 | Low-level data structure and eviction invariants |
| 13-elevator | Good-to-know | 1 | State transitions and requests |
| 14-notification-system | Must-know | 1 | Channel selection, retries and failure isolation |
| 15-tic-tac-toe | Good-to-know | 1 | Legal moves, win and draw conditions |

### 03-dbms-sql · 61 tested tasks

| Topic folder | Priority | Tasks | Practice coverage |
|---|---|---:|---|
| 01-sql-basics | Must-know | 6 | Q01–06 · SELECT, NULL, filters, ordering and limits |
| 02-aggregation | Must-know | 6 | Q07–12 · Aggregates, GROUP BY, HAVING and conditional counts |
| 03-joins | Must-know | 8 | Q13–20 · Inner, left, self, anti-joins and row multiplication |
| 04-subqueries | Must-know | 6 | Q21–26 · Correlated queries, IN, EXISTS and NULL traps |
| 05-ctes | Good-to-know | 6 | Q27–32 · Staged queries and recursive CTEs |
| 06-window-functions | Must-know | 6 | Q33–38 · Ranking, partitions, frames, running totals and LAG |
| 07-analytical-sql | Good-to-know | 8 | Q39–46 · Cohorts, top-N, retention, deduplication and date ranges |
| 08-writes-and-schema | Must-know | 4 | Q47–50 · INSERT, UPDATE, DELETE and schema constraints |
| 09-normalization | Must-know | 3 | Keys, functional dependencies and decomposition through 3NF, with BCNF follow-up |
| 10-indexing | Must-know | 2 | Single and composite indexes, EXPLAIN QUERY PLAN demo |
| 11-acid | Must-know | 1 | Invariant under an interrupted transfer |
| 12-transactions | Must-know | 2 | Commit, rollback demo and savepoints |
| 13-isolation | Good-to-know | 2 | Isolation levels, anomalies and two-connection observations |
| 14-sql-vs-nosql | Must-know | 1 | Model a shared workload with relational and document representations |

Use one deterministic SQLite seed with related users, orders, items and events, including ties and missing rows. SQL tasks return a SQL string plus bound parameters. Grade actual rows or post-write state, preserving duplicates and requiring order only when specified. Re-seed per test. Differentiate classroom isolation schedules from behavior SQLite can demonstrate.

### 04-operating-systems · 13 tested tasks

| Topic folder | Priority | Tasks | Practice coverage |
|---|---|---:|---|
| 01-processes | Must-know | 1 | Lifecycle, process state trace and context switches |
| 02-threads | Must-know | 1 | Shared state, thread lifecycle and joining |
| 03-cpu-scheduling | Must-know | 4 | FCFS, non-preemptive SJF, Round Robin and Priority with wait and turnaround measures |
| 04-deadlocks | Must-know | 1 | Necessary conditions and Banker's safe-sequence algorithm |
| 05-memory-management | Must-know | 1 | Allocation and fragmentation simulation |
| 06-paging | Must-know | 3 | Address translation notes and FIFO, LRU, Optimal replacement simulators |
| 07-synchronization | Must-know | 2 | Controlled race and lock fix, bounded producer–consumer using threads |

### 05-computer-networks · 11 tested tasks

| Topic folder | Priority | Tasks | Practice coverage |
|---|---|---:|---|
| 01-tcp-ip | Must-know | 2 | TCP/IP stack, IP, ports, TCP versus UDP, echo server and client |
| 02-osi | Good-to-know | 1 | Map a packet journey to layers |
| 03-http-https | Must-know | 2 | HTTP request parser and minimal HTTP server using sockets |
| 04-tls | Must-know | 1 | Handshake and certificate-validation trace with fixtures |
| 05-dns | Must-know | 1 | Offline resolver walkthrough, records and TTL |
| 06-rest | Must-know | 1 | Methods, resources and idempotency |
| 07-status-codes | Must-know | 1 | Map success and failure cases to HTTP status codes |
| 08-websockets | Good-to-know | 1 | Connection lifecycle and event ordering |
| 09-url-journey | Must-know | 1 | Sequence browser, DNS, transport, TLS, HTTP, caching and rendering |

### 06-system-design · 14 tested tasks and 6 guided design reviews

| Topic folder | Priority | Tasks | Practice coverage |
|---|---|---:|---|
| 01-caching | Must-know | 1 | Service-level LRU with TTL and a controllable clock, distinct from module 02 |
| 02-load-balancing | Must-know | 1 | Distribute requests across healthy backends |
| 03-databases | Must-know | 1 | Read and write workload model |
| 04-sharding | Good-to-know | 1 | Partition keys and skew |
| 05-replication | Good-to-know | 1 | Replication lag and read visibility |
| 06-cap | Good-to-know | 1 | Simulate policy choices during a partition |
| 07-queues | Must-know | 1 | In-memory pub-sub queue with subscriber isolation |
| 08-api-design | Must-know | 1 | Versioning, request validation and pagination |
| 09-estimation | Must-know | 1 | Requests per second, peak load, storage and bandwidth |
| 10-rate-limiting | Must-know | 2 | Token bucket and sliding window |
| 11-consistent-hashing | Good-to-know | 1 | Stable hashing, virtual nodes and key movement |
| 12-url-shortener | Must-know | 1 | Base62 mapping, collisions and lookup |
| 13-bloom-filter | Optional | 1 | Membership, false positives and sizing |

| Design document | Priority | Guided reviews |
|---|---|---:|
| URL shortener | Must-know | 1 |
| Rate limiter | Must-know | 1 |
| Chat app | Must-know | 1 |
| News feed | Good-to-know | 1 |
| Notification service | Must-know | 1 |
| File storage | Good-to-know | 1 |

Every design follows the same order. Requirements, scale estimates, API, schema, architecture, bottlenecks and trade-offs. Each ends with an interviewer constraint change and a self-review checklist.

### 07-practical-development · 13 tested tasks

| Topic folder | Priority | Tasks | Offline exercise |
|---|---|---:|---|
| 01-react | Must-know | 1 | Hooks, state management, effects and stale response handling through a component-state trace |
| 02-node | Must-know | 1 | Predict event-loop and async callback ordering for a bounded example |
| 03-express | Must-know | 1 | Middleware ordering, routing and error propagation |
| 04-rest | Must-know | 1 | Test a paginated endpoint with invalid inputs |
| 05-mongodb | Must-know | 1 | Work with document fixtures, filters and projections |
| 06-postgresql | Must-know | 1 | Portable relational query with PostgreSQL-specific differences called out |
| 07-jwt | Must-know | 1 | Auth middleware decisions using a supplied token-verification boundary |
| 08-oauth | Good-to-know | 1 | Validate a simulated authorization callback and state |
| 09-docker | Good-to-know | 1 | Prepare a Dockerfile and check its build and runtime contract |
| 10-ci-cd | Good-to-know | 1 | Complete a GitHub Actions workflow and check steps, triggers and permissions |
| 11-git | Must-know | 1 | Branch, stage, review and recover in a disposable history |
| 12-aws | Good-to-know | 1 | Match compute, storage and access needs to an offline AWS configuration |
| 13-testing | Must-know | 1 | Unit and integration tests, mock boundaries and regression cases |

The portable Python contract is the marked task. React, Node and Express also get JavaScript examples matched to the same inputs. Use optional Node for companion checks where practical. No required npm install. Git can use a temporary repository when installed, with the history fixture available everywhere. Dockerfile and CI tasks validate supplied structured expectations locally. No claims of a real build, deployment, framework render or provider login based on a fixture.

### 08-ai-engineering · 24 tested tasks

| Topic folder | Priority | Tasks | Practice coverage |
|---|---|---:|---|
| 01-llm-apis | Must-know | 1 | Provider interface, reply validation, timeout and retry decisions using a fake |
| 02-tokens-and-context | Must-know | 2 | Token estimation and context packing with reserved output budget |
| 03-prompt-engineering | Must-know | 2 | Prompt construction and structured-output contracts |
| 04-embeddings | Must-know | 2 | TF-IDF vectors from scratch and cosine similarity with zero-vector handling |
| 05-chunking | Must-know | 3 | Fixed-size, overlapping and structure-aware chunks |
| 06-rag | Must-know | 2 | Assemble grounded context, then connect retrieval to a swappable generator |
| 07-vector-search | Must-know | 2 | Brute-force top-k and metadata-filtered retrieval with stable ties |
| 08-evaluation | Must-know | 3 | Recall@k, mean reciprocal rank and a repeatable evaluation harness |
| 09-cost-and-latency | Must-know | 2 | Token cost calculator and latency distribution comparison |
| 10-caching | Good-to-know | 1 | Cache invalidation by corpus, prompt and model version |
| 11-guardrails | Must-know | 2 | Validate evidence attribution and handle unavailable evidence |
| 12-prompt-injection | Must-know | 2 | Separate untrusted content and test safe handling of conflicting instructions |

The mini RAG demo will run end to end with a tiny local corpus, deterministic sparse vectors and an offline response generator. The provider boundary will allow explicitly enabled real HTTP calls via environment configuration. No key, internet, model download or external vector store in the default path or tests. Label estimates, simulated latencies and measured values separately.

### 09-projects · 35 guided drills

| Topic folder | Priority | Drills | Scope supplied by the candidate |
|---|---|---:|---|
| 01-eduquest | Must-know | 8 | MERN, authentication and API integration |
| 02-tracer | Must-know | 8 | Embeddings, LLMs and GitHub integration |
| 03-codelens-ai | Must-know | 8 | Static analysis and AI |
| 04-daily-brew | Must-know | 8 | Retrieval, LLM optimization, latency, cost and testing |
| 05-star | Must-know | 2 | Ownership and a setback, using situation, task, action and result |
| 06-explanation | Must-know | 1 | One reusable project explanation with short and extended versions |

Each `PROJECT_QA.md` covers eight question families. Motivation, architecture, technology selection, hardest problem, scaling to 100k users, limitations, security improvements and performance improvements. Each gets an answer skeleton, evidence prompt and follow-up. Leave `[FILL IN]` for unverified details, including individual contribution, internals, deployment, metrics and outcomes. Distinguish a scaling proposal from an achieved traffic level. This handbook uses only the supplied project summaries as the starting point.

### 10-aptitude-and-communication · 28 tested tasks and 9 guided drills

| Topic folder | Priority | Tasks | Format and focus |
|---|---|---:|---|
| 01-percentages | Must-know | 4 | Tested · Change, reverse percentages and successive changes |
| 02-ratios | Must-know | 4 | Tested · Proportion, mixtures and distribution |
| 03-probability | Must-know | 4 | Tested · Complements, conditional and independent events |
| 04-permutations | Good-to-know | 4 | Tested · Order, combinations, repetition and restrictions |
| 05-time-and-work | Must-know | 4 | Tested · Individual and combined rates |
| 06-logical-reasoning | Must-know | 4 | Tested · Ordering, patterns and constraints |
| 07-data-interpretation | Must-know | 4 | Tested · Tables, charts, averages and rates |
| 08-self-introduction | Must-know | 1 | Guided · Tailor a short introduction to the role |
| 09-hr-questions | Must-know | 6 | Guided · Strengths, growth area, conflict, failure, motivation and fit |
| 10-thinking-aloud | Must-know | 2 | Guided · One DSA problem and one debugging interview |

For aptitude, include formulas or reasoning rules, solved examples, shortcuts and checks on units or rounding. Attempt on paper first, then check a typed answer or implementation. Communication includes a self-introduction template, adaptable HR sample answers and a step-by-step coding narration framework.

### 11-revision-system · 28 guided drills

| Topic folder | Priority | Drills | Revision artifact |
|---|---|---:|---|
| 01-cheatsheet | Must-know | 1 | Two-page recall pass across all modules, with an A4 print check |
| 02-flashcards | Must-know | 11 | One deck review per module, including revision itself |
| 03-quiz | Must-know | 1 | Complete a randomized CLI session and retry missed cards |
| 04-technical-mocks | Must-know | 10 | Timed technical interviews with scoring and debriefs |
| 05-hr-mocks | Must-know | 5 | Timed behavioral interviews with scoring and debriefs |
| 06-roadmap | Must-know | 0 | Weekly scheduler and checklist aggregating existing work, no duplicated assignments |

Cards use UTF-8 JSON Lines with stable `id`, `module`, `topic`, `priority`, `question`, `answer` and `follow_up` fields. Cover every topic. The CLI supports module filters, sample size, optional seed, self-marking and missed-card review. Store local history by card ID. Test parsing, selection and persistence in temporary storage.

## 4. Conventions and acceptance checks

### Reading and navigation

- Use numeric kebab-case directory slugs, Markdown relative links and stable exercise IDs. Root README links modules, topics, prerequisites and recommended routes for software, full-stack and AI roles.
- Every `notes.md` starts with priority and an explicit **product-company depth** note. Use short bullets, comparison tables, small traces and code blocks.
- Keep the same sequence throughout. **Recognize it** → **Core idea** in two or three lines with a real application or analogy → **Template or key code** with complexity → **Mistakes, edge cases and traps** → **5–10 interview questions**, concise answers and likely follow-ups.
- For noncoding topics substitute a decision framework, calculation or speaking outline where code would be artificial. Mark unverified or implementation-dependent claims. Identify input variables and separate auxiliary memory, output space and average or worst cases when applicable.
- Prefer original exercises. Distinguish practice prompts from solutions, proposed designs from implemented behavior, and illustrative data from measured evidence.

### Code and test contract

- Python 3.10+ with type hints, standard library and pytest as the only required third-party dependency. No required downloads at runtime. Use UTF-8, deterministic fixtures, injected clocks, seeded randomness and platform-safe paths.
- Stubs expose the same public names and signatures as reference solutions. Their docstrings specify inputs, outputs, constraints, examples, hints and edge cases. Every untouched task raises `NotImplementedError` when invoked. Keep solution imports out of practice.
- Root `conftest.py` provides `--solutions` and a loader resolved relative to the requesting test file. Use unique module keys and pytest importlib mode so repeated names in numbered, hyphenated folders do not collide.
- Use one test suite for both modes. Include a normal case, boundary cases, failure behavior where defined and at least one discriminating case for each task. Assert observable behavior. Use small independent oracles for optimized algorithms and avoid timing-based performance assertions.
- Restrict socket tests to loopback on OS-assigned ports. Coordinate threads with barriers, events and bounded waits. Always clean up threads, sockets, files and database handles. Keep tests independent of public DNS, cloud accounts, credentials and paid APIs.

| Planned command from the handbook root | Purpose |
|---|---|
| `python -m pytest 01-dsa/02-arrays -q` | Run learner files for one topic. Untouched tasks should fail. |
| `python -m pytest 01-dsa/02-arrays --solutions -q` | Run identical tests against the reference implementation. |
| `python tools/verify_module.py 01-dsa` | Check task coverage, reference passes and intentional stub failures, plus module-specific artifact checks. |
| `python -m pytest --solutions -q` | Check all reference tasks and supporting tools built so far. |
| `python 11-revision-system/tools/quiz.py --module 01 --count 10` | Run a ten-card session for one module. |

**Verification policy.** Run the reference suite, then the untouched practice suite. Map each task ID to collected tests and require an actual failure caused by its own `NotImplementedError`. Reject collection errors, missing dependencies, timeouts, unrelated exceptions, skipped tasks or accidentally passing stubs as evidence. Run stub checks before handoff or against a pristine temporary copy, never by resetting a learner's solutions. Supporting tool tests should pass in both modes. Guided work gets link, completeness and rubric checks, with no fake failing stubs.

### Build and resume after approval

1. Create `AGENTS.md`, `README.md`, `requirements.txt`, `conftest.py`, `PROGRESS.md`, verification tooling and ignore rules. Write a progress entry for every module and topic with expected counts, test status, review status and next unfinished item.
2. Initialize a local Git repository in this root if needed. Work from 01 through 11. After each module verify the counts and artifacts, run both test modes where applicable, record results and tick only verified entries. Make a local Git commit for each completed module when available. No remote push.
3. On interruption, inspect `PROGRESS.md`, the working tree and latest local commit. Preserve edits. Resume at the first unfinished check. Continue between modules unless blocked.
4. Finish with a full solution run, pristine-stub audit, offline checks, card and link validation, roadmap reconciliation and a two-page print check. Complete the README's **How to use this handbook** section with daily flow, tests, troubleshooting and quiz instructions.

## 5. Study plan and workload reconciliation

Proposed duration is **16 weeks**, seven five-hour study days per week. The seventh day emphasizes revision, mocks and missed questions. The future roadmap will give each week concrete targets and a catch-up rule. Handbook build order stays numeric, while study sessions mix categories.

| Daily allocation | Minutes | Coverage |
|---|---:|---|
| DSA · 35% | 105 | Patterns, timed attempts and error review |
| Development · 25% | 75 | OOP, web development, system design and AI |
| Core CS · 20% | 60 | DBMS, SQL, operating systems and networks |
| Projects · 10% | 30 | Project explanations, evidence and follow-ups |
| Aptitude and communication · 10% | 30 | Quantitative work, HR and thinking aloud |
| **Total** | **300** | Quiz and mock time comes from the relevant blocks. |

**Roadmap targets and available problems differ.** The prescribed DSA topic quotas provide 47 easy, 50 medium and 47 hard problems. To support distinct attempts offline, `DSA_SUPPLEMENT.md` will add **103 easy and 70 medium** original, compact, paper-first prompts with answer checks. These 173 extra prompts sit outside the 144 module tasks and do not add practice stubs. The roadmap counts distinct IDs, with retries logged separately.

| Checklist | Planned source |
|---|---|
| 150 easy DSA | 47 tested + 103 supplemental |
| 120 medium DSA | 50 tested + 70 supplemental |
| 15–30 hard DSA | Choose from 47 tested hard tasks. Target 20 by default and retain the rest as stretch practice. |
| 50 SQL | Q01–Q50 in module 03. The 11 database labs are separate. |
| 10 technical and 5 HR mocks | The 15 guided mocks in module 11, counted once |

## 6. Assumptions and approval questions

- **Destination.** The supplied empty `19-12` directory is the handbook root. It is separate from the previous Gutbasket study materials. Only this blueprint belongs to Phase 1.
- **Environment.** Python 3.12, SQLite, Node and Git were detected. The selected Python interpreter did not have pytest available during inspection. Phase 2 will check for an existing environment or local package before testing. A first-time pytest installation may require a cached wheel or a one-time setup step. The completed exercises themselves run offline.
- **Scope.** Use English and concise recall-oriented notes. Project claims need candidate evidence. Credentials, live services and personal data are unnecessary. The generated tools, seed, optional demonstrations and quiz have verification tests of their own and are excluded from the 330 assigned tasks.

| Decision | Proposed default | Alternative if you request a change |
|---|---|---|
| How long should the roadmap run? | 16 weeks at five hours per day | Give an interview deadline or preferred number of weeks. |
| How should the extra DSA problems be delivered? | 173 offline prompts with compact answer checks | Add a separate fully tested extension track with another 173 stub/solution pairs. |
| How much real JavaScript execution is required? | Python-tested contracts plus optional JavaScript companions for React, Node and Express | Require a separate Node/framework lab with local dependencies prepared in advance. |

**Approval gate.** Reply **approved** to accept these defaults and begin Phase 2, or list the changes you want in the blueprint. No module content will be generated before approval.
