# 04 · Operating systems and networks

[Outline](OUTLINE.md) · 13 topics · 65 interview questions

**Trace first.** For OS questions draw a timeline or resource graph. For networks draw the path from a URL to response bytes. The Python fragments model one step each. They do not simulate an entire kernel or network.

[01 Processes and threads](#01-processes-and-threads) · [02 CPU scheduling](#02-cpu-scheduling) · [03 Synchronization](#03-synchronization) · [04 Deadlocks](#04-deadlocks) · [05 Memory management](#05-memory-management) · [06 TCP/IP and OSI](#06-tcpip-and-osi) · [07 TCP versus UDP](#07-tcp-versus-udp) · [08 DNS and the URL journey](#08-dns-and-the-url-journey) · [09 HTTP and HTTPS](#09-http-and-https) · [10 Page replacement](#10-page-replacement) · [11 Network addressing](#11-network-addressing) · [12 Real-time communication](#12-real-time-communication) · [13 Transport performance](#13-transport-performance)

**Reference links** · [OS concepts](https://pages.cs.wisc.edu/~remzi/OSTEP/) · [Threading](https://docs.python.org/3/library/threading.html) · [TLS](https://www.rfc-editor.org/rfc/rfc8446) · [HTTP](https://www.rfc-editor.org/rfc/rfc9110) · [TCP](https://www.rfc-editor.org/rfc/rfc9293) · [QUIC](https://www.rfc-editor.org/rfc/rfc9000)

## 01 Processes and threads

**Must-know** · Work waits on input or burns CPU. Choose the right execution boundary.

Processes normally have separate address spaces. Threads share process memory but have their own stacks and execution state.  
A blocked thread waits for an event. A ready thread can run when scheduled. A context switch saves and restores execution state.

```python
from concurrent.futures import ThreadPoolExecutor
def fetch_many(fetch, keys):
    with ThreadPoolExecutor(max_workers=4) as pool:
        return list(pool.map(fetch, keys))
```

**Cost** · O(n) scheduling overhead plus work, O(n) submitted tasks and results. Wall time depends on contention.  
**Watch for** · Bound in-flight work for huge inputs. A GIL does not make multi-step updates atomic.

| Interview question | Short answer |
|---|---|
| Concurrency versus parallelism? | Overlapping progress versus simultaneous execution. |
| Typical GIL-enabled CPython for CPU work? | Consider processes or native code releasing the GIL. |
| IPC examples? | Pipes, queues, sockets and shared memory. |
| Thread risk? | Races on shared mutable state. |
| Why processes cost more? | Startup, separate memory and data transfer. |

## 02 CPU scheduling

**Must-know** · Given bursts, arrival times, priorities or a time quantum.

FCFS follows arrival order. SJF picks the shortest ready burst. Round Robin rotates a time slice. Priority selects by rank.  
Turnaround = completion − arrival. Waiting = turnaround − CPU time for one CPU burst without I/O. Response = first run − arrival.

```python
from collections import deque
def round_robin(bursts, quantum):
    if quantum <= 0: raise ValueError("quantum")
    q = deque(enumerate(bursts))
    now, done = 0, {}
    while q:
        i, left = q.popleft()
        used = min(left, quantum)
        now += used
        if left > used: q.append((i, left-used))
        else: done[i] = now
    return done
```

**Cost** · O(n + number of slices) time, O(n) space for positive bursts arriving together.  
**Watch for** · New arrivals must enter the ready queue at the correct time. This model ignores switching costs.

| Interview question | Short answer |
|---|---|
| Convoy effect? | Short jobs wait behind a long one. |
| Preemptive SJF? | Shortest remaining time first. |
| Tiny quantum? | Responsive but more switching overhead. |
| Very large quantum? | Approaches FCFS. |
| Priority starvation remedy? | Increase waiting jobs’ priority through aging. |

## 03 Synchronization

**Must-know** · Concurrent readers and writers can interleave a check and its update.

A lock protects a critical section. A semaphore counts permits. A condition allows waiting for a predicate while releasing its lock.  
For producer–consumer workloads, a bounded queue coordinates storage and backpressure.

```python
from queue import Queue
jobs = Queue(maxsize=32)
def consume(handle):
    while True:
        job = jobs.get()
        try:
            if job is None: return
            handle(job)
        finally:
            jobs.task_done()
```

**Cost** · O(1) queue operations excluding waiting and handler time. O(capacity) queued references.  
**Watch for** · Send one sentinel per consumer. Plan for handler failures so workers cannot silently disappear while producers block.

| Interview question | Short answer |
|---|---|
| Race example? | Two workers read the same old counter then overwrite one increment. |
| Mutex versus semaphore? | Exclusive access versus limited capacity. |
| Why wait in a loop? | The condition may no longer hold after waking. |
| What does queue join wait for? | All enqueued tasks marked done. |
| Thread starvation? | A runnable thread repeatedly loses access. |

## 04 Deadlocks

**Must-know** · Each participant waits for another resource and nobody progresses.

Four necessary conditions are mutual exclusion, hold and wait, no forced release and circular wait. Break one to prevent deadlock.  
Order all resource acquisitions consistently. Banker’s avoidance instead checks whether a safe completion sequence remains.

```python
from contextlib import ExitStack
def update(ids, locks, action):
    with ExitStack() as stack:
        for key in sorted(set(ids)):
            stack.enter_context(locks[key])
        return action()
```

**Cost** · O(k log k) ordering time and O(k) space plus blocking and work.  
**Watch for** · Every code path must follow the same global order. Avoid callbacks acquiring unknown locks.

| Interview question | Short answer |
|---|---|
| Unsafe state? | Completion cannot be guaranteed under maximum demands. |
| Already deadlocked? | Unsafe alone does not prove it. |
| Banker’s need? | Maximum claim minus current allocation. |
| Detection method? | A wait-for cycle for single-instance resources. |
| Livelock? | Participants keep acting without progress. |

## 05 Memory management

**Must-know** · Explain why a valid address can still incur disk I/O.

Virtual pages map to physical frames. The TLB caches recent translations. A page fault asks the OS to resolve a missing or prohibited mapping.  
Stacks track calls, while dynamic allocations generally use a managed heap. Both can use virtual pages.

```python
def translate(virtual, page_size, frames):
    page, offset = divmod(virtual, page_size)
    frame = frames.get(page)
    return None if frame is None else frame*page_size + offset
```

**Cost** · Expected O(1) dictionary lookup and O(1) extra space in this model.  
**Watch for** · A TLB miss may need only a page table walk. A page fault may be satisfied without disk I/O.

| Interview question | Short answer |
|---|---|
| Page versus frame? | Virtual versus physical fixed-sized unit. |
| Internal fragmentation? | Unused bytes inside allocated units. |
| External fragmentation? | Free space split into unusable holes. |
| Why paging? | Physical frames need not be contiguous. |
| Protection fault? | Requested access violates permissions. |

## 06 TCP/IP and OSI

**Must-know** · Trace data across browser, transport, routers and a local link.

OSI layers bottom-up are physical, data link, network, transport, session, presentation and application. TCP/IP groups the upper functions into application, above transport, internet and link.  
An IP identifies a network destination, a port selects an endpoint and a socket is the OS communication interface.

```python
def flow_key(proto, src, sport, dst, dport):
    return proto, src, sport, dst, dport
```

**Cost** · O(1) time and space for fixed-size fields.  
**Watch for** · Link addresses may change at each hop. NAT can rewrite addresses or ports.

| Interview question | Short answer |
|---|---|
| Router layer? | Primarily network. |
| Switch layer? | Ordinary Ethernet switching uses link-layer addresses. |
| Encapsulation? | Wrap payload with layer-specific control information. |
| TCP connection identity? | Source and destination address and port within TCP. |
| Is TLS a port? | No, it is a protocol. |

## 07 TCP versus UDP

**Must-know** · Choose a reliable ordered byte stream or discrete datagrams.

TCP connects with SYN, SYN-ACK, ACK and handles ordering, retransmission and flow control. UDP preserves datagram boundaries without delivery or ordering guarantees.  
TCP needs framing. This loop reads an agreed number of bytes from a connected socket.

```python
def read_exact(sock, n):
    if not 0 <= n <= 65536: raise ValueError("size")
    buf = bytearray()
    while len(buf) < n:
        part = sock.recv(n-len(buf))
        if not part: raise EOFError("truncated")
        buf.extend(part)
    return bytes(buf)
```

**Cost** · O(n) copying time and space plus network waits.  
**Watch for** · One send may require several reads. Use deadlines. TCP delivery does not prove application processing.

| Interview question | Short answer |
|---|---|
| UDP use? | Real-time data tolerant of loss or protocols adding their own reliability. |
| Why sequence numbers? | Reconstruct order and suppress duplicates. |
| Flow control? | Protect receiver buffers. |
| Congestion control? | Avoid overwhelming the network. |
| TCP close? | FIN closes one direction, RST aborts. |

## 08 DNS and the URL journey

**Must-know** · Walk through a URL from Enter to rendered content.

Parse scheme, hostname, port, path and query. Check applicable caches and reusable connections. DNS may traverse resolver, root, TLD and authoritative servers.  
Establish transport and TLS as needed, send HTTP, process redirects and responses, then parse HTML, build layout and paint.

```python
from urllib.parse import urlsplit
u = urlsplit("https://example.org/items?page=2#reviews")
host = u.hostname
target = (u.path or "/") + ("?"+u.query if u.query else "")
```

**Cost** · O(L) parsing time and space for URL length L. Network stages are separate.  
**Watch for** · The fragment stays client-side. Parsing does not validate whether a destination should be contacted.

| Interview question | Short answer |
|---|---|
| A versus AAAA? | IPv4 versus IPv6 address records. |
| CNAME? | Alias to another name. |
| TTL? | How long a DNS result may be cached. |
| Origin? | Scheme, host and port. |
| Why no DNS lookup on some loads? | Cached records or connection reuse. |

## 09 HTTP and HTTPS

**Must-know** · Debug status codes, request headers, cookies or transport privacy.

HTTP carries method, target, headers and optional body. HTTPS protects HTTP using TLS. The client validates the certificate chain and hostname and establishes traffic keys.  
For conditional reads, the server can return 304 when a cached representation is still valid.

```python
def request_headers(etag=None):
    h = {"Accept": "application/json"}
    if etag is not None: h["If-None-Match"] = etag
    return h
```

**Cost** · O(1) dictionary entries and references. Serialization depends on header length.  
**Watch for** · HTTPS protects transport. Application authorization and safe handling of stored data remain necessary.

| Interview question | Short answer |
|---|---|
| 401 versus 403? | Missing or invalid authentication versus refusal of access. |
| 301 versus 307? | Permanent redirect versus temporary redirect preserving method and body. |
| Cookie versus session? | Cookie is client-carried data, often a key to server state. |
| HttpOnly? | Restricts script access to that cookie. |
| Idempotent example? | Repeating a PUT intends the same final state. |

## 10 Page replacement

**Good-to-know** · Compute frame contents or misses for a reference string.

FIFO evicts the oldest arrival. LRU evicts the least recently used. Optimal evicts the page whose next use is farthest away.  
An ordered map tracks LRU by refreshing every hit.

```python
from collections import OrderedDict
def misses(refs, capacity):
    if capacity < 1: raise ValueError("capacity")
    cache, faults = OrderedDict(), 0
    for page in refs:
        if page in cache: cache.move_to_end(page)
        else:
            faults += 1
            if len(cache) == capacity: cache.popitem(last=False)
            cache[page] = True
    return faults
```

**Cost** · Expected O(n) time and O(capacity) space.  
**Watch for** · A hit changes LRU recency but leaves FIFO insertion time unchanged.

| Interview question | Short answer |
|---|---|
| Belady’s anomaly? | More frames can increase FIFO faults. |
| Does exact LRU have it? | No, it has the stack inclusion property. |
| Why Optimal is theoretical? | Requires future references. |
| Thrashing? | Too many faults leave little useful computation. |
| Working set? | Pages actively used in a recent window. |

## 11 Network addressing

**Good-to-know** · Find whether two addresses share a subnet or explain private addressing.

A CIDR prefix fixes network bits. Routing chooses the most specific matching prefix. NAT translates endpoints, while an application proxy handles requests for another party.  
Use address arithmetic rather than string prefixes.

```python
from ipaddress import ip_address, ip_network
net = ip_network("192.0.2.0/26")
inside = ip_address("192.0.2.42") in net
size = net.num_addresses
```

**Cost** · O(1) time and space for fixed-width IPv4 or IPv6 values.  
**Watch for** · A /26 contains 64 addresses. The common subtraction of two usable host addresses has exceptions such as /31 links.

| Interview question | Short answer |
|---|---|
| IPv4 width? | 32 bits. |
| IPv6 width? | 128 bits. |
| Gateway? | Next hop used to reach other networks. |
| Reverse proxy? | Receives traffic on behalf of backend servers. |
| Is NAT an authorization policy? | No. |

## 12 Real-time communication

**Good-to-know** · Decide how a client should learn about changes.

Polling asks periodically. Long polling holds a request until data or timeout. SSE sends an HTTP event stream to the client. WebSockets allow bidirectional messages.  
Resume a stream from a durable event cursor where supported.

```python
def resume(events, last_id):
    for seq, body in events:
        if seq > last_id:
            yield seq, body
```

**Cost** · O(n) scan time and O(1) iterator space over ordered events.  
**Watch for** · Reconnects can duplicate events. Enforce bounded queues and handle expired cursors.

| Interview question | Short answer |
|---|---|
| Simple infrequent refresh? | Polling. |
| Live progress display? | SSE is often enough. |
| Interactive chat? | WebSocket when both sides need low-latency messages. |
| Heartbeat purpose? | Detect dead or idle connections. |
| Slow subscriber? | Bound buffering, coalesce updates or force resynchronization. |

## 13 Transport performance

**Good-to-know** · Diagnose latency when bandwidth seems adequate.

HTTP/1.1 can reuse TCP connections. HTTP/2 multiplexes streams over TCP. HTTP/3 uses QUIC over UDP with reliable streams and integrated TLS.  
Connection reuse saves setup. Round trips and bandwidth both contribute to visible delay.

```python
def network_floor(rtt_s, rounds, size_bytes, bits_per_s):
    return rounds*rtt_s + 8*size_bytes/bits_per_s
```

**Cost** · O(1) time and space for a simplified serial estimate.  
**Watch for** · This omits queuing, slow start, loss, CPU, caching and overlap. It is not a timing prediction.

| Interview question | Short answer |
|---|---|
| RTT? | Time for a round trip. |
| Bandwidth-delay product? | Rate multiplied by RTT, the in-flight data needed to fill the link. |
| TCP head-of-line blocking? | Missing bytes delay later stream delivery. |
| QUIC difference? | Loss on one stream need not stall unrelated stream delivery. |
| Why can HTTP/3 still slow down? | Streams still share congestion and network capacity. |
