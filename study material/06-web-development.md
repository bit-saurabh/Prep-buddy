# 06 · Web development

[Outline](OUTLINE.md) · 17 topics · 85 interview questions

**Trace one request** · React state → browser request → Express middleware → authorized database lookup → limited JSON response → render. Snippets are independent. JavaScript uses modern syntax. Python examples sometimes accept a configured client or trusted identity as an argument. Those dependencies are named where needed.

[01 React components](#01-react-components) · [02 React hooks](#02-react-hooks) · [03 React state management](#03-react-state-management) · [04 Node.js](#04-nodejs) · [05 Express](#05-express) · [06 REST APIs](#06-rest-apis) · [07 MongoDB](#07-mongodb) · [08 PostgreSQL](#08-postgresql) · [09 Authentication and authorization](#09-authentication-and-authorization) · [10 OAuth 2.0](#10-oauth-20) · [11 Web security](#11-web-security) · [12 Git](#12-git) · [13 React performance](#13-react-performance) · [14 Node streams](#14-node-streams) · [15 Docker](#15-docker) · [16 CI/CD](#16-cicd) · [17 AWS](#17-aws)

**Reference links** · [React](https://react.dev/reference/react/useEffect) · [Node streams](https://nodejs.org/api/stream.html) · [Express](https://expressjs.com/en/guide/using-middleware.html) · [MongoDB](https://www.mongodb.com/docs/manual/data-modeling/) · [OAuth guidance](https://www.rfc-editor.org/rfc/rfc9700.html) · [OWASP API security](https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html) · [Git](https://git-scm.com/docs/git-revert) · [Docker](https://docs.docker.com/build/building/best-practices/) · [AWS IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html) · [Web security](https://cheatsheetseries.owasp.org/cheatsheets/Cross-Site_Request_Forgery_Prevention_Cheat_Sheet.html) · [Browser security](https://cheatsheetseries.owasp.org/cheatsheets/Cross_Site_Scripting_Prevention_Cheat_Sheet.html) · [Secrets](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html) · [CI permissions](https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions)

## 01 React components

**Must-know** · Repeated UI elements, controlled fields and data flowing from a parent.

Props are inputs. State is a render snapshot. A state update schedules another render. Derive filtered rows from current inputs instead of synchronizing another state variable.  
Use stable keys so identity follows the item.

```javascript
import { useState } from "react";

function Orders({ rows }) {
  const [query, setQuery] = useState("");
  const visible = rows.filter(r => r.id.includes(query));
  return <>
    <input aria-label="Order ID" value={query}
           onChange={e => setQuery(e.target.value)} />
    <ul>{visible.map(r => <li key={r.id}>{r.id}</li>)}</ul>
  </>;
}
```

**Cost** · O(n) filtering for bounded ID length, O(n) references and elements before DOM work.  
**Watch for** · Index keys can attach input state to the wrong row after sorting. Never mutate a state array in place.

| Interview question | Short answer |
|---|---|
| Controlled field? | React state provides its value. |
| Why functional setter? | Compute from the latest queued previous state. |
| Render versus commit? | Compute UI then apply needed host changes. |
| Reset component state? | Change its identity, often via key. |
| JSX? | Syntax transformed into element creation. |

## 02 React hooks

**Must-know** · Need to synchronize with an external resource or retain a value across renders.

Effects run after commit and clean up before replacement or unmount. Include the reactive values the effect reads. A ref retains a value without triggering renders.  
Ignore stale replies and cancel previous network work.

```javascript
import { useEffect, useState } from "react";

function useOrder(id) {
  const [state, set] = useState({ loading: true });
  useEffect(() => {
    const ctl = new AbortController();
    set({ loading: true });
    fetch("/api/orders/" + encodeURIComponent(id), { signal: ctl.signal })
      .then(r => { if (!r.ok) throw Error(String(r.status)); return r.json(); })
      .then(data => { if (!ctl.signal.aborted) set({ id, data }); })
      .catch(error => { if (!ctl.signal.aborted) set({ id, error }); });
    return () => ctl.abort();
  }, [id]);
  return state.id === id ? state : { loading: true };
}
```

**Cost** · O(b) parsing time and space for b response bytes plus network time, assuming a defined string id.  
**Watch for** · An empty dependency array can capture stale values. Strict Mode can exercise an extra setup/cleanup cycle in development.

| Interview question | Short answer |
|---|---|
| When useRef? | DOM references or mutable nonvisual data. |
| When useEffect? | Synchronize a subscription, timer or external resource. |
| Why not conditional hooks? | React relies on consistent hook order. |
| Stale closure? | A callback retains an older render’s values. |
| Avoid an effect when? | The value is directly derivable while rendering. |

## 03 React state management

**Must-know** · Siblings must agree or updates have many related transitions.

Keep local UI state near its owner. Lift shared state to the nearest common parent. Use context for distant consumers and reducers for explicit transitions.  
Treat fetched server data as a cache with freshness and invalidation rules.

```javascript
function reducer(state, action) {
  switch (action.type) {
    case "toggle":
      return state.map(row => row.id === action.id
        ? { ...row, done: !row.done } : row);
    case "clear":
      return [];
    default:
      return state;
  }
}
```

**Cost** · Toggle O(n) time and O(n) references with bounded-size rows. Unchanged objects are shared.  
**Watch for** · Putting a rapidly changing object in broad context can rerender many consumers. Avoid duplicating selected objects when an ID suffices.

| Interview question | Short answer |
|---|---|
| Reducer requirement? | Pure transition from state and action. |
| When lift state? | Siblings must share one source of truth. |
| Context solves? | Passing values through uninvolved layers. |
| Optimistic update failure? | Roll back or reconcile with server truth. |
| Derived state example? | Count completed tasks from the list. |

## 04 Node.js

**Must-know** · Many I/O requests share one event loop.

JavaScript callbacks run to completion on their execution thread. Await yields while a promise settles. Long synchronous computation delays unrelated callbacks.  
Overlap independent reads when concurrency is bounded.

```javascript
async function loadPair(read, userId) {
  const [profile, orders] = await Promise.all([
    read("profile", userId), read("orders", userId)
  ]);
  return { profile, orders };
}
```

**Cost** · Two calls and O(1) coordination space plus payloads. With overlap, elapsed time approaches the slower call plus overhead.  
**Watch for** · Promise.all rejects on one failure but does not automatically cancel siblings. Avoid launching unbounded work.

| Interview question | Short answer |
|---|---|
| Promises versus timers? | Promise reactions run as microtasks before later timer callbacks in ordinary cases. |
| Does async make CPU work parallel? | No. |
| CPU-heavy option? | Worker threads or separate processes. |
| Need every outcome? | Promise.allSettled. |
| How handle rejection? | Await inside try/catch or propagate to the caller. |

## 05 Express

**Must-know** · A server request crosses common checks, then a resource-specific handler.

Express executes matching middleware in registration order. Return after sending a response. Pass a failure to error middleware.  
Assume app, requireAgent and a repository scoped to authorized agents are supplied.

```javascript
app.get("/orders/:id", requireAgent, async (req, res, next) => {
  try {
    const row = await repo.forAgent(req.user.id, req.params.id);
    if (!row) return res.sendStatus(404);
    return res.json({ id: row.id, status: row.status });
  } catch (err) {
    return next(err);
  }
});
app.use((err, req, res, next) => {
  if (res.headersSent) return next(err);
  res.status(500).json({ error: "Request failed" });
});
```

**Cost** · O(m) middleware checks for m matched layers plus lookup and serialization. Response memory scales with serialized bytes.  
**Watch for** · A user ID in request data is not verified identity. Validate parameters and avoid returning raw errors.

| Interview question | Short answer |
|---|---|
| next() purpose? | Pass control to the next applicable handler. |
| Error handler signature? | Four arguments starting with err. |
| req.params versus req.query? | Path variables versus query string. |
| Why return res.json? | Prevent more handler code from running. |
| Hanging route cause? | Neither completing a response nor calling next. |

## 06 REST APIs

**Must-know** · A client needs a predictable contract for resources and failures.

GET reads, POST commonly creates, PUT replaces at a known URI, PATCH partially changes and DELETE removes. Use status codes and headers consistently.  
An extra row can indicate that a cursor page has more data.

```python
from itertools import islice
def result_page(authorized_rows, limit):
    if not 1 <= limit <= 100: raise ValueError("limit")
    rows = list(islice(authorized_rows, limit+1))
    return {"items": rows[:limit], "more": len(rows) > limit}
```

**Cost** · O(limit) time and space for an ordered iterator with O(1) next. Storage query cost is separate.  
**Watch for** · Enforce the page size server-side. Keep cursor ordering stable across ties.

| Interview question | Short answer |
|---|---|
| 201 versus 202? | Created versus accepted for processing. |
| 204? | Success with no response body. |
| Idempotent DELETE? | Repeated requests intend the same absent resource. |
| PATCH always idempotent? | No, increment operations can accumulate. |
| 409 use? | A conflict with current state. |

## 07 MongoDB

**Must-know** · An aggregate is usually read together or has varied optional fields.

MongoDB stores documents in collections. Embed bounded children and reference independently growing data. Shape indexes around actual filters and sorts.  
This Python list describes an aggregation pipeline to supply to a database client.

```python
def top_products(shop):
    return [
        {"$match": {"shop": shop, "status": "paid"}},
        {"$unwind": "$lines"},
        {"$group": {"_id": "$lines.sku", "units": {"$sum": "$lines.qty"}}},
        {"$sort": {"units": -1, "_id": 1}},
        {"$limit": 10},
    ]
```

**Cost** · O(1) pipeline construction. Execution visits matching line items and holds state for distinct SKUs. Full sorting g groups can cost O(g log g).  
**Watch for** · Validate shop as an authorized scalar. Unwinding changes one order into many rows. Adding an order total afterward double counts.

| Interview question | Short answer |
|---|---|
| Index candidate? | Shop and status for initial filtering. |
| Single-document write? | Atomic for that document. |
| Why reference reviews? | Unbounded growth and separate access. |
| Aggregation versus find? | Transform and group versus retrieve matching documents. |
| Flexible schema risk? | Inconsistent types without validation. |

## 08 PostgreSQL

**Must-know** · Several tables must agree after a write or an analytical join.

PostgreSQL supports constraints, transactions and MVCC. Model primary and foreign keys explicitly. Keep pooled connections occupied for short bounded transactions.  
Use a composite index on customer, time and ID for this frequent order lookup.

```python
def history(conn, customer):
    with conn.cursor() as cur:
        cur.execute("""SELECT id, placed FROM orders
                       WHERE uid=%s ORDER BY placed DESC,id DESC
                       LIMIT 20""", (customer,))
        return cur.fetchall()
```

**Cost** · Matching B-tree access typically O(log n+k) index visits and O(k) client space. Heap visibility checks can add I/O.  
**Watch for** · The example uses a PostgreSQL driver’s %s binding convention. Do not apply Python string interpolation. Return pooled connections cleanly.

| Interview question | Short answer |
|---|---|
| Why pool? | Amortize connection setup and bound database concurrency. |
| What is MVCC? | Statements read versions visible to their snapshot. |
| JSONB use? | Flexible attributes alongside relational constraints. |
| EXPLAIN ANALYZE risk? | Actually runs the statement. |
| Deadlock handling? | Rollback and retry the full transaction when safe. |

## 09 Authentication and authorization

**Must-know** · A signed-in user attempts an operation on a particular object.

Authentication establishes identity. Authorization checks action, object and tenant on every request. A session cookie can reference server state. A signed JWT carries verifiable claims.  
This function receives a verified principal from trusted authentication middleware.

```python
def may_read(user, order):
    return (user is not None
            and user.tenant == order.tenant
            and (user.id == order.owner or "support:read" in user.scopes))
```

**Cost** · Expected O(1) time for a scope set and O(1) workspace, excluding token verification.  
**Watch for** · Decoding alone does not authenticate a JWT. Verify algorithm, key, issuer, audience, expiry and applicable claims with a maintained library.

| Interview question | Short answer |
|---|---|
| Signed means secret? | No, payloads can be readable. |
| Access token lifetime? | Keep short relative to exposure and refresh policy. |
| Revocation trade-off? | Self-contained tokens may need deny lists or version checks. |
| 401 versus 403? | Invalid login versus denied permission. |
| Password storage? | Salted adaptive password hashing such as Argon2id. |

## 10 OAuth 2.0

**Must-know** · A user grants an application access to another service.

OAuth delegates authorization. The client sends the user to an authorization server and exchanges a short-lived code. PKCE binds that code to a verifier. The resource server checks access tokens.  
Bind a random state value to the browser session and consume it on callback.

```python
from secrets import token_urlsafe, compare_digest
def begin(session):
    session["state"] = token_urlsafe(32)
    return session["state"]

def matches(session, returned):
    saved = session.pop("state", None)
    return bool(saved and isinstance(returned, str) and returned.isascii()
                and compare_digest(saved, returned))
```

**Cost** · O(L) comparison upper bound, O(1) saved state for a fixed-size nonce. Protocol calls are separate.  
**Watch for** · This covers only state correlation for a single pending login. Use a trusted client library, PKCE and exact registered redirect URIs.

| Interview question | Short answer |
|---|---|
| OpenID Connect? | Identity layer on OAuth. |
| ID versus access token? | Identity for the client versus access to an API. |
| Scope? | Requested or granted permissions. |
| Why PKCE? | An intercepted code alone cannot complete exchange. |
| Refresh token? | Credential to obtain new access, protected and rotated per policy. |

## 11 Web security

**Must-know** · Browser input crosses trust boundaries.

Bind database values, encode output for its destination, authorize requests and keep secrets off clients. Cookie-authenticated changes need CSRF defenses. CORS governs browser cross-origin access.  
Example for HTML text content and an SQLite lookup with a trusted tenant.

```python
from html import escape
def label(db, tenant, uid):
    row = db.execute("SELECT name FROM users WHERE tenant=? AND id=?",
                     (tenant, uid)).fetchone()
    return escape(row[0]) if row else ""
```

**Cost** · O(L) escaping time and space plus query cost for a name of length L.  
**Watch for** · HTML text escaping is context-specific. Use safe DOM APIs and framework encoding. Never log bearer tokens or full secrets.

| Interview question | Short answer |
|---|---|
| XSS prevention? | Encode for context and sanitize explicitly permitted rich HTML. |
| CSRF defense? | Trusted framework tokens, origin checks and suitable SameSite settings. |
| HttpOnly benefit? | Limits direct JavaScript cookie access. |
| CORS as authentication? | No, nonbrowser clients do not enforce it. |
| Leaked key response? | Revoke, rotate, review access and remove exposed copies. |

## 12 Git

**Must-know** · Explain a diff, recover a mistake or reconcile histories.

Working tree is current files, index is the next snapshot and HEAD usually identifies the current branch tip. Fetch updates remote-tracking refs. Merge combines histories. Rebase replays changes onto a new base.  
Review staged and unstaged differences separately before a commit.

```python
from subprocess import run
def staged_summary(repo):
    return run(["git", "diff", "--cached", "--stat"], cwd=repo,
               capture_output=True, text=True, check=True).stdout
```

**Cost** · Work depends on changed files and diff size. Captured output takes O(output bytes) memory.  
**Watch for** · Avoid rewriting shared history without coordination. Ignore rules do not remove already tracked files or secrets from history.

| Interview question | Short answer |
|---|---|
| Undo a shared commit? | Revert with a compensating commit. |
| Reset effect? | Move a reference and optionally change index or working tree. |
| Resolve conflict? | Inspect intent, reconcile both changes, stage and continue. |
| Recover a lost local tip? | Inspect reflog while entries remain. |
| Stash use? | Temporarily save work before switching context. |

## 13 React performance

**Good-to-know** · Typing feels slow or profiling shows expensive repeated rendering.

Profile the bottleneck. Memoize expensive pure calculations for stable dependencies. Use memo and stable props when avoiding child renders is measurable.  
Virtualize very long lists if DOM size dominates.

```javascript
import { useMemo } from "react";
function useVisible(rows, query) {
  return useMemo(() => rows.filter(r => r.name.startsWith(query)),
                 [rows, query]);
}
```

**Cost** · O(n·q) worst-case filtering time for query length q and O(n) cached references. A cache hit checks two dependencies.  
**Watch for** · Recreating rows every render defeats reuse. Mutating in place can preserve stale results.

| Interview question | Short answer |
|---|---|
| useMemo versus useCallback? | Memoized value versus function identity. |
| React.memo? | Can skip parent-driven rerenders when props compare equal. |
| Why profile first? | Comparison and cache overhead can exceed saved work. |
| Virtualization? | Render a visible subset with overscan. |
| Lazy loading? | Defer less urgent code or assets. |

## 14 Node streams

**Good-to-know** · Large files or streams should not be buffered in full.

A readable produces chunks and a writable consumes them. Backpressure slows production when downstream buffers fill.  
Use pipeline for propagation of completion and errors.

```javascript
import { pipeline } from "node:stream/promises";
import { createReadStream, createWriteStream } from "node:fs";

async function copyNew(source, destination) {
  await pipeline(createReadStream(source),
                 createWriteStream(destination, { flags: "wx" }));
}
```

**Cost** · O(bytes) transfer time, bounded buffers for this pipeline rather than whole-file storage.  
**Watch for** · Handle partial destination files on failure. Only accept authorized paths. A high-water mark is a threshold, not a universal memory ceiling.

| Interview question | Short answer |
|---|---|
| write returns false? | Wait for drain before more writes. |
| Transform example? | Compression. |
| Buffer? | Byte-oriented data container. |
| Why await pipeline? | Observe failure or completion. |
| CPU-bound transform risk? | Long callbacks can still block the loop. |

## 15 Docker

**Good-to-know** · A service runs locally but its environment differs elsewhere.

An image is a layered package. A container is a running instance with an isolated writable layer. Build dependencies in reusable layers, run as a low-privilege user and keep state on appropriate volumes.  
The Python fragment assembles an illustrative run command without executing it.

```python
def container_args(image):
    return ["docker", "run", "--rm", "--read-only",
            "-p", "127.0.0.1:8080:8000", image]
```

**Cost** · O(1) arguments. Build and startup depend on image size and caching.  
**Watch for** · The service must listen on the container interface and tolerate read-only storage. A published port is different from EXPOSE.

| Interview question | Short answer |
|---|---|
| Dockerfile purpose? | Describe image build steps. |
| Multi-stage build? | Copy only required runtime artifacts into the final stage. |
| Volume? | Persistent storage beyond container replacement. |
| Compose? | Define related services, networks and volumes. |
| Why exclude secrets? | Image layers and build logs may retain them. |

## 16 CI/CD

**Good-to-know** · A change must move from commit to a safe release.

CI checks integrated changes. Continuous delivery keeps a verified build releasable. Continuous deployment can promote automatically.  
Build once, promote the same artifact and require explicit checks before rollout.

```python
def releasable(results):
    required = ("build", "unit", "integration", "security")
    return all(results.get(step) == "passed" for step in required)
```

**Cost** · O(k) time and O(1) iteration space for k required checks on a mapping.  
**Watch for** · A green pipeline cannot prove safe live behavior. Use protected environments, least privilege and a rollback or roll-forward plan.

| Interview question | Short answer |
|---|---|
| Artifact identity? | Immutable digest or version. |
| Canary? | Send a small traffic fraction first. |
| Blue-green? | Maintain old and new environments and switch traffic. |
| Migration safety? | Expand compatible schema before removing old fields. |
| When rollback? | Predefined error, latency or business guardrail breach. |

## 17 AWS

**Good-to-know** · Map a workload to managed services and state ownership.

EC2 gives virtual machines. Lambda runs event-driven functions. S3 stores objects. RDS manages relational databases. IAM governs access. VPCs organize network reachability.  
For uploads, authorize a user then grant short-lived access to one server-chosen object key.

```python
def upload_url(client, bucket, tenant_id, object_id):
    key = f"{tenant_id}/{object_id}"
    return client.generate_presigned_url(
        "put_object", Params={"Bucket": bucket, "Key": key},
        ExpiresIn=300)
```

**Cost** · O(key length) request construction plus credential and signing work. The object bypasses the application server.  
**Watch for** · Assume a configured SDK client and server-verified IDs. Treat a signed URL as a bearer capability until expiry. Enforce upload limits and validate objects separately.

| Interview question | Short answer |
|---|---|
| IAM role advantage? | Temporary credentials for an authorized workload. |
| VPC security group? | Stateful traffic rules on attached resources. |
| S3 versus disk? | Object API versus mounted block filesystem. |
| Lambda trade-off? | Managed scaling with execution constraints and possible cold starts. |
| RDS scaling? | Size and tune queries, then consider readers for suitable workloads. |
