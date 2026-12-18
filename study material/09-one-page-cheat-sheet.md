# 09 · Interview recall sheet

**Must-know** · [Outline](OUTLINE.md) · Read once, then cover the right column and answer aloud.

| Cue | Recall |
|---|---|
| [DSA](01-dsa.md) | Pair → hash complements. Sorted → two pointers. Contiguous → sliding window if monotone, prefix counts for exact sums. Sorted boundary → binary search. Top-k → heap. Dependencies → topo sort. Fewest hops → BFS. Nonnegative costs → Dijkstra. Overlapping states → DP. |
| Complexity | Hash lookup expected O(1). Binary search O(log n). Sort O(n log n). BFS/DFS O(V+E) on adjacency lists. Check empty, singleton, ties, negatives, overflow, mutation and recursion depth. |
| [OOP](02-oop-and-design-patterns.md) | Protect invariants. Prefer composition for changing behavior. Factory creates, Strategy swaps, Observer broadcasts, Adapter translates, Decorator wraps. SOLID → responsibility, extension, substitution, small interfaces, abstractions. |
| [SQL](03-dbms-and-sql.md) | Define row grain. FROM → WHERE → GROUP BY → HAVING → SELECT → ORDER BY → LIMIT. LEFT JOIN preserves unmatched parents unless filtered away. Latest per group → ROW_NUMBER with tie-break. Index equality then order. Commit related writes together. |
| [OS and networks](04-operating-systems-and-networks.md) | Threads share memory. Lock shared updates. Consistent lock order breaks circular wait. TLB miss ≠ page fault. URL → DNS → transport + TLS → HTTP → render. TCP orders bytes. UDP sends datagrams. |
| [Design](05-system-design.md) | Requirements → peak QPS → API → schema → read/write paths → failure. Average QPS = requests/day ÷ 86,400. Cache hot reads. Queue bursts. Deduplicate retries. Replicate for copies, shard for capacity. |
| [Web](06-web-development.md) | React state is a snapshot. Clean up effects. Avoid blocking Node. Validate inputs and authorize each object. Bind SQL values. Verify JWT claims. Review staged diff → build once → canary → monitor → rollback. |
| [AI](07-ai-engineering.md) | Chunk → embed → retrieve → rerank → ground → verify. Recall@k = hits ÷ relevant. MRR = mean reciprocal first-hit rank, misses score zero. Cost = Σ(tokens × matching rate). Compare paired latency, P95 and quality. |
| [Aptitude](08-aptitude-introduction-and-hr.md) | Change % = 100 × Δ/base. Weighted mean = Σwx/Σw. Add work rates. Speed = total distance/total time. At least one = 1 − none. Choose r from n → n!/(r!(n−r)!). |
| Interview | Clarify → baseline → invariant → code → trace → cost. Project → user, ownership, decision, evidence, limit. STAR → situation, task, action, result. State what you would verify. |
