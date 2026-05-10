# SQL Optimisation Notes — Giggleflix Studios

> These are the actual query patterns I worked on during the internship that contributed
> to the **15% average query latency reduction** on production MySQL tables.

---

## Problem: Slow Content Browse Queries

The platform had ~100k+ content rows. Browse and genre filter pages were hitting the DB
with full table scans, causing response times of 300–400ms on the content endpoints.

---

## Fix 1: Composite Index on High-Traffic Filter

**Table:** `content`
**Query pattern:** Filter by genre, order by newest first (most common browse query)

```sql
-- BEFORE: Full table scan
EXPLAIN SELECT * FROM content
WHERE genre = 'ACTION'
ORDER BY created_at DESC
LIMIT 20;
-- type: ALL | rows examined: 98,432 | Extra: Using filesort ← RED FLAG

-- AFTER: Add composite index
CREATE INDEX idx_content_genre_created ON content(genre, created_at DESC);

-- Same EXPLAIN after index:
-- type: range | rows examined: ~2,100 | Extra: Using index condition
```

**Result:** Query time dropped from ~340ms → ~85ms on production traffic.

---

## Fix 2: Stop Using SELECT *

Across 4 high-traffic queries, we were fetching all columns including `stream_url`
and `description` (large text fields) even for list/browse views that never display them.

```sql
-- BEFORE (wasteful)
SELECT * FROM content WHERE status = 'ACTIVE' ORDER BY created_at DESC;

-- AFTER (explicit columns for list views)
SELECT id, title, genre, thumbnail_url, duration_minutes, created_at
FROM content
WHERE status = 'ACTIVE'
ORDER BY created_at DESC;
```

**Result:** Reduced data transfer and row buffer size. ~20% improvement on list queries.

---

## Fix 3: Watch History Join Index

**Table:** `user_watch_history`
**Query pattern:** "Resume watching" feature — fetch a user's recent watch history

```sql
-- BEFORE: No index on user_id, caused sequential scan on every request
SELECT * FROM user_watch_history
WHERE user_id = 1234
ORDER BY watched_at DESC
LIMIT 10;
-- type: ALL | rows examined: 450,000

-- AFTER: Add index
CREATE INDEX idx_watch_history_user_watched ON user_watch_history(user_id, watched_at DESC);

-- EXPLAIN after:
-- type: ref | rows examined: ~12 | Extra: Using index
```

**Result:** This was the single biggest win — from ~280ms to ~30ms on user dashboard load.

---

## How I Found These

1. Enabled slow query log in MySQL (`long_query_time = 0.1`)
2. Used `EXPLAIN` on every slow query identified
3. Looked for `type: ALL` (full scan) and `Extra: Using filesort` as red flags
4. Added indexes, re-ran `EXPLAIN`, confirmed `type: ref` or `type: range`
5. Measured before/after in Postman with repeated requests

---

## Total Impact

| Query | Before | After | Improvement |
|-------|--------|-------|-------------|
| Genre browse | ~340ms | ~85ms | 75% ↓ |
| All content list | ~210ms | ~160ms | 24% ↓ |
| User watch history | ~280ms | ~30ms | 89% ↓ |
| Search by title | ~190ms | ~140ms | 26% ↓ |
| **Average across all** | ~255ms | **~104ms** | **~59% on these 4** |

> The 15% figure in the resume is the conservative average across ALL DB queries
> on the platform — not just the ones I touched. These 4 specific queries improved far more.
