# Interview revision outline

For software engineering, full-stack and AI engineering interviews and campus placements. The checkboxes track completed Markdown files in writing order.

## Reading key

Each bullet below names one topic. The priority heading applies to every topic beneath it. The full notes will repeat the tag next to each topic.

- **Must-know** — recall, implement or explain under interview conditions.
- **Good-to-know** — recognize the pattern and explain the trade-offs.
- **Optional** — revisit for deeper follow-ups or a role-specific interview.

**Modules 01–08** will use the same quick-scan format for each topic. Recognition cues → core idea in 2–3 lines → compact template with time and auxiliary space costs → common mistakes → five interview questions with short answers. Examples will use Python, with JavaScript for React and Node/Express. SQL examples will appear inside Python database calls. For speaking prompts and other non-algorithmic topics, use an answer structure or decision checklist and mark complexity as inapplicable where appropriate. Flag assumptions and implementation-dependent details.

**Module 01** will also include five practice problems per topic, each with a name, difficulty and one-line hint. **Module 09** will compress the first eight modules onto one page.

## 01 · Algorithms and data structures

- [x] **[01-dsa.md](01-dsa.md)** — Data structures and algorithms

### Must-know

- Big O — growth rates, best and worst cases, amortized cost, recursive time and space.
- Arrays — indexing, in-place updates, subarrays and running extrema.
- Strings — traversal, parsing, character counts, palindromes and immutability.
- Hashing — dictionaries, sets, complements, grouping and collisions.
- Two pointers — opposite ends, same direction, fast and slow pointers.
- Sliding window — fixed and variable sizes, validity conditions and frequency maps.
- Binary search — exact match, lower and upper bounds, monotone answer search.
- Prefix sums — range queries, prefix counts and subarray sums.
- Sorting — elementary sorts, merge sort, quicksort, stability and custom keys.
- Recursion — base cases, progress, call stacks and recurrence relations.
- Backtracking — subsets, permutations, combinations, pruning and restoring state.
- Linked lists — reversal, merging, dummy nodes and cycle detection.
- Stacks — matching, expression processing and monotonic stacks.
- Queues and deques — FIFO processing, level order and monotonic queues.
- Heaps — priority queues, top-k, streaming and k-way merge.
- Trees — binary tree traversals, height, diameter, paths and common ancestors.
- Binary search trees — ordering invariants, validation, search, insertion and deletion.
- Graph BFS — representations, visited states, components and unweighted shortest paths.
- Graph DFS — iterative and recursive traversal, reachability and cycle detection.
- Dynamic programming — state, transitions, base cases, memoization, tabulation, 1D and 2D patterns.
- Greedy algorithms — selection rules, exchange arguments and counterexamples.
- Matrices — grid traversal, transformations, flood fill and boundary handling.
- Intervals — sorting endpoints, merging, overlap and scheduling.

### Good-to-know

- Topological sort — dependencies, indegrees, DFS ordering and cycle detection.
- Dijkstra’s algorithm — weighted shortest paths, relaxation, heap entries and weight restrictions.
- Bit manipulation — masks, shifts, XOR, set bits and signed values.

### Optional

- Tries — prefix lookup, autocomplete and memory trade-offs.
- Union-find — dynamic connectivity, path compression and union by size or rank.

## 02 · Object-oriented design

- [x] **[02-oop-and-design-patterns.md](02-oop-and-design-patterns.md)** — OOP and design patterns

### Must-know

- Classes and objects — constructors, instance versus class state, methods and object lifetime.
- Encapsulation and abstraction — interfaces, invariants and hiding implementation details.
- Inheritance and polymorphism — overriding, substitution, composition and delegation.
- SOLID — five principles, violation cues and refactoring choices.
- Factory — creation logic and extensibility.
- Strategy — interchangeable behavior and dependency injection.
- Observer — subscriptions, event delivery and cleanup.
- Low-level design — requirements, responsibilities, class relationships and walkthroughs for a parking lot and notification service.

### Good-to-know

- Singleton — lifecycle, shared state and testability.
- Builder — staged construction and validation.
- Decorator — wrapping behavior and Python decorators.
- Adapter — incompatible interfaces and third-party integrations.

### Optional

- Command — queued actions, history and undo.

## 03 · Databases

- [x] **[03-dbms-and-sql.md](03-dbms-and-sql.md)** — DBMS and SQL

### Must-know

- Relational modeling — entities, relationships, keys, constraints and referential integrity.
- Normalization — functional dependencies, anomalies, 1NF, 2NF and 3NF.
- SQL fundamentals — DDL, CRUD, filtering, NULL, DISTINCT, ordering and limits.
- Joins — inner, outer, self and anti-joins, cardinality and duplicate rows.
- Aggregation — GROUP BY, HAVING, COUNT variants and conditional aggregates.
- Subqueries and CTEs — correlated queries, EXISTS, IN and staged queries.
- Window functions — partitions, ranking, running totals, LAG and latest row per group.
- Indexing and query plans — B-trees, composite indexes, selectivity, scans and EXPLAIN.
- Transactions and ACID — atomic updates, commit, rollback and failure cases.
- Isolation and concurrency — read anomalies, locking, deadlocks and isolation levels.
- SQL versus NoSQL — access patterns, consistency, schema flexibility and trade-offs.

### Good-to-know

- Advanced schema design — BCNF, denormalization and read-heavy workloads.
- Query tuning — covering and partial indexes, pagination and N+1 queries.
- Storage and recovery — MVCC, write-ahead logging and recovery concepts.

## 04 · Core systems

- [x] **[04-operating-systems-and-networks.md](04-operating-systems-and-networks.md)** — Operating systems and computer networks

### Must-know

- Processes and threads — states, context switching, concurrency, parallelism and IPC.
- CPU scheduling — FCFS, SJF, Round Robin, Priority, waiting and turnaround time.
- Synchronization — races, locks, semaphores, condition variables and producer–consumer.
- Deadlocks — necessary conditions, prevention, avoidance and recovery.
- Memory management — stack, heap, virtual memory, paging, page faults and TLB.
- TCP/IP and OSI — layers, encapsulation, IP addresses, ports and sockets.
- TCP versus UDP — connection setup, reliability, ordering and flow control.
- DNS and the URL journey — resolution, caching, connection setup, request and rendering.
- HTTP and HTTPS — methods, headers, status codes, cookies, caching and TLS basics.

### Good-to-know

- Page replacement — FIFO, LRU, Optimal and thrashing.
- Network addressing — subnet basics, routing, NAT and proxies.
- Real-time communication — polling, server-sent events and WebSockets.
- Transport performance — congestion control, connection reuse and HTTP version differences.

## 05 · Architecture at scale

- [x] **[05-system-design.md](05-system-design.md)** — System design

### Must-know

- Requirements and estimation — functional goals, constraints, throughput, storage and bandwidth.
- API and data design — contracts, schemas, identifiers, pagination and idempotency.
- Scaling and load balancing — vertical versus horizontal scaling, stateless services and health checks.
- Caching — cache-aside, TTL, invalidation, eviction and stampedes.
- Replication and consistency — leader/follower reads, lag, availability and CAP under partitions.
- Partitioning and sharding — key choice, skew, hot partitions and rebalancing.
- Queues and background jobs — pub-sub, retries, duplicate delivery and backpressure.
- Reliability and observability — failure isolation, timeouts, metrics, logs, traces and recovery.
- URL shortener design — Base62, collisions, redirects and read traffic.
- Rate limiter design — token bucket, sliding window and distributed state.

### Good-to-know

- Consistent hashing — ring placement, virtual nodes and key movement.
- Chat application design — connections, ordering, delivery and presence.
- News feed design — fan-out, ranking and pagination.
- Notification service design — preferences, channels, deduplication and retry policy.
- File storage design — object storage, metadata, chunking and access permissions.

### Optional

- Bloom filters — approximate membership, false positives and memory trade-offs.

## 06 · Full-stack development

- [x] **[06-web-development.md](06-web-development.md)** — Frontend, backend, security and delivery

### Must-know

- React components — JSX, props, state, rendering, keys and controlled forms.
- React hooks — useState, useEffect, dependencies, cleanup, useRef and stale closures.
- React state management — lifting state, context, reducers and server data.
- Node.js — event loop, promises, async/await, errors and blocking work.
- Express — routing, middleware order, validation and centralized error handling.
- REST APIs — resources, methods, status codes, filtering, pagination and versioning.
- MongoDB — document design, embedding versus references, indexes and aggregation.
- PostgreSQL — relational design, joins, indexes, transactions and connection pools.
- Authentication and authorization — sessions, cookies, JWT lifecycle and role checks.
- OAuth 2.0 — actors, authorization code flow, PKCE, scopes and the role of OpenID Connect.
- Web security — password storage, input handling, SQL injection prevention, XSS, CSRF, CORS and secrets.
- Git — staging, branches, merge, rebase, conflicts, revert and recovery.

### Good-to-know

- React performance — profiling, memoization and unnecessary renders.
- Node streams — buffers, backpressure and memory use.
- Docker — images, containers, layers, ports, volumes and Compose.
- CI/CD — build stages, checks, environment configuration, deployments and rollback.
- AWS — IAM, EC2, S3, RDS, Lambda, networking and service selection.

## 07 · Applied AI

- [x] **[07-ai-engineering.md](07-ai-engineering.md)** — LLM applications and retrieval

### Must-know

- LLM APIs — request structure, model choice, response validation, finish reasons, rate limits and retries.
- Tokens and context windows — token budgets, truncation, sampling and output limits.
- Prompting — instruction hierarchy, few-shot examples, structured outputs and grounding.
- Embeddings — vector representations, dimensionality, normalization and cosine similarity.
- Chunking — document boundaries, overlap, metadata and retrieval granularity.
- Lexical retrieval — term frequency, inverse document frequency, TF-IDF and BM25.
- Vector search — exact top-k, distance metrics and metadata filtering.
- RAG — indexing, retrieval, context assembly, generation, citations and missing evidence.
- Retrieval evaluation — precision@k, recall@k, MRR and multi-document coverage.
- Answer evaluation — rubrics, held-out data, leakage, hallucinations and regression comparisons.
- Cost and latency — token billing, end-to-end timing, percentiles, paired benchmarks and optimization trade-offs.
- AI safety — prompt injection, data exposure, guardrails, abstention and human escalation.

### Good-to-know

- Approximate nearest-neighbor search — indexes, recall, memory and speed.
- Hybrid search and reranking — candidate generation, score fusion and reranker trade-offs.
- Caching and routing — cache keys, invalidation, model selection and fallback paths.
- RAG versus fine-tuning — knowledge freshness, behavior changes, data and evaluation needs.
- Tool calling and agents — structured arguments, permissions, stopping conditions and failure handling.

## 08 · Campus placements

- [x] **[08-aptitude-introduction-and-hr.md](08-aptitude-introduction-and-hr.md)** — Aptitude formulas, self-introduction and HR answers

### Must-know

- Percentages, profit and loss — successive changes, discounts and reverse calculations.
- Ratios, proportions and averages — weighted averages, mixtures and splits.
- Time and work — combined rates, efficiency and pipes.
- Time, speed and distance — relative speed, trains and average speed.
- Simple and compound interest — principal, rate, period and compounding.
- Probability — complements, independence and conditional probability.
- Permutations and combinations — arrangements, selections, repetition and restrictions.
- Logical reasoning — sequences, arrangements, deductions and constraints.
- Data interpretation — tables, graphs, growth rates and approximation.
- Self-introduction — 30-, 60- and 90-second versions tailored to software, full-stack and AI roles.
- Project pitch — problem, ownership, technical decision, evidence, trade-off and next improvement.
- Behavioral answers — STAR examples for teamwork, conflict, failure, learning and initiative.
- HR questions — strengths, weaknesses, motivation, role fit, career goals, relocation and questions for the interviewer.

### Good-to-know

- Number systems — divisibility, remainders, HCF and LCM.
- Thinking aloud — clarifying a coding prompt, comparing approaches, handling hints and recovering when stuck.

## 09 · Final revision

- [x] **[09-one-page-cheat-sheet.md](09-one-page-cheat-sheet.md)** — One-page summary of modules 01–08

### Must-know

- DSA pattern cues, common complexities and boundary checks.
- OOP principles and design-pattern selection.
- SQL query order, joins, indexing and transaction traps.
- OS and network comparisons and the URL journey.
- System design questions, estimation units and failure modes.
- React, Node, REST, authentication, security and deployment reminders.
- RAG pipeline, evaluation metrics and cost and latency checks.
- Aptitude formulas, introduction structure and STAR prompts.

The final page will prioritize recall cues and compact comparisons. The full templates, question sets and DSA practice lists stay in modules 01–08.
