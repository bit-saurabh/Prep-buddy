# 03 · DBMS and SQL

[Outline](OUTLINE.md) · 14 topics · 70 interview questions

**Start with result grain.** State whether one row means a customer, an order or an item. SQLite examples use Python and positional parameters. Sections 01–02 create the optional in-memory schema. Later examples that mention accounts or drafts assume their own indicated tables. Use disposable data. SQL costs are estimates for the stated access path, never guarantees about an optimizer.

[01 Relational modeling](#01-relational-modeling) · [02 Normalization](#02-normalization) · [03 SQL fundamentals](#03-sql-fundamentals) · [04 Joins](#04-joins) · [05 Aggregation](#05-aggregation) · [06 Subqueries and CTEs](#06-subqueries-and-ctes) · [07 Window functions](#07-window-functions) · [08 Indexing and query plans](#08-indexing-and-query-plans) · [09 Transactions and ACID](#09-transactions-and-acid) · [10 Isolation and concurrency](#10-isolation-and-concurrency) · [11 SQL versus NoSQL](#11-sql-versus-nosql) · [12 Advanced schema design](#12-advanced-schema-design) · [13 Query tuning](#13-query-tuning) · [14 Storage and recovery](#14-storage-and-recovery)

**Reference links** · [SQLite plans](https://sqlite.org/eqp.html) · [Isolation](https://www.postgresql.org/docs/current/transaction-iso.html) · [SQLite transactions](https://sqlite.org/lang_transaction.html) · [SQL parameters](https://docs.python.org/3/library/sqlite3.html) · [Indexing](https://www.postgresql.org/docs/current/indexes-multicolumn.html)

## 01 Relational modeling

**Must-know** · Identify what a row represents before writing SQL.

A primary key identifies a row. A foreign key links it to a parent. A junction table models many-to-many relationships.  
Use integer minor currency units and specify constraints near the data. This setup supports the following SQLite snippets.

```python
import sqlite3
db = sqlite3.connect(":memory:")
db.execute("PRAGMA foreign_keys = ON")
db.executescript("""
CREATE TABLE users(id INTEGER PRIMARY KEY, name TEXT NOT NULL);
CREATE TABLE orders(
 id INTEGER PRIMARY KEY, uid INTEGER NOT NULL REFERENCES users(id),
 amount INTEGER NOT NULL CHECK(amount >= 0),
 status TEXT NOT NULL, placed TEXT NOT NULL);
""")
```

**Cost** · Creating these empty tables has constant work and space relative to future data.  
**Watch for** · A nullable foreign key can be absent. A nonunique name is not a safe join key.

| Interview question | Short answer |
|---|---|
| Candidate key? | Minimal column set that uniquely identifies a row. |
| Composite key? | Multiple columns act together. |
| One-to-one? | Unique foreign key with appropriate nullability. |
| Cascade deletion? | Propagates parent deletion to dependent rows if configured. |
| Surrogate key? | Generated identifier independent of business meaning. |

## 02 Normalization

**Must-know** · Repeated facts disagree after updates.

First normal form removes repeating groups. Second removes partial dependency of non-key attributes on candidate keys. Third addresses transitive dependencies through nonkeys.  
If product ID determines catalog title, move that title out of order lines. Preserve historical unit price on the line.

```python
db.executescript("""
CREATE TABLE products(pid INTEGER PRIMARY KEY, title TEXT NOT NULL);
CREATE TABLE lines(
 oid INTEGER NOT NULL REFERENCES orders(id),
 pid INTEGER NOT NULL REFERENCES products(pid),
 qty INTEGER NOT NULL CHECK(qty > 0),
 unit_price INTEGER NOT NULL CHECK(unit_price >= 0),
 PRIMARY KEY(oid,pid));
""")
```

**Cost** · Empty schema creation O(1). Storing p products and l lines takes O(p+l) rows.  
**Watch for** · The composite key assumes one line per product per order. Use a line number for repeated batches.

| Interview question | Short answer |
|---|---|
| Functional dependency? | Equal determinant values imply equal dependent values. |
| Insertion anomaly? | Cannot record a product without an order. |
| Update anomaly? | One title change requires many edits. |
| Deletion anomaly? | Last order removal loses catalog data. |
| Lossless split? | Rejoining recovers the original relation without spurious rows. |

## 03 SQL fundamentals

**Must-know** · Retrieve or change rows matching a condition.

Think FROM, WHERE, GROUP BY, HAVING, SELECT, DISTINCT, ORDER BY, LIMIT as a logical model. The optimizer can choose a different physical plan.  
Bind values. Allowlist identifiers such as sort fields separately.

```python
rows = db.execute("""
 SELECT id, amount FROM orders
 WHERE uid = ? AND status IN ('paid','sent')
 ORDER BY placed DESC, id DESC LIMIT ?
""", (7, 10)).fetchall()
with db:
    db.execute("UPDATE orders SET status=? WHERE id=?", ("sent", 41))
```

**Cost** · Without a suitable index allow O(n) scan plus up to O(n log n) sorting and O(n) workspace. Output ≤10 rows.  
**Watch for** · Use IS NULL. A missing WHERE can change every row. Never interpolate user values.

| Interview question | Short answer |
|---|---|
| DDL versus DML? | Define schema versus manipulate data. |
| CRUD SQL? | INSERT, SELECT, UPDATE, DELETE. |
| BETWEEN inclusive? | Both ends included. |
| LIKE wildcards? | Percent matches sequences, underscore one character. |
| Why add id? | Stable tie-break for equal timestamps. |

## 04 Joins

**Must-know** · Combine related rows or keep parents that lack matches.

An inner join drops unmatched pairs. A left join preserves every left row and pads missing right columns with NULL.  
Put the right-side status condition in ON to retain users without paid orders.

```python
rows = db.execute("""
 SELECT u.id, o.id FROM users u
 LEFT JOIN orders o ON o.uid=u.id AND o.status=?
""", ("paid",)).fetchall()
```

**Cost** · Naive nested loops O(u·n+r) time, O(r) fetched space. Indexes may reduce work.  
**Watch for** · A right-side WHERE equality drops the padded rows. Multiple child tables can multiply results.

| Interview question | Short answer |
|---|---|
| One user has three orders? | Three output pairs. |
| Anti-join? | NOT EXISTS or filter a nonnullable right key for NULL. |
| Self join? | Alias a table twice, e.g. employee and manager. |
| Full outer join? | Unmatched rows from both inputs survive where supported. |
| Why avoid DISTINCT as a fix? | It can hide a wrong join grain. |

## 05 Aggregation

**Must-know** · Need one result per customer, category or time period.

WHERE filters input rows. GROUP BY establishes result grain. HAVING filters completed groups.  
Use conditional aggregation to count a subset without discarding other rows.

```python
summary = db.execute("""
 SELECT uid, COUNT(*) AS total, SUM(amount) AS value,
        SUM(CASE WHEN status='paid' THEN 1 ELSE 0 END) AS paid
 FROM orders GROUP BY uid HAVING COUNT(*) >= ?
""", (2,)).fetchall()
```

**Cost** · Sort grouping may use O(n log n) time and O(n) workspace. Ordered input can stream. Fetching g groups uses O(g) space.  
**Watch for** · COUNT(*) after a left join counts the unmatched parent. COUNT(o.id) counts matching orders.

| Interview question | Short answer |
|---|---|
| COUNT(column)? | Excludes NULL. |
| AVG denominator? | Non-NULL inputs. |
| SUM on no rows? | Usually NULL, use COALESCE if zero is intended. |
| COUNT DISTINCT? | Counts distinct non-null values. |
| Why avoid bare columns? | Other engines may reject them or results can be ambiguous. |

## 06 Subqueries and CTEs

**Must-know** · Need existence, absence or a staged intermediate result.

A correlated subquery references the current outer row. EXISTS needs only a match. A common table expression names a query result within one statement.  
Find users with no paid orders.

```python
missing = db.execute("""
 WITH paid AS (SELECT uid FROM orders WHERE status='paid')
 SELECT u.id FROM users u
 WHERE NOT EXISTS (SELECT 1 FROM paid p WHERE p.uid=u.id)
""").fetchall()
```

**Cost** · Repeated scans can cost O(u·n) time with O(u) fetched space. Materialization can add O(n) space.  
**Watch for** · NOT IN with a NULL on the right can yield unknown. A CTE is not always materialized.

| Interview question | Short answer |
|---|---|
| EXISTS projection? | Values usually irrelevant. |
| Uncorrelated subquery? | Independent of the outer row. |
| Scalar subquery? | Design for one value and at most one row. |
| Recursive CTE? | Anchor plus recursive step and termination. |
| Why use a CTE? | Name stages and make grain explicit. |

## 07 Window functions

**Must-know** · Rank or compare within a group while retaining row detail.

PARTITION BY restarts a calculation. ORDER BY inside OVER defines sequence. Use an explicit ROWS frame for row-by-row accumulation.  
Filter computed ranks one level outside.

```python
latest = db.execute("""
 WITH ranked AS (
  SELECT id, uid, amount,
   ROW_NUMBER() OVER(PARTITION BY uid ORDER BY placed DESC,id DESC) AS rn,
   LAG(amount) OVER(PARTITION BY uid ORDER BY placed,id) AS previous
  FROM orders)
 SELECT uid,id,amount,previous FROM ranked WHERE rn=1
""").fetchall()
```

**Cost** · O(n log n) typical sort time and O(n) workspace without ordered access. Opposite windows may require two sorts.  
**Watch for** · ROW_NUMBER selects one tied row. The window order does not guarantee final display order.

| Interview question | Short answer |
|---|---|
| RANK after 1,1? | 3. |
| DENSE_RANK after 1,1? | 2. |
| LEAD? | Following row in window order. |
| Running sum frame? | ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW. |
| All tied newest orders? | RANK by timestamp alone and filter rank 1. |

## 08 Indexing and query plans

**Must-know** · Repeated filters and sorts touch a small portion of a large table.

A B-tree narrows a search by ordered keys. Put common equality constraints before ordered range or sorting columns when it fits the workload.  
Check the actual plan with representative data.

```python
db.execute("CREATE INDEX IF NOT EXISTS history ON orders(uid, placed DESC, id DESC)")
plan = db.execute("""
 EXPLAIN QUERY PLAN SELECT id, placed FROM orders
 WHERE uid=? ORDER BY placed DESC,id DESC LIMIT 10
""", (7,)).fetchall()
```

**Cost** · Typical B-tree construction O(n log n) time and O(n) storage. Covered seek plus k results roughly O(log n+k) index visits.  
**Watch for** · A lookup by placed alone may not benefit from a leading uid. Scanning may win for low selectivity.

| Interview question | Short answer |
|---|---|
| Why not index everything? | Write cost and storage. |
| Covering index? | Contains all fields needed for this query. |
| Composite order? | Align leading keys with common predicates. |
| SCAN versus SEARCH in SQLite? | Traversal versus a constrained lookup. |
| Temporary B-tree? | Extra sorting, grouping or distinct work may be needed. |

## 09 Transactions and ACID

**Must-know** · Several writes must succeed together.

Atomicity is all or nothing. Consistency preserves declared and business invariants. Isolation controls overlap. Durability protects committed work under configured guarantees.  
Reduce source and credit destination in one transaction. Reject missing rows.

```python
def transfer(db, src, dst, amount):
    if src == dst or type(amount) is not int or amount <= 0:
        raise ValueError("invalid transfer")
    with db:
        cur = db.execute("UPDATE accounts SET balance=balance-? WHERE id=? AND balance>=?",
                         (amount, src, amount))
        if cur.rowcount != 1: raise ValueError("debit failed")
        cur = db.execute("UPDATE accounts SET balance=balance+? WHERE id=?", (amount, dst))
        if cur.rowcount != 1: raise ValueError("unknown destination")
```

**Cost** · Two indexed updates roughly O(log n) search time, O(1) application space. Logging and locks are extra.  
**Watch for** · Assumes accounts(id primary key, balance), a fresh SQLite connection with normal implicit transactions enabled and no external side effects. Autocommit can defeat grouping.

| Interview question | Short answer |
|---|---|
| Rollback trigger here? | An exception escaping the connection context. |
| Does with close SQLite? | No. |
| Savepoint? | Named partial rollback boundary. |
| Why conditional debit? | Avoid a stale check followed by an unconditional write. |
| Crash recovery? | Uses durable journal or log according to engine and settings. |

## 10 Isolation and concurrency

**Must-know** · Concurrent requests observe stale or conflicting state.

Dirty reads see uncommitted data. Nonrepeatable reads change a previously read row. Phantoms change the qualifying set.  
An optimistic version check lets one writer detect a stale edit.

```python
def save(db, key, old_version, body):
    with db:
        c = db.execute("""UPDATE drafts SET body=?, version=version+1
                          WHERE id=? AND version=?""", (body, key, old_version))
        return c.rowcount == 1
```

**Cost** · Indexed draft ID lookup typically O(log n), O(1) client space excluding body.  
**Watch for** · Zero rows can mean missing or stale. Snapshot isolation can still allow write skew across rows.

| Interview question | Short answer |
|---|---|
| Read committed? | No dirty reads. Statements can see different committed snapshots. |
| Repeatable read? | Stable prior reads. Phantom guarantees vary by engine. |
| Serializable? | Equivalent to some serial execution for committed transactions. |
| Deadlock response? | Roll back a victim and retry the whole transaction within limits. |
| Optimistic versus pessimistic? | Detect conflict at write versus lock before conflicting changes. |

## 11 SQL versus NoSQL

**Must-know** · Choose storage from access patterns, constraints and write boundaries.

Relational tables fit joins and shared invariants. A document fits a bounded aggregate fetched together. NoSQL also includes key-value, graph and wide-column stores.  
A read model can group items in memory without changing the authoritative schema.

```python
def by_order(lines):
    result = {}
    for line in lines:
        result.setdefault(line["order_id"], []).append(line)
    return result
```

**Cost** · Expected O(n) time and O(n) stored references.  
**Watch for** · Unbounded arrays make documents grow indefinitely. Duplicated shared facts need an update policy.

| Interview question | Short answer |
|---|---|
| Embed when? | Bounded children read and changed together. |
| Reference when? | Shared or independently growing entities. |
| NoSQL transactions? | Product and scope dependent. |
| SQL with flexible fields? | JSON columns can supplement relational keys. |
| First design question? | Which reads and writes dominate and what must be atomic? |

## 12 Advanced schema design

**Good-to-know** · A table meets 3NF but still has a troublesome determinant.

BCNF requires every nontrivial determinant to be a superkey. Third normal form also permits a prime dependent attribute.  
For dependencies student+course → tutor and tutor → course, split tutor facts from assignments.

```python
db.executescript("""
CREATE TABLE tutors(tutor TEXT PRIMARY KEY, course TEXT NOT NULL);
CREATE TABLE assignments(student TEXT, tutor TEXT REFERENCES tutors(tutor),
                         PRIMARY KEY(student,tutor));
""")
```

**Cost** · Empty schema O(1). Storage O(tutors+assignments).  
**Watch for** · The join is lossless under the stated dependencies but enforcing one tutor per student-course now requires additional logic.

| Interview question | Short answer |
|---|---|
| Prime attribute? | Part of a candidate key. |
| Why BCNF violation? | tutor determines course but cannot identify a student. |
| Dependency preservation? | Local constraints suffice to enforce original dependencies. |
| Denormalize when? | Measured reads justify extra maintenance. |
| Prevent drift? | Update atomically or reconcile a derived model. |

## 13 Query tuning

**Good-to-know** · Large offsets, repeated lookups or many small queries per page.

Keyset pagination resumes after a unique ordering tuple. A partial index limits maintenance to rows of interest.  
Batch related records instead of querying one parent at a time.

```python
db.execute("""CREATE INDEX IF NOT EXISTS paid_page
 ON orders(uid,placed DESC,id DESC) WHERE status='paid'""")
page = db.execute("""SELECT placed,id FROM orders
 WHERE status='paid' AND uid=? AND (placed,id)<(?,?)
 ORDER BY placed DESC,id DESC LIMIT ?""", (7, "2026-11-10", 88, 20)).fetchall()
```

**Cost** · With a matching ordered index, roughly O(log n+k) index visits and O(k) result space.  
**Watch for** · Keep filter and direction consistent across pages. Concurrent edits can still move rows.

| Interview question | Short answer |
|---|---|
| Why slow OFFSET? | Discarding prior rows still costs work. |
| N+1? | One list query plus one lookup per item. |
| Fix N+1? | Join or batch by keys. |
| Partial index requirement? | Planner must establish that query predicates imply its filter. |
| Why measure after indexing? | Planner and data distribution determine actual benefit. |

## 14 Storage and recovery

**Good-to-know** · Explain how readers coexist with writers and how a crash is recovered.

MVCC lets transactions read visible versions. Write-ahead logging records changes before corresponding data pages are flushed.  
SQLite WAL permits readers alongside one writer. Inspect the mode instead of assuming it.

```python
def journal_mode(db):
    return db.execute("PRAGMA journal_mode").fetchone()[0]
```

**Cost** · O(1) returned metadata and application space. Recovery cost depends on outstanding log work.  
**Watch for** · An in-memory SQLite database cannot demonstrate normal file-backed WAL. WAL is not a backup.

| Interview question | Short answer |
|---|---|
| Checkpoint? | Moves accumulated changes toward durable data pages. |
| Long reader risk? | Can delay reclamation or checkpoint progress. |
| PostgreSQL vacuum? | Reclaims reusable space from dead tuples when safe. |
| Can SQLite WAL have multiple simultaneous writers? | Only one writer at a time. |
| Backup confidence? | Restore and verify a copy under realistic conditions. |
