# 05 · System design

[Outline](OUTLINE.md) · 16 topics · 80 interview questions

**Whiteboard order** · Clarify requirements → estimate peak demand → choose an API and schema → trace a write and a read → break a dependency → explain the trade-off. The snippets illustrate individual decisions. Their costs describe local operations, not distributed response times.

[01 Requirements and estimation](#01-requirements-and-estimation) · [02 API and data design](#02-api-and-data-design) · [03 Scaling and load balancing](#03-scaling-and-load-balancing) · [04 Caching](#04-caching) · [05 Replication and consistency](#05-replication-and-consistency) · [06 Partitioning and sharding](#06-partitioning-and-sharding) · [07 Queues and background jobs](#07-queues-and-background-jobs) · [08 Reliability and observability](#08-reliability-and-observability) · [09 URL shortener design](#09-url-shortener-design) · [10 Rate limiter design](#10-rate-limiter-design) · [11 Consistent hashing](#11-consistent-hashing) · [12 Chat application design](#12-chat-application-design) · [13 News feed design](#13-news-feed-design) · [14 Notification service design](#14-notification-service-design) · [15 File storage design](#15-file-storage-design) · [16 Bloom filters](#16-bloom-filters)

**Reference links** · [Resilient retries](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/) · [Partitioning](https://learn.microsoft.com/en-us/azure/architecture/patterns/sharding) · [Cache aside](https://learn.microsoft.com/en-us/azure/architecture/patterns/cache-aside) · [Bloom filters](https://redis.io/docs/latest/develop/data-types/probabilistic/bloom-filter/) · [CAP](https://www.ibm.com/think/topics/cap-theorem)

## 01 Requirements and estimation

**Must-know** · Someone asks for a scalable service without giving numbers.

Ask who uses it, what they do, which failures matter and how much delay is acceptable. Separate active users from registered accounts.  
100,000 daily users × 20 requests gives 2 million per day, about 23 per second on average. A 10× peak is about 231 per second.

```python
def estimate(dau, requests, peak_factor, writes, bytes_each):
    average = dau*requests/86400
    return average, average*peak_factor, writes*bytes_each
```

**Cost** · O(1) time and space. Writes are per day, storage is raw bytes per day.  
**Watch for** · State assumptions for peak factor, payload, retention, indexes and replicas. Distinguish requests per second from concurrent users.

| Interview question | Short answer |
|---|---|
| Functional requirement? | An operation such as uploading a file. |
| Nonfunctional requirement? | Latency, availability or durability target. |
| Average in-flight work? | Stable arrival rate times mean time in system. |
| Storage for 30 days? | Daily bytes × 30 before overhead. |
| Peak benchmark? | Representative workload at the expected mix and concurrency. |

## 02 API and data design

**Must-know** · Define stable contracts before drawing service boxes.

Name the resource, caller, authorization scope and state transition. Design indexes from reads and constraints from invariants.  
For newest-first pagination, continue after a unique timestamp and ID pair.

```python
def page(ordered, cursor, limit):
    if not 1 <= limit <= 100: raise ValueError("page size")
    out = []
    for row in ordered:
        if cursor is None or (row["ts"], row["id"]) < cursor:
            out.append(row)
            if len(out) == limit: break
    return out
```

**Cost** · O(n) scan and O(limit) space. A matching ordered index can seek before reading the page.  
**Watch for** · Bind the cursor to filters and tenant. Never trust a client-supplied user ID as authorization.

| Interview question | Short answer |
|---|---|
| Why version? | Allow migration across incompatible changes. |
| Why a compound cursor? | Many items can share a timestamp. |
| Idempotency scope? | Caller plus operation plus key. |
| Different body with same key? | Reject inconsistent reuse. |
| Stable ID choice? | Unique across writers and independent of mutable names. |

## 03 Scaling and load balancing

**Must-know** · One machine saturates or a failure should not stop all traffic.

Vertical scaling adds resources to one node. Horizontal scaling adds replicas. Put a load balancer in front and externalize shared state.  
Choose the least busy healthy replica for variable request durations.

```python
def choose(nodes):
    healthy = (n for n in nodes if n["ready"])
    return min(healthy, key=lambda n: n["in_flight"], default=None)
```

**Cost** · O(r) time for r replicas and O(1) workspace.  
**Watch for** · An empty healthy set needs a defined failure response. Stale counts can attract a burst to one server.

| Interview question | Short answer |
|---|---|
| Round robin fits? | Similar workers and costs. |
| Readiness versus liveness? | Can serve now versus still functioning. |
| Sticky sessions risk? | Uneven load and lost local state on failure. |
| Scale on what? | Bottleneck signals such as saturation and queue age. |
| Why no linear speedup? | Coordination and shared bottlenecks. |

## 04 Caching

**Must-know** · Repeated expensive reads tolerate bounded staleness.

Cache-aside reads the cache first, loads the source on a miss, then stores with expiry. Writes update the durable source and invalidate or version keys.  
TTL bounds entry lifetime. LRU selects victims under memory pressure.

```python
def lookup(cache, key, now, ttl, load):
    hit = cache.get(key)
    if hit is not None and hit[0] > now:
        return hit[1]
    value = load(key)
    cache[key] = (now+ttl, value)
    return value
```

**Cost** · Expected O(1) dictionary work per call plus miss cost, O(keys) storage.  
**Watch for** · This sketch leaves expired keys until reuse. Bound capacity, include permissions in keys and guard against concurrent stale refill.

| Interview question | Short answer |
|---|---|
| Stampede? | Many misses refresh one key together. |
| Mitigation? | Coalesce requests and jitter expiry. |
| Negative caching? | Briefly remember confirmed absence. |
| Write-through? | Update cache and backing store on the write path. |
| Hit-rate trap? | A high average may hide costly tail misses. |

## 05 Replication and consistency

**Must-know** · A read replica returns yesterday’s state or a network partition separates writers.

Replication copies data. Synchronous acknowledgment trades latency for stronger guarantees under a specified protocol. Async followers may lag.  
During a partition, CAP concerns linearizable consistency versus availability of every request to a nonfailed node. A stale read can violate read-your-writes.

```python
def read_source(replica_version, required_version):
    return "replica" if replica_version >= required_version else "leader"
```

**Cost** · O(1) choice and space with comparable committed versions for the same stream.  
**Watch for** · Read routing alone does not deliver linearizability. A leader must be authoritative and reachable.

| Interview question | Short answer |
|---|---|
| CAP consistency versus ACID consistency? | Single-copy ordering versus preserved invariants. |
| Eventual consistency? | Replicas converge when updates stop and propagation succeeds. |
| Quorum overlap? | R+W>N ensures read and write sets intersect in a fixed replica set. |
| Is overlap alone sufficient? | No, ordering and conflict handling matter. |
| Partition example? | Reject uncertain stock decrements to prevent overselling. |

## 06 Partitioning and sharding

**Must-know** · One database cannot hold or serve the whole workload.

Partitioning splits rows by key. Sharding puts partitions on separate nodes. Prefer a key that distributes traffic while keeping common operations local.  
Stable hash partitioning spreads identifiers evenly only if workloads are balanced.

```python
from hashlib import sha256
def shard(key, count):
    digest = sha256(key.encode()).digest()
    return int.from_bytes(digest[:8], "big") % count
```

**Cost** · O(L) time and encoding space for key length L, with positive shard count.  
**Watch for** · Changing count remaps many keys. A single hot tenant can dominate even a uniform hash.

| Interview question | Short answer |
|---|---|
| Range partition use? | Ordered scans within ranges. |
| Hash downside? | Range queries can fan out. |
| Hot key response? | Split hot workloads or cache safe reads. |
| Cross-shard cost? | Distributed joins and coordination. |
| Replica versus shard? | A copy versus a distinct subset. |

## 07 Queues and background jobs

**Must-know** · Work is slow, bursty or can be processed asynchronously.

A work queue distributes tasks among workers. Pub-sub delivers events to multiple interested subscriptions. Acknowledge after durable success.  
For database-only effects, apply changes and save the deduplication key in one transaction.

```python
def consume(db, event_id, apply):
    with db:
        added = db.execute("""INSERT INTO inbox(id) VALUES (?)
                            ON CONFLICT(id) DO NOTHING""", (event_id,))
        if added.rowcount:
            apply(db)
```

**Cost** · One indexed insert typically O(log n) time plus work. O(n) persisted IDs before retention cleanup.  
**Watch for** · Assumes a unique ID, transactional connection and no independent commits. External side effects need a separate delivery strategy.

| Interview question | Short answer |
|---|---|
| At least once? | Duplicates are possible. |
| Dead-letter queue? | Isolate repeatedly failing messages. |
| Backpressure? | Slow producers or reject excess work before overload. |
| Ordering? | Often per partition or key. |
| Transactional outbox? | Save business change and outgoing event together, publish later. |

## 08 Reliability and observability

**Must-know** · A dependency slows down and repeated retries amplify load.

Set an overall deadline, shorter attempt timeouts and bounded retries for safe operations. Add randomized backoff and stop calling persistently failing dependencies.  
Use metrics to detect, traces to locate and structured logs to explain.

```python
from random import uniform
def delay(attempt, remaining):
    cap = min(2.0, 0.1 * 2**min(attempt, 8))
    return uniform(0, min(cap, max(remaining, 0)))
```

**Cost** · O(1) time and space for bounded attempts. Exhausted budgets must stop the caller.  
**Watch for** · A timeout may occur after the server commits. Retrying side effects without deduplication can duplicate work.

| Interview question | Short answer |
|---|---|
| SLI versus SLO? | Observed indicator versus target. |
| P99? | 99th percentile, not the average of the slowest 1%. |
| Circuit breaker? | Temporarily reject calls and probe recovery. |
| Useful signals? | Latency, traffic, errors and saturation. |
| Restore confidence? | Practise recovery and measure actual data loss and downtime. |

## 09 URL shortener design

**Must-know** · Design short links with heavy redirect traffic.

POST a validated destination and store code, target, owner and expiry. GET the code through cache then database. Return a redirect with the appropriate caching policy.  
A globally unique counter encoded in Base62 avoids collisions but exposes predictable codes.

```python
ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
def encode(n):
    if n < 0: raise ValueError("nonnegative id")
    chars = []
    while n:
        n, r = divmod(n, 62)
        chars.append(ALPHABET[r])
    return "".join(reversed(chars)) or "0"
```

**Cost** · O(d) word operations and space for d output digits.  
**Watch for** · Short codes are public identifiers. Restrict schemes, handle abuse and enforce unique code creation for random aliases.

| Interview question | Short answer |
|---|---|
| Six fixed characters? | 62⁶ possible strings. |
| Random collision? | Unique constraint plus bounded retries. |
| Mutable destination? | Avoid long-lived permanent redirects. |
| Hot link? | Cache popular redirects and invalidate changes. |
| Analytics? | Asynchronously aggregate without blocking redirects. |

## 10 Rate limiter design

**Must-know** · Protect an endpoint from bursts while preserving fair sustained use.

A token bucket refills at rate r up to capacity b. Each accepted request spends one token. A sliding log instead retains accepted timestamps in a moving interval.  
Use monotonic seconds and an atomic read-modify-write per key.

```python
def allow(tokens, last, now, rate, cap):
    t = min(cap, tokens + max(0, now-last)*rate)
    ok = t >= 1
    return ok, t-int(ok), max(last, now)
```

**Cost** · O(1) time and state per active bucket. Exact sliding logs retain O(accepted events in the window).  
**Watch for** · Per-process buckets multiply the allowed burst across replicas. Expire inactive keys.

| Interview question | Short answer |
|---|---|
| Initial burst? | Up to capacity when full. |
| Fixed-window flaw? | Boundary bursts across consecutive windows. |
| Sliding log operation? | Evict expired timestamps, check count, append accepted time. |
| HTTP rejection? | 429 with useful retry guidance. |
| Store unavailable? | Choose fail-open or fail-closed based on operation risk. |

## 11 Consistent hashing

**Good-to-know** · Adding a node should move only a portion of keys.

Hash nodes and keys onto the same sorted ring. The first node clockwise owns a key. Multiple virtual positions distribute a physical node’s share.  
Precompute stable token hashes and an aligned owner list.

```python
from bisect import bisect_left
def owner(tokens, owners, key_hash):
    if not tokens: raise ValueError("empty ring")
    return owners[bisect_left(tokens, key_hash) % len(tokens)]
```

**Cost** · O(log v) lookup and O(1) extra space on a prebuilt ring of v positions. Ring storage O(v).  
**Watch for** · Members must agree on hash, positions and configuration epoch. Virtual positions do not split one hot key.

| Interview question | Short answer |
|---|---|
| Wrap-around? | First position owns hashes beyond the final token. |
| Node joins? | Takes part of its successor’s range. |
| Replication? | Walk to distinct successor owners. |
| Why virtual nodes? | Better balance and weighting. |
| Migration risk? | Clients disagree during rollout, requiring versioned routing. |

## 12 Chat application design

**Good-to-know** · Design interactive messaging with offline catch-up.

Authenticate connections at gateways. Validate membership, write messages durably, then fan out. Track a per-conversation sequence and each device’s last acknowledgment.  
Deduplicate client retries using a stable client message ID scoped to sender and conversation.

```python
def contiguous_ack(last, received):
    while last+1 in received:
        last += 1
    return last
```

**Cost** · Expected O(k+1) time for k contiguous entries in a set, O(1) extra space.  
**Watch for** · The largest observed sequence can skip holes. Handle retention gaps and revoked membership on reconnect.

| Interview question | Short answer |
|---|---|
| Order guarantee? | Sequence within a conversation, not global time. |
| Presence? | Heartbeats with expiry. |
| Offline clients? | Fetch persisted history after the cursor. |
| Sent versus read? | Durable acceptance versus recipient action. |
| Large group? | Batch fan-out or pull recent messages. |

## 13 News feed design

**Good-to-know** · Many users read a personalized stream with high-follower authors.

Fan-out on write builds inboxes early. Fan-out on read merges posts when requested. Use a hybrid for celebrity accounts.  
Merge descending per-author streams lazily and recheck visibility.

```python
from heapq import merge
from itertools import islice
def feed(streams, k):
    combined = merge(*streams, key=lambda p: (p["time"], p["id"]), reverse=True)
    return list(islice(combined, k))
```

**Cost** · For f sorted sources, O(f+k log(f+1)) time and O(f+k) space for up to k outputs.  
**Watch for** · All sources need the same sort order. Deduplicate posts and enforce deletes or privacy changes at read time.

| Interview question | Short answer |
|---|---|
| Write fan-out downside? | Large write amplification. |
| Read fan-out downside? | Expensive merges at request time. |
| Cursor? | Last stable ranking key plus tie-breaker. |
| Chronological versus ranked? | Time ordering versus model score and freshness. |
| Celebrity workaround? | Merge high-fan-out sources at read time. |

## 14 Notification service design

**Good-to-know** · Send email, push or SMS safely despite retries and changing preferences.

Accept a notification request, persist an outbox event, route to channel queues and track attempts. Recheck consent and suppression rules before dispatch.  
Scope an idempotency key to one logical delivery.

```python
def deliveries(event_id, user_id, channels, enabled):
    for channel in set(channels):
        if channel in enabled:
            yield event_id, user_id, channel
```

**Cost** · Expected O(c) time and O(c) space for c channel entries with set membership.  
**Watch for** · A local key cannot prove delivery when the provider times out after acceptance. Reconcile provider IDs.

| Interview question | Short answer |
|---|---|
| User opts out while queued? | Recheck before sending. |
| Permanent failure? | Suppress invalid destination or send to review. |
| Transient failure? | Retry with bounded jitter. |
| Priority? | Separate urgent and bulk queues. |
| Measure success? | Delivery latency, bounce rate, duplicates and opt-outs. |

## 15 File storage design

**Good-to-know** · Store large objects with resumable upload and access control.

Keep ownership and version metadata in a database. Send file bytes directly to object storage via short-lived scoped access. Finalize after verifying parts.  
Stream chunks to avoid loading a whole object into application memory.

```python
from hashlib import sha256
def digest(stream):
    h = sha256()
    while block := stream.read(1024*1024):
        h.update(block)
    return h.hexdigest()
```

**Cost** · O(bytes) time and O(chunk size) memory.  
**Watch for** · A digest checks content against a trusted expected value. It does not authorize access. Clean up abandoned upload parts.

| Interview question | Short answer |
|---|---|
| Why multipart? | Retry only failed parts. |
| Prevent overwrites? | Version IDs or conditional writes. |
| Downloads at scale? | CDN with access checks and expiry. |
| Delete semantics? | Mark deleted and coordinate object cleanup and versions. |
| Durability check? | Restore known versions and compare checksums. |

## 16 Bloom filters

**Optional** · A cheap membership precheck can save expensive reads.

Set k bit positions per inserted item. Any zero proves absence under consistent insertion. All ones indicate possible membership.  
The example accepts a bytearray and precomputed uniform position hashes.

```python
def maybe(bits, hashes):
    for h in hashes:
        byte, bit = divmod(h % (8*len(bits)), 8)
        if not bits[byte] & (1 << bit): return False
    return True
```

**Cost** · O(k) time for k hashes, O(1) workspace plus an m-bit array.  
**Watch for** · Require nonempty storage and hash family. Do not clear shared bits on ordinary deletion.

| Interview question | Short answer |
|---|---|
| False positive? | Other keys set every queried bit. |
| False negative? | None for correctly inserted, retained items with identical hashing. |
| Filter fills up? | False positives rise. |
| Deletion option? | Counting Bloom filter with careful counters. |
| Good use? | Avoid expensive negative storage lookups. |
