# 07 · AI engineering

[Outline](OUTLINE.md) · 17 topics · 85 interview questions

**Debug in stages** · First ask whether the necessary source exists, then whether retrieval returned it, whether the prompt retained it, whether generation used it, and whether the grade captured the actual requirement. Python examples model local steps and provider-neutral interfaces. Numerical examples illustrate calculations rather than current API prices.

[01 LLM APIs](#01-llm-apis) · [02 Tokens and context windows](#02-tokens-and-context-windows) · [03 Prompting](#03-prompting) · [04 Embeddings](#04-embeddings) · [05 Chunking](#05-chunking) · [06 Lexical retrieval](#06-lexical-retrieval) · [07 Vector search](#07-vector-search) · [08 RAG](#08-rag) · [09 Retrieval evaluation](#09-retrieval-evaluation) · [10 Answer evaluation](#10-answer-evaluation) · [11 Cost and latency](#11-cost-and-latency) · [12 AI safety](#12-ai-safety) · [13 Approximate nearest-neighbor search](#13-approximate-nearest-neighbor-search) · [14 Hybrid search and reranking](#14-hybrid-search-and-reranking) · [15 Caching and routing](#15-caching-and-routing) · [16 RAG versus fine-tuning](#16-rag-versus-fine-tuning) · [17 Tool calling and agents](#17-tool-calling-and-agents)

**Reference links** · [Transformers](https://arxiv.org/abs/1706.03762) · [RAG](https://arxiv.org/abs/2005.11401) · [BM25](https://www.elastic.co/guide/en/elasticsearch/reference/current/index-modules-similarity.html) · [Vector indexes](https://github.com/facebookresearch/faiss/wiki/Faiss-indexes) · [OWASP prompt injection](https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html) · [Retrieval metrics](https://www.sbert.net/docs/package_reference/sentence_transformer/evaluation.html)

## 01 LLM APIs

**Must-know** · Turn a model request into a dependable application result.

An LLM predicts tokens conditioned on context. A transformer uses attention to mix information across relevant positions. Inference runs trained weights. The API adds authentication, limits and response metadata.  
Adapt vendor-specific fields at one boundary. This example validates a normalized response.

```python
def accept(result):
    if result.get("finish") != "complete":
        raise ValueError("incomplete generation")
    text = result.get("text")
    if not isinstance(text, str) or not text.strip():
        raise ValueError("missing text")
    return text.strip()
```

**Cost** · O(L) validation time and up to O(L) space for L characters. Inference latency is separate.  
**Watch for** · HTTP success alone allows missing, blocked or truncated output. Avoid unconditional retries and keep keys server-side.

| Interview question | Short answer |
|---|---|
| Why normalize provider fields? | Keep business logic independent of SDK response shapes. |
| 429 handling? | Respect retry guidance and total deadline. |
| Timeout retry risk? | The original generation may be billed or completed. |
| Streaming benefit? | Earlier visible output before final completion. |
| What log? | Model version, request ID, status, timings and permitted usage metadata. |

## 02 Tokens and context windows

**Must-know** · A prompt exceeds capacity or earlier instructions disappear.

Tokens are model-specific units and may split words, punctuation or code. Allocate instructions, messages, evidence, tool schemas and output reserve against the applicable model limits.  
Select whole ranked chunks while tracking capacity.

```python
def pack(items, available):
    chosen = []
    for text, tokens in items:
        if 0 <= tokens <= available:
            chosen.append(text)
            available -= tokens
    return chosen
```

**Cost** · O(n) time and O(n) references for precomputed lengths.  
**Watch for** · Account for separators and message framing. A token count based on characters alone is approximate. Enforce separate output limits as well.

| Interview question | Short answer |
|---|---|
| Tokenizer shared by all models? | No. |
| Longer context always better? | Distracting evidence can reduce accuracy. |
| Truncate where? | Remove low-value material before essential instructions. |
| Thinking tokens? | Provider-specific reasoning usage with model-dependent billing and limits. |
| When count exactly? | Near hard limits or when reporting measured usage. |

## 03 Prompting

**Must-know** · The output is inconsistent, ignores constraints or uses the wrong format.

Specify task, permitted evidence, output shape and behavior when information is missing. Few-shot examples demonstrate tricky boundaries.  
Separate trusted instructions from input data and validate the response independently.

```python
import json
def prompt(question, passages):
    return {
        "instruction": "Answer from evidence only. If unsupported, say unknown. Cite IDs.",
        "data": json.dumps({"question": question, "evidence": passages},
                           ensure_ascii=False),
    }
```

**Cost** · O(total serialized characters) time and space.  
**Watch for** · Clear delimiters help parsing but cannot enforce security. A syntactically valid object can contain invented claims.

| Interview question | Short answer |
|---|---|
| Zero-shot? | Instructions without worked examples. |
| Temperature? | Scales logits before sampling when supported. |
| Top-p? | Sample within a high-probability nucleus reaching the threshold. |
| Top-k sampling? | Limit candidate next tokens, distinct from retrieval k. |
| Why version prompts? | Attribute regressions to an identifiable change. |

## 04 Embeddings

**Must-know** · Different words describe similar ideas or documents need semantic ranking.

An embedding maps an input into a numeric vector. Cosine similarity measures direction. A dot product also depends on magnitude unless vectors are normalized.  
Compare vectors created by compatible models and preprocessing.

```python
from math import sqrt
def cosine(a, b):
    if len(a) != len(b): raise ValueError("dimensions")
    norm = sqrt(sum(x*x for x in a))*sqrt(sum(y*y for y in b))
    if norm == 0: raise ValueError("zero vector")
    return sum(x*y for x, y in zip(a, b))/norm
```

**Cost** · O(d) time, O(1) extra space for finite d-dimensional vectors.  
**Watch for** · Equal dimensions do not imply compatible spaces. Re-embed or migrate the index when switching encoders.

| Interview question | Short answer |
|---|---|
| Cosine range? | −1 to 1 for nonzero real vectors. |
| Unit vectors? | Dot product equals cosine. |
| Distance versus similarity? | Smaller distance is better, larger similarity is better. |
| Sparse versus dense? | Vocabulary features versus compact learned coordinates. |
| Why miss product codes? | Semantic relatedness need not preserve exact identifiers. |

## 05 Chunking

**Must-know** · Documents exceed embedding limits or one result mixes many subjects.

Choose chunk boundaries that preserve an answerable fact with its qualifications. Fixed windows are simple. Structure-aware splitting respects headings or paragraphs.  
Overlap helps boundary cases but repeats tokens. Track source ID, version and offsets.

```python
def chunks(tokens, size, overlap):
    if not 0 <= overlap < size: raise ValueError("window")
    for start in range(0, len(tokens), size-overlap):
        yield start, tokens[start:start+size]
        if start+size >= len(tokens): break
```

**Cost** · O(total emitted tokens) time and O(size) working space for one list slice at a time.  
**Watch for** · High overlap can multiply storage and crowd out diverse results. Do not split access-controlled sections into the same chunk.

| Interview question | Short answer |
|---|---|
| Too small? | Loses surrounding meaning. |
| Too large? | Adds noise and token cost. |
| How choose size? | Compare evidence recall, cost and answer quality on representative queries. |
| Metadata purpose? | Access checks, filtering, citations and updates. |
| Table handling? | Keep headers and units with row groups. |

## 06 Lexical retrieval

**Must-know** · A query depends on exact terms, names, IDs or unusual vocabulary.

TF counts occurrences. IDF favors rare terms. TF-IDF combines the two. BM25 saturates repeated matches and adjusts for document length.  
One common positive-IDF variant below scores a single query term. Sum contributions over query terms.

```python
from math import log1p
def bm25_term(tf, df, n, length, avg_length, k1=1.2, b=0.75):
    idf = log1p((n-df+0.5)/(df+0.5))
    scale = k1*(1-b+b*length/avg_length)
    return idf * tf*(k1+1)/(tf+scale)
```

**Cost** · O(1) per term-document pair given statistics. Inverted indexes visit postings rather than every pair.  
**Watch for** · Assume positive average length and valid counts. Libraries differ in IDF, tokenization and defaults. Absolute scores do not transfer reliably.

| Interview question | Short answer |
|---|---|
| df versus tf? | Documents containing a term versus occurrences in one document. |
| k1 effect? | Controls term-frequency saturation. |
| b=0? | Disables length normalization. |
| Inverted index? | Term to matching document IDs and statistics. |
| Weakness? | Synonyms and unfamiliar transliteration can have little overlap. |

## 07 Vector search

**Must-know** · Find the nearest k passages from a vector collection.

Exact search scores eligible vectors then selects the best. A bounded heap avoids sorting the entire ranking.  
Use unit-normalized query and document vectors with consistent dimensions. The example filters by a trusted scope first.

```python
from heapq import nlargest
def search(query, docs, scope, k):
    def scores():
        for key, tenant, vec in docs:
            if tenant == scope:
                score = sum(x*y for x, y in zip(query, vec, strict=True))
                yield score, key
    return nlargest(k, scores())
```

**Cost** · O(N + m·d + m log(k+1)) time for N rows and m eligible vectors, O(k) space for k ≥ 1.  
**Watch for** · Use stable comparable IDs for ties. Match the similarity metric to the index. Filtering after a global top-k can leave too few authorized results.

| Interview question | Short answer |
|---|---|
| Exact baseline use? | Measure approximate search recall. |
| Why normalize once? | Avoid repeated norm calculations. |
| Vector DB purpose? | Indexing, persistence, metadata and search at scale. |
| Threshold choice? | Tune on relevant held-out development data. |
| Memory estimate? | N × d × bytes per coordinate plus index overhead. |

## 08 RAG

**Must-know** · Need answers grounded in changing or private documents.

Index versioned chunks offline. At request time retrieve authorized evidence, rerank, pack, generate and check supporting sources. Keep the original user wording for generation.  
A missing index is an operational error. A valid index can return no supporting results.

```python
def answer(question, scope, retrieve, generate):
    evidence = retrieve(question, scope, k=3)
    if not evidence:
        return {"answer": "Insufficient evidence", "sources": []}
    return generate(question, evidence)
```

**Cost** · Retrieval plus generation time, O(context length) prompt assembly and storage in a typical implementation.  
**Watch for** · A retrieved passage may be irrelevant. Validate that citations belong to the selected evidence and actually support the claim.

| Interview question | Short answer |
|---|---|
| Why RAG? | Update facts without retraining and expose evidence. |
| What is grounding? | Connecting generated claims to supplied evidence. |
| Zero-hit risk? | An in-scope paraphrase can still miss. |
| Citation ID enough? | No, inspect whether the cited text entails the claim. |
| Failure isolation? | Inspect retrieval first, then generate with known-good context. |

## 09 Retrieval evaluation

**Must-know** · A retriever finds one relevant fact but misses a second required document.

For distinct ranked IDs, precision@k counts relevant hits per k slots. Recall@k divides by all relevant IDs. Reciprocal rank rewards the first hit.  
For [A,X,B] with relevant {A,B}, at k=2 precision and recall are 1/2, reciprocal rank is 1 and complete coverage is false.

```python
def metrics(ranked, relevant, k):
    if k < 1 or not relevant: raise ValueError("separate no-evidence cases")
    top = ranked[:k]
    hits = len(set(top) & relevant)
    rr = next((1/i for i, doc in enumerate(top, 1) if doc in relevant), 0)
    return hits/k, hits/len(relevant), rr, hits == len(relevant)
```

**Cost** · Expected O(k) time and space assuming a relevant-ID set and deduplicated input.  
**Watch for** · This uses a fixed precision denominator k even for short lists, and RR truncated at k. State conventions before comparing results.

| Interview question | Short answer |
|---|---|
| MRR@k? | Mean truncated reciprocal rank across queries. |
| Can MRR hide missing facts? | Yes, it only considers the first hit. |
| No required evidence? | Track separately with abstention or false-positive measures. |
| Complete coverage? | Every required ID is in the selected set. |
| Why vary k? | More recall may cost more tokens and add distractors. |

## 10 Answer evaluation

**Must-know** · Retrieved facts are correct but the final reply omits an action or invents a promise.

Freeze per-question required facts, disallowed claims and fallback behavior. Score correctness, grounding and usefulness separately. Blind reviewers to variant when practical.  
Compare matched questions. A tie in total score can conceal different failures.

```python
def changes(before, after):
    if before.keys() != after.keys(): raise ValueError("different questions")
    lost = [q for q in before if before[q] and not after[q]]
    won = [q for q in before if not before[q] and after[q]]
    return lost, won
```

**Cost** · Expected O(q) time and O(q) space for q Boolean grades.  
**Watch for** · Known prompts used to tune mappings become development data. Freeze a fresh unseen set before final scoring.

| Interview question | Short answer |
|---|---|
| Hallucination example? | Claiming a refund was issued without an action record. |
| Why test abstention? | Unanswerable cases need safe behavior. |
| Judge model risk? | Bias and inconsistency, calibrate against human review. |
| One run enough? | Insufficient to characterize stochastic variability. |
| Equal 14/15 means? | Equal observed counts on that set, no guarantee of equal population performance. |

## 11 Cost and latency

**Must-know** · Prompt becomes shorter but projected cost or response time changes less than expected.

Separate input, billable output, cached tokens and any separately priced items. Use provider metadata with a dated model rate and count each billable category once.  
Measure total elapsed time around retrieval through validation, then instrument inner stages separately.

```python
from time import perf_counter
def cost(tokens_in, tokens_out, rate_in, rate_out):
    return (tokens_in*rate_in + tokens_out*rate_out)/1_000_000

def timed(call):
    start = perf_counter()
    result = call()
    return result, perf_counter()-start
```

**Cost** · O(1) arithmetic and timing overhead plus call work. Rates are currency per million tokens.  
**Watch for** · Example only. At 1 and 5 per million, 1,000 in + 100 out costs 0.0015. Halving input saves one third overall. Shorter input alone cannot guarantee speed.

| Interview question | Short answer |
|---|---|
| Mean versus median? | Mean responds more strongly to outliers. |
| P95 nearest rank? | Sorted observation ceil(0.95n), counting from one. |
| TTFT? | Time to first token, distinct from completion. |
| Fair comparison? | Interleave repeated paired runs with the same model, settings and questions. |
| Relative reduction? | 100 × (old−new)/old when old is positive. |

## 12 AI safety

**Must-know** · Users or retrieved content can influence a sensitive answer or tool call.

Treat both as untrusted input. Authenticate and authorize before fetching evidence. Give models only the minimum data and capabilities needed.  
Independently check outputs and require confirmation for consequential actions. Here is a narrow citation check.

```python
def cited_subset(reply, allowed_ids):
    refs = reply.get("sources")
    return (isinstance(refs, list) and bool(refs)
            and all(isinstance(x, str) and x in allowed_ids for x in refs))
```

**Cost** · Expected O(r) membership checks and O(1) extra space for a set of allowed IDs.  
**Watch for** · This checks identifiers only. It cannot establish factual correctness or detect every prompt injection. Handle abstentions separately.

| Interview question | Short answer |
|---|---|
| Indirect injection? | Untrusted instructions in retrieved material. |
| Can a system prompt enforce permissions? | No, enforce them in application code. |
| How prevent leakage? | Filter by authenticated scope and minimize context. |
| Safe logs? | Record identifiers and outcomes without raw secrets or private prompts. |
| High-risk uncertainty? | Abstain or escalate to a qualified reviewer. |

## 13 Approximate nearest-neighbor search

**Good-to-know** · An exact scan is too slow at the target corpus size.

Approximate nearest-neighbor methods trade perfect recall for search efficiency. HNSW traverses a layered proximity graph. IVF probes selected clusters.  
Measure agreement with exact neighbors on identical filtered data before choosing search parameters.

```python
def ann_recall(exact, approx, k):
    truth = set(exact[:k])
    if k < 1 or not truth: raise ValueError("empty baseline")
    return len(truth.intersection(approx[:k])) / len(truth)
```

**Cost** · Expected O(k) comparison time and space. ANN query cost depends on index, data and tuning.  
**Watch for** · Agreement with vector neighbors measures index fidelity. Domain relevance requires separate labels.

| Interview question | Short answer |
|---|---|
| HNSW search breadth? | Higher efSearch generally improves recall at a latency cost. |
| IVF nprobe? | Number of lists searched. |
| Compression trade-off? | Lower memory with possible distance distortion. |
| When exact? | Small collections or a correctness baseline. |
| Useful comparison? | Recall versus P95 latency at fixed data size, load and memory. |

## 14 Hybrid search and reranking

**Good-to-know** · Exact product names and loose paraphrases both matter.

Retrieve candidates with lexical and dense methods. Fuse ranks when raw score scales disagree. Rerank a bounded candidate set with a more expensive relevance model.  
Reciprocal rank fusion adds a decreasing contribution for each list position.

```python
def fuse(lists, c=60):
    score = {}
    for ids in lists:
        for rank, doc in enumerate(ids, 1):
            score[doc] = score.get(doc, 0)+1/(c+rank)
    return sorted(score, key=lambda d: (-score[d], d))
```

**Cost** · Expected O(T+u log u) time and O(u) space for T ranked entries and u distinct IDs.  
**Watch for** · Deduplicate within each input list. A reranker cannot recover a document absent from every candidate pool.

| Interview question | Short answer |
|---|---|
| Why hybrid? | Complement lexical precision with semantic matching. |
| Why not average raw scores? | Different scales and distributions. |
| Cross-encoder? | Jointly scores query and passage. |
| Where expensive? | Per-pair inference across candidates. |
| How evaluate? | Compare lexical, dense, fused and reranked variants on the same questions. |

## 15 Caching and routing

**Good-to-know** · Repeated requests or model choices have very different costs.

Separate embedding caches, retrieval caches and final answer caches. Each depends on different inputs. Route by measured task quality, risk and budget.  
For sensitive or user-specific requests, bypass shared final-answer caches unless isolation is explicit.

```python
def cache_key(scope, policy, corpus, prompt, model, settings, question):
    return (scope, policy, corpus, prompt, model, settings, question)
```

**Cost** · O(1) tuple construction for fixed fields. Hashing fresh text depends on total length. Cache space grows with retained entries.  
**Watch for** · Include authorization version, relevant history, language and generation settings. Expire sensitive data and avoid storing raw private questions unnecessarily.

| Interview question | Short answer |
|---|---|
| Why version the KB? | Old facts must stop serving after updates. |
| Semantic cache danger? | Similar wording may involve different people or quantities. |
| When route small? | Validated routine tasks with acceptable accuracy. |
| Fallback trigger? | Defined transient failure or quality boundary. |
| When never silently fall back? | If policy, privacy or capability requirements change. |

## 16 RAG versus fine-tuning

**Good-to-know** · Asked whether to change prompts, retrieve new facts or train weights.

Use prompting to clarify instructions. Retrieval supplies changing, attributable knowledge. Fine-tuning can improve stable behaviors when enough representative examples exist.  
A combined solution can use tuned behavior and retrieved facts. Diagnose the failing stage first.

```python
def next_experiment(needs_fresh_facts, stable_errors, labeled_examples):
    if needs_fresh_facts: return "evaluate retrieval"
    if stable_errors and labeled_examples: return "compare tuning to a prompt baseline"
    return "review instructions and examples"
```

**Cost** · O(1) decision example. Training and inference costs depend on the model and dataset.  
**Watch for** · Do not treat training as a guaranteed factual database or a solution to missing access controls.

| Interview question | Short answer |
|---|---|
| Changing price list? | Retrieve authoritative data. |
| Consistent classification style? | Compare few-shot and supervised tuning. |
| Why start with a prompt? | Cheap, reversible baseline. |
| How avoid leakage? | Separate related examples and freeze evaluation sets. |
| Success measure? | Task quality, robustness, cost and latency together. |

## 17 Tool calling and agents

**Good-to-know** · A request needs live data or multiple actions rather than a text answer.

A tool call proposes structured arguments. The application validates, authorizes and executes. A workflow fixes steps, while an agent can choose the next step within a bounded loop.  
Expose only a small allowlist and stop on budget, failure or completion.

```python
def invoke(call, actor, lookup):
    if call.get("name") != "order_status": raise ValueError("unknown tool")
    key = call.get("order_id")
    if not isinstance(key, str) or not 1 <= len(key) <= 50:
        raise ValueError("invalid id")
    return lookup(actor, key)
```

**Cost** · O(1) dispatch checks plus the lookup. With s steps, total cost sums all model and tool calls.  
**Watch for** · The lookup must enforce object-level authorization. Never allow tool arguments to set the trusted actor. Bound response size as well as step count.

| Interview question | Short answer |
|---|---|
| Why schema validation? | Catch malformed arguments before execution. |
| Why human confirmation? | Prevent unintended high-impact side effects. |
| Infinite-loop defense? | Step, cost and time budgets plus repeated-action detection. |
| When prefer a fixed workflow? | Known steps with strict audit or reliability requirements. |
| Tool result trusted? | Its contents may include untrusted text. |
