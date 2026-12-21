# 01 · DSA patterns

[Outline](OUTLINE.md) · 28 topics · 140 interview questions

**140 practice problems** · Difficulty is a suggested training level. Start with the cue, state an invariant, then cover the code and solve. Unless stated otherwise, costs assume bounded-size arithmetic and keys, exclude returned output and include recursion depth. Graph sizes use V vertices and E edges. Linked nodes expose `next` and trees expose `left`, `right` and `val`.

[01 Big O](#01-big-o) · [02 Arrays](#02-arrays) · [03 Strings](#03-strings) · [04 Hashing](#04-hashing) · [05 Two pointers](#05-two-pointers) · [06 Sliding window](#06-sliding-window) · [07 Binary search](#07-binary-search) · [08 Prefix sums](#08-prefix-sums) · [09 Sorting](#09-sorting) · [10 Recursion](#10-recursion) · [11 Backtracking](#11-backtracking) · [12 Linked lists](#12-linked-lists) · [13 Stacks](#13-stacks) · [14 Queues and deques](#14-queues-and-deques) · [15 Heaps](#15-heaps) · [16 Trees](#16-trees) · [17 Binary search trees](#17-binary-search-trees) · [18 Graph BFS](#18-graph-bfs) · [19 Graph DFS](#19-graph-dfs) · [20 Dynamic programming](#20-dynamic-programming) · [21 Greedy algorithms](#21-greedy-algorithms) · [22 Matrices](#22-matrices) · [23 Intervals](#23-intervals) · [24 Topological sort](#24-topological-sort) · [25 Dijkstra’s algorithm](#25-dijkstras-algorithm) · [26 Bit manipulation](#26-bit-manipulation) · [27 Tries](#27-tries) · [28 Union-find](#28-union-find)

**Reference links** · [Python collections](https://docs.python.org/3/library/collections.html) · [Python heapq](https://docs.python.org/3/library/heapq.html) · [Binary search](https://docs.python.org/3/library/bisect.html) · [Dijkstra](https://cp-algorithms.com/graph/dijkstra_sparse.html) · [Disjoint sets](https://cp-algorithms.com/data_structures/disjoint_set_union.html)

## 01 Big O

A placement coordinator wants to compare every pair of applicants for a team exercise. Your code feels instant on a class of ten. Next week the same screen will load ten thousand names. How much more work does that mean? Big O gives you a language for answering that question before the larger list arrives. In an interview, the useful part is showing how you got your bound.

**Must-know** · Can this finish within the constraints?

#### Core idea

Pick a size and a unit of work. Here, n is the number of applicants and one comparison examines one pair. Assume each comparison costs a fixed amount. If a comparison itself reads two long résumés, introduce a second size for the text. A bound is only as informative as the work you chose to count.

An upper bound says that from some input size onward, the work stays below a constant multiple of a function. For example, 3n + 8 is at most 4n once n reaches 8. That proves O(n). It is also at least 3n for positive n, so the growth is tightly bounded by Θ(n). The constants still matter when you measure a program on a particular phone.

#### How it works

Give the applicants indices 0 through 3. Comparing a person with themselves tells us nothing, and comparing 2 with 0 would repeat the result for 0 with 2. Start the second index just after the first.

| First index | Later indices | New pairs |
|---|---|---|
| 0 | 1, 2, 3 | 3 |
| 1 | 2, 3 | 2 |
| 2 | 3 | 1 |
| 3 | None | 0 |

Read the last column downwards, then upwards. Each corresponding pair of counts sums to 3. Four rows give 12, and we counted each visit twice. Dividing by two gives six comparisons. For n rows, the same argument gives n times (n − 1), divided by two.

Count how often each operation runs as input grows. Add consecutive phases and sum dependent loops.  
Here the inner loop visits decreasing suffixes, giving n(n−1)/2 pairs.

#### Worked example

```python
def pairs(n):
    return sum(1 for i in range(n) for j in range(i+1, n))
```

**Cost** · Θ(n²) time, O(1) extra space.  
**Watch for** · A generator saves storage, not iterations. Include slicing and recursive frames.

The outer range supplies each first index. For that index, the inner range begins at the next position and stops before n. The generator gives one to the sum for each visit. It never builds a list of pairs. For n equal to zero or one, the sum gets no values and returns zero.

Now distinguish two requests. If the coordinator wants only the **number** of pairs, you can calculate it directly. If they want every pair scored by a separate comparison, you still have to do the comparisons.

```python
def pair_count(n):
    if n < 0:
        raise ValueError("negative group size")
    return n * (n - 1) // 2

for size in range(9):
    assert pairs(size) == pair_count(size)

assert pair_count(10) == 45
assert pair_count(10_000) == 49_995_000
```

The check uses small inputs where enumeration is cheap. The final assertion answers the original planning question without running nearly fifty million comparisons. The product of consecutive integers is even, so integer division loses no information.

#### Complexity and trade-offs

With bounded arithmetic the formula takes constant time and space. Keeping all the pairs would take quadratic output space. Streaming each pair to a scorer keeps working memory small even when the total work is large. For very large Python integers, include the cost of arithmetic on their digits.

A useful estimate for a change in scale is to substitute twice the input into your count. For 100 applicants there are 4,950 pairs. For 200 there are 19,900. Doubling the input has roughly quadrupled the comparisons. That estimate concerns work. Timing also depends on the operations, hardware and data.

#### Common mistakes and edge cases

- **Two independent sizes.** Comparing every applicant with every vacancy gives n times m comparisons. Keep both letters unless you know how the two sizes relate.
- **Early exits.** A search for any compatible pair can finish on the first comparison. It can still exhaust all pairs. Say whether you are discussing best, worst or expected work.
- **Hidden copies.** A loop that takes a fresh suffix slice on every turn can copy a triangular number of elements, even if its visible body looks tiny.

#### Interview questions

| Interview question | Short answer |
|---|---|
| O versus Θ? | Upper bound versus tight bound. |
| Ω? | Asymptotic lower bound. |
| Amortized cost? | Cost averaged across an operation sequence, even without random inputs. |
| Why log n? | Halving repeatedly reaches one after about log₂ n steps. |
| Two nested loops always quadratic? | No. A shared pointer may advance only n times total. |

**Can a linear algorithm also be O(n²)?** Yes. For n at least one, n is at most n². The looser upper bound is valid. Giving Θ(n) communicates the stronger result when you can justify both sides.

**Why can a growing list have cheap appends if some appends copy everything?** Imagine a list that doubles its capacity each time it fills. Across n appends, the earlier copies cost 1 + 2 + 4 and so on, less than 2n in total. Adding n writes still gives linear total work and constant amortized work per append.

#### Practice

For each exercise, write the sequence of costs for eight elements first. Then replace eight with n. For the merge exercise, assume each level combines all n elements and each recursive call halves its input.

| Practice | Difficulty | One-line hint |
|---|---|---|
| Count halving steps | Easy | Track the shrinking argument. |
| Triangular visits | Easy | Sum row lengths. |
| Doubling batches | Medium | Sum a geometric series. |
| Recursive merge cost | Medium | Count work per level. |
| Repeated expansion analysis | Hard | Charge copies to earlier insertions. |

## 02 Arrays

Imagine a shop recording its net change in orders each day. A positive number means more orders came in than were cancelled. The manager wants the strongest uninterrupted stretch of days, even in a bad week. This is the maximum subarray problem. It makes a good interview question because one small decision at each array position can replace a search over every pair of dates.

**Must-know** · Contiguous indexed data, running best or overwrite in place.

#### Core idea

An array gives each element a numbered position. In a fixed-width array, the address of element i is the starting address plus i times the slot size. That explains why jumping straight to a known position takes constant time. A Python list stores references in its slots, so the objects they point to can live separately.

An index tells you where to look. The harder question is which earlier positions you still need. Suppose yesterday's best stretch ending **on that day** had a negative sum. Adding it to today's number would give less than taking today alone. You can forget that stretch and every worse stretch that also ended yesterday.

If yesterday's best ending was positive, extend it. If it was zero, starting fresh and extending produce the same sum. The tie matters if the manager also wants dates.

#### How it works

Use the changes `[4, -6, 3, 5, -2]`. Each row considers two legal ways to end a nonempty stretch today. The first day has no previous stretch to extend.

| Today | Extend | Best ending here | Best so far |
|---|---|---|---|
| 4 | — | 4 | 4 |
| -6 | -2 | -2 | 4 |
| 3 | 1 | 3 | 4 |
| 5 | 8 | 8 | 8 |
| -2 | 6 | 6 | 8 |

After the loss of six, the best ending is negative but the best answer is still four. On day three, starting at three beats extending to one. Days three and four together give eight. The final loss leaves an ending of six. Returning that last ending would erase the best stretch.

Kadane’s state is the best sum ending exactly here. Either start fresh or extend the previous subarray.  
Keep a separate answer because the optimum may end earlier.

#### Worked example

```python
def best_sum(a):
    end = best = a[0]
    for i in range(1, len(a)):
        end = max(a[i], end + a[i])
        best = max(best, end)
    return best
```

**Cost** · O(n) time, O(1) space for nonempty input.  
**Watch for** · Initializing to zero incorrectly permits an empty answer on all-negative data.

The first assignment gives both variables a real one-day stretch. At the top of each iteration, `end` describes a stretch ending at the previous index. The first update makes it describe the current index. The second update asks whether that ending improves the answer anywhere in the prefix scanned so far.

Why does this cover every possibility? Any nonempty stretch ending at i either contains only i or contains i and a contiguous stretch ending at i − 1. Adding the same number to two earlier sums preserves their order. Only the larger earlier sum can help. This argument also works when today's number is negative.

Here is a version that returns the dates as zero-based indices, with the right end excluded so you can use them directly in a Python slice.

```python
def best_span(a):
    if not a:
        raise ValueError("at least one day required")
    end = best = a[0]
    start = left = 0
    right = 1
    for i in range(1, len(a)):
        if end < 0:
            start = i
            end = a[i]
        else:
            end += a[i]
        if end > best:
            best = end
            left, right = start, i + 1
    return best, left, right

days = [4, -6, 3, 5, -2]
score, lo, hi = best_span(days)
assert score == best_sum(days) == 8
assert days[lo:hi] == [3, 5]
assert best_span([-7, -2, -5]) == (-2, 1, 2)
```

The variable `start` can change each time a new candidate begins. Save a separate copy in `left` only when the record improves. Otherwise a later restart could attach the wrong date to an earlier score. Using a strict improvement keeps the earliest finishing optimum. Extending on zero keeps the earlier start for that finish.

#### Complexity and trade-offs

There is a fixed amount of work per position. Returning two indices avoids copying the winning slice. The last example creates a slice only to test the result. For a live feed, update the same running values whenever a new day arrives.

Prefix sums are useful when many requests specify both endpoints in advance. They give a range sum by subtraction after one preprocessing pass. Trying every pair of endpoints would still take quadratic time. Here the endpoints themselves are unknown, and the running ending is enough.

#### Common mistakes and edge cases

- **Skipping losses.** Selecting 4, 3 and 5 would give 12, but it skips a day. That solves a different problem.
- **Empty input.** The original function expects at least one item. The second function makes that contract explicit with an error.
- **One day or tied days.** Try `[0]` and `[0, 2, -2, 2]`. The second input returns the first two positions under the stated tie rule.

#### Interview questions

| Interview question | Short answer |
|---|---|
| Index lookup? | O(1) in a Python list. |
| Middle insertion? | O(n) shifts. |
| Subarray versus subsequence? | Only the former must be contiguous. |
| Why keep two values? | A locally bad ending can follow a global optimum. |
| Recover bounds? | Track candidate start on restart and snapshot it on improvement. |

**Could we stop as soon as the running sum becomes negative?** No. We can discard that candidate, but a better stretch can start at the very next position. In the trace, quitting after the second day would miss the answer.

**What changes if the stretch must last exactly three days?** Keep the sum of the last three values. As each new value enters, subtract the one leaving. Compare only complete windows. The freedom to restart after a loss no longer exists.

#### Practice

Write down what your variables mean before coding. For Move Zeroes, describe the prefix you have already written. For Product Except Self, decide which partial result can live in the output array.

| Practice | Difficulty | One-line hint |
|---|---|---|
| Move Zeroes | Easy | Write nonzeros in order. |
| Best Time to Buy and Sell Stock | Easy | Track the cheapest earlier price. |
| Maximum Subarray | Medium | Restart when the previous sum hurts. |
| Product Except Self | Medium | Accumulate products from both directions. |
| First Missing Positive | Hard | Use valid values as home indices. |

## 03 Strings

Should a search for a saved label find it when the user changes the capitalization or adds a space? The answer depends on what the label means. A search box might ignore those differences. An exact file name comparison might need to preserve them. In a string interview question, deciding what counts as equal is often the most important part of the solution.

**Must-know** · Compare text, extract tokens or build an output incrementally.

#### Core idea

Think of a string as a sequence of text units. In Python, indexing a string gives you a single Unicode code point as a string. What looks like one character on screen can consist of multiple code points. That difference matters when you index, count, reverse or compare text.

Take a palindrome checker. A palindrome reads the same in both directions under your chosen rules. With literal comparison, the capital letter and punctuation in `Top, spot!` matter. For a phrase puzzle, we might want to ignore both. We can turn each input into a comparison form first and keep the original for display.

Our first rule ignores case, punctuation and spaces but keeps letters and digits. Python's `casefold()` is intended for comparing text without case distinctions. It can expand one code point into several. For example, the German letter ß folds to two letters, ss. That is one reason to define the transformation before choosing an indexing strategy.

#### How it works

Trace `Top, spot!` through the pipeline. Read the intermediate results carefully. The comma and space disappear only during filtering.

| Step | Value |
|---|---|
| Original | Top, spot! |
| Case fold | top, spot! |
| Keep letters and numbers | topspot |
| Reverse | topspot |

The first and last letters match, then the two o's, then the two p's. The middle s pairs with itself. For `Top, stop!`, the filtered text is `topstop`. The first t and final p disagree immediately. A useful test set includes both examples because the same punctuation appears in each.

Choose whether equality is literal, normalized or case-insensitive. Build pieces then join once.  
This example compares only alphanumeric characters after case folding.

#### Worked example

```python
def palindrome(s):
    t = ''.join(c for c in s.casefold() if c.isalnum())
    return t == t[::-1]
```

**Cost** · O(n) time and space including the reversed copy.  
**Watch for** · Code points and displayed characters can differ. Agree on Unicode normalization first.

The generator visits each folded code point. The filter keeps it only when `isalnum()` succeeds. Joining with an empty separator builds one string without inserting spaces. The slice with a step of minus one then creates a reversed string. Equality checks the entire result, including its length.

There is a subtle case. The letter é can be stored as one code point or as an e followed by a combining acute accent. Both can look the same. The accent alone fails the alphanumeric filter. If one end uses the combined spelling and the other uses two code points, the original checker can keep é at one end and plain e at the other.

If the requirement says those spellings should agree, normalize before filtering. NFC is a Unicode normalization form that combines code points into a single character where a canonical composition exists.

```python
from unicodedata import normalize

def phrase_key(text):
    folded = normalize("NFC", text).casefold()
    folded = normalize("NFC", folded)
    return "".join(c for c in folded if c.isalnum())

def same_backwards(text):
    key = phrase_key(text)
    left, right = 0, len(key) - 1
    while left < right:
        if key[left] != key[right]:
            return False
        left += 1
        right -= 1
    return True

mixed = "é e\u0301"
assert not palindrome(mixed)
assert same_backwards(mixed)
assert same_backwards("Top, spot!")
assert not same_backwards("Top, stop!")
assert phrase_key("Straße") == "strasse"
```

Here `\u0301` represents the combining accent. The second normalization handles the output of case folding. At each pass through the loop, all pairs outside the two indices have already matched. A mismatch settles the question immediately. When the indices meet or cross, no unchecked pair remains.

#### Complexity and trade-offs

For the original function, filtering, building and reversing the text take linear work under the usual bounded character-operation model. The second comparison examines at most half as many pairs as there are characters in the prepared key. It avoids allocating a reversed copy, though building and normalizing the key still takes memory. Measure preprocessing separately if your application compares the same labels repeatedly. You can cache a key for each label and update it when the label changes.

If the problem guarantees plain ASCII input, two pointers can skip punctuation in the original string and compare one letter at a time with constant working space. Extending that shortcut to unrestricted text can break comparisons when a single character expands.

#### Common mistakes and edge cases

- **No letters or digits.** Both functions accept `"!!!"` as a palindrome. A form that requires a meaningful label should reject an empty key separately.
- **Accents.** Normalizing é does not turn it into e. Ignoring accents would be another rule. Some scripts also depend on marks the filter discards.
- **Positions in the original.** A match at index five of a filtered key can refer to a different position in the original. Keep a mapping if the interface must highlight a match.

#### Interview questions

| Interview question | Short answer |
|---|---|
| Can strings mutate? | No, transformations create new values. |
| Why join? | Repeated rebuilding can be quadratic. |
| Substring cost? | Usually O(k) to copy k characters. |
| Empty palindrome? | True under this definition. |
| When use a trie? | Many queries sharing prefixes. |

**Would lowercasing alone handle every case-insensitive comparison?** No. For example, lowercasing Straße leaves ß in place while lowercasing STRASSE gives strasse. Case folding brings those two spellings together.

**Can two different labels have the same comparison key?** Yes. Under these rules, `A-12` and `a12` both become `a12`. A search index can store both original records under that key. Replacing one with the other would lose information.

#### Practice

For each exercise, specify whether case, punctuation and repeated letters matter. Try an empty string, a single character and a repeated character before using longer inputs. For the window problem, use a target containing two copies of the same letter.

| Practice | Difficulty | One-line hint |
|---|---|---|
| Valid Palindrome | Easy | Agree on allowed characters. |
| Longest Common Prefix | Easy | Stop at the first differing column. |
| Group Anagrams | Medium | Canonicalize each word. |
| Longest Palindromic Substring | Medium | Expand around odd and even centers. |
| Minimum Window Substring | Hard | Track missing multiplicities. |

## 04 Hashing

**Must-know** · Need fast membership, counts, grouping or a complement.

Store information about earlier items. Query before inserting so an item cannot pair with itself.  
The map returns indices as well as existence.

```python
def two_sum(a, target):
    seen = {}
    for i, x in enumerate(a):
        if target-x in seen:
            return seen[target-x], i
        seen[x] = i
    return None
```

**Cost** · Expected O(n) time, O(n) space. Severe collisions can make time quadratic.  
**Watch for** · A set loses positions and counts. Duplicate keys overwrite earlier values.

| Interview question | Short answer |
|---|---|
| Collision? | Different keys share a hash or bucket. |
| Equal keys requirement? | Equal keys must hash equally. |
| Why no list keys? | Mutable lists lack a stable hash. |
| Need earliest index? | Use setdefault. |
| When prefer sorting? | Ordered results or limited hash storage. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Two Sum | Easy | Look for a complement first. |
| Contains Duplicate | Easy | Stop on repeated membership. |
| Longest Consecutive Sequence | Medium | Start only where the predecessor is absent. |
| Subarray Sum Equals K | Medium | Count earlier prefixes. |
| Substring Concatenation | Hard | Slide by word length per alignment. |

## 05 Two pointers

**Must-know** · Sorted pair, partition, compaction or a cycle.

On sorted values, a too-small pair rules out the left value with every remaining partner.  
Discard a whole set of candidates on each move.

```python
def pair(a, t):
    l, r = 0, len(a)-1
    while l < r:
        s = a[l]+a[r]
        if s == t: return l, r
        if s < t: l += 1
        else: r -= 1
    return None
```

**Cost** · O(n) time, O(1) space on sorted input.  
**Watch for** · Sorting changes original indices. Preserve them if required.

| Interview question | Short answer |
|---|---|
| Why l < r? | Require distinct positions. |
| Duplicates? | Skip equal runs when reporting unique value pairs. |
| Same-direction use? | Slow writes while fast scans. |
| Fast and slow use? | Cycle detection or middle node. |
| Unsorted alternative? | Hash complements. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Reverse String | Easy | Swap ends inward. |
| Remove Sorted Duplicates | Easy | Keep a write boundary. |
| 3Sum | Medium | Fix one sorted value. |
| Container With Most Water | Medium | Move the shorter wall. |
| Trapping Rain Water | Hard | Resolve the side with the smaller bound. |

## 06 Sliding window

**Must-know** · Longest or shortest contiguous segment under a maintainable rule.

Expand right and repair violations by moving left. For unique characters, jump past the last duplicate.  
The left edge never moves backward, even if a previous occurrence lies outside the window.

```python
def longest_unique(s):
    last, l, best = {}, 0, 0
    for r, c in enumerate(s):
        l = max(l, last.get(c, -1)+1)
        last[c] = r
        best = max(best, r-l+1)
    return best
```

**Cost** · Expected O(n) time, O(distinct characters) space.  
**Watch for** · Sum-based shrinking needs monotonicity. Negative numbers can invalidate it.

| Interview question | Short answer |
|---|---|
| Fixed size update? | Add incoming and remove outgoing. |
| Why linear? | Each boundary advances at most n times. |
| Exact k distinct count? | At most k minus at most k−1. |
| Shortest valid window? | Record before shrinking a valid window. |
| Window maximum? | Use a decreasing deque of indices. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Maximum Average I | Easy | Carry a fixed-size sum. |
| Permutation in String | Medium | Compare frequency deficits. |
| Fruit Into Baskets | Medium | Keep two types. |
| Longest Repeating Character Replacement | Medium | Budget non-majority characters. |
| Sliding Window Maximum | Hard | Expire old indices first. |

## 07 Binary search

**Must-know** · Sorted positions or a false-to-true feasibility boundary.

Search the half-open interval [lo, hi). Keep the first possible answer when the predicate succeeds.  
Return n if no value reaches the target.

```python
def lower_bound(a, x):
    lo, hi = 0, len(a)
    while lo < hi:
        m = (lo+hi)//2
        if a[m] < x: lo = m+1
        else: hi = m
    return lo
```

**Cost** · O(log n) time, O(1) space.  
**Watch for** · Check bounds and equality before treating the insertion point as a match.

| Interview question | Short answer |
|---|---|
| Upper bound? | First value strictly above x. |
| Duplicate count? | Upper minus lower bound. |
| Why m+1? | m was ruled out, so progress is guaranteed. |
| Search on answer? | Binary search a monotone decision function. |
| Insertion in a list? | O(n) shifting despite logarithmic search. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Search Insert Position | Easy | Find the first sufficient index. |
| Square Root | Easy | Search the largest feasible integer. |
| Find First and Last Position | Medium | Use both bounds. |
| Koko Eating Bananas | Medium | Search feasible speed. |
| Median of Two Sorted Arrays | Hard | Partition the shorter array. |

## 08 Prefix sums

**Must-know** · Many range sums or subarrays with exact total, including negatives.

With P[0]=0, sum on [l,r) equals P[r]−P[l]. For target k, each earlier P[r]−k forms a valid start.  
Count matches before storing the current prefix.

```python
def count_sum(a, k):
    freq, s, ans = {0: 1}, 0, 0
    for x in a:
        s += x
        ans += freq.get(s-k, 0)
        freq[s] = freq.get(s, 0)+1
    return ans
```

**Cost** · Expected O(n) time, O(n) space.  
**Watch for** · Omitting the zero seed loses solutions starting at index zero.

| Interview question | Short answer |
|---|---|
| Range query after preparation? | O(1) with a prefix array. |
| Why counts? | Multiple starts can have the same prefix. |
| Frequent updates? | Consider Fenwick trees. |
| Range increments? | Mark boundaries in a difference array. |
| Longest matching segment? | Keep earliest index per prefix. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Running Sum | Easy | Carry one total. |
| Pivot Index | Easy | Compare left sum to remaining sum. |
| Contiguous Array | Medium | Convert zero to −1. |
| Range Sum 2D | Medium | Use inclusion–exclusion. |
| Count of Range Sum | Hard | Count prefix differences during merge. |

## 09 Sorting

**Must-know** · Need ordering, grouped ties or a sweep.

Sorting can turn global comparisons into local checks. Python’s stable key sort preserves original order on exact ties.  
For descending score then ascending name, negate only the score.

```python
def rank(rows):
    return sorted(rows, key=lambda r: (-r["score"], r["name"]))
```

**Cost** · O(n log n) worst-case time for bounded keys, O(n) space.  
**Watch for** · Reversing an entire tuple reverses every tie-break too.

| Interview question | Short answer |
|---|---|
| Stable sort? | Equal keys preserve input order. |
| Merge sort? | O(n log n), usually linear array workspace. |
| Quicksort worst case? | Quadratic with persistently extreme pivots. |
| Elementary sorts? | Insertion shifts, selection picks minima, bubble swaps neighbors. |
| Counting sort? | O(n+range) for bounded integer keys. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Merge Sorted Array | Easy | Fill from the back. |
| Height Checker | Easy | Compare with sorted order. |
| Sort Colors | Medium | Maintain three regions. |
| Largest Number | Medium | Compare concatenation orders. |
| Count Smaller After Self | Hard | Count during indexed merges. |

## 10 Recursion

**Must-know** · A smaller instance has the same structure.

Define the result for a base case, reduce the input and combine once. Halving an exponent avoids duplicate recursive calls.  
The example assumes an integer exponent n ≥ 0.

```python
def power(x, n):
    if n == 0: return 1
    half = power(x, n//2)
    return half*half*(x if n%2 else 1)
```

**Cost** · O(log(n+1)) multiplications and stack depth for positive n, ignoring integer growth.  
**Watch for** · Calling the same half twice creates a branching tree. Python limits recursion depth.

| Interview question | Short answer |
|---|---|
| Base case? | A direct answer that terminates descent. |
| Stack space? | Maximum active depth, not all calls. |
| Tail-call optimization in Python? | Do not rely on it. |
| Repeated states? | Memoize if the answers are reusable. |
| Deep inputs? | Use iteration or an explicit stack. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Sum of Digits | Easy | Strip the last digit. |
| Reverse Linked List | Easy | Return the new head. |
| Power Function | Medium | Reuse the squared half. |
| K-th Grammar Symbol | Medium | Trace parent positions. |
| Expression Evaluation | Hard | Recurse on nested groups. |

## 11 Backtracking

**Must-know** · Need every valid choice sequence or a constrained arrangement.

Choose, recurse and undo. Prune only if no descendant can succeed.  
For subsets, increasing indices avoid permutations.

```python
def subsets(a):
    out, path = [], []
    def visit(i):
        out.append(path.copy())
        for j in range(i, len(a)):
            path.append(a[j])
            visit(j+1)
            path.pop()
    visit(0)
    return out
```

**Cost** · O(n·2ⁿ) time and output, O(n) working space for n distinct items.  
**Watch for** · Appending path itself stores references to one mutable object.

| Interview question | Short answer |
|---|---|
| Repeated values? | Sort and skip same-depth duplicates. |
| Permutations? | Track used positions. |
| Reuse a candidate? | Recurse at the same index with a terminating bound. |
| Backtracking versus DP? | Enumerate paths versus reuse state answers. |
| Pruning proof? | Every discarded continuation must be impossible. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Binary Strings of Length n | Easy | Choose one bit per level. |
| Subsets II | Medium | Skip sibling duplicates. |
| Permutations | Medium | Mark indices in use. |
| Combination Sum | Medium | Track remaining total. |
| N-Queens | Hard | Reserve columns and both diagonals. |

## 12 Linked lists

**Must-know** · Nodes connected by references, head changes or hidden cycles.

For reversal, retain a reversed prefix and an untouched suffix. Save the next node before changing the link.  
A dummy node simplifies deletion and merging near the head.

```python
def reverse(head):
    prev = None
    while head:
        nxt = head.next
        head.next = prev
        prev, head = head, nxt
    return prev
```

**Cost** · O(n) time, O(1) space on an acyclic list.  
**Watch for** · Losing the next pointer disconnects the suffix. Return the new head.

| Interview question | Short answer |
|---|---|
| Random access? | O(n) traversal. |
| Known predecessor deletion? | O(1). |
| Cycle check? | Fast and slow references meet inside a cycle. |
| Middle? | Move one pointer twice as fast. |
| Find cycle entry? | Reset one to head after meeting and advance both by one. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Reverse Linked List | Easy | Save next before rewiring. |
| Merge Two Sorted Lists | Easy | Build from a dummy head. |
| Linked List Cycle II | Medium | Use the meeting point. |
| Remove Nth From End | Medium | Keep a fixed gap. |
| Reverse Nodes in k-Group | Hard | Confirm a full group first. |

## 13 Stacks

**Must-know** · Last unresolved item should be handled first.

A stack holds pending work. For next greater values, keep unresolved indices with nonincreasing values.  
A larger arrival resolves every smaller item at the top.

```python
def next_greater(a):
    out, st = [None]*len(a), []
    for i, x in enumerate(a):
        while st and a[st[-1]] < x:
            out[st.pop()] = x
        st.append(i)
    return out
```

**Cost** · O(n) time and space. Each index enters and leaves at most once.  
**Watch for** · Strictly greater excludes equal values. Store indices when distance matters.

| Interview question | Short answer |
|---|---|
| Python stack? | List append and pop. |
| Bracket validation? | Match each closer to the latest opener. |
| Min stack? | Store the running minimum per depth. |
| Postfix operand order? | Pop right before left. |
| Why monotonic? | Resolved candidates never need another comparison. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Valid Parentheses | Easy | Match the top opener. |
| Next Greater Element I | Easy | Resolve waiting values. |
| Daily Temperatures | Medium | Store indices. |
| Min Stack | Medium | Track prefix minima. |
| Largest Rectangle in Histogram | Hard | Pop when a bar ends. |

## 14 Queues and deques

**Must-know** · FIFO processing, moving extremes or work at both ends.

Maintain decreasing candidate values with increasing indices. Expire stale indices at the front.  
A newer, larger value dominates an older smaller value for all future windows.

```python
from collections import deque
def maxima(a, k):
    q, out = deque(), []
    for i, x in enumerate(a):
        while q and q[0] <= i-k: q.popleft()
        while q and a[q[-1]] <= x: q.pop()
        q.append(i)
        if i+1 >= k: out.append(a[q[0]])
    return out
```

**Cost** · O(n) time, O(k) extra space for 1 ≤ k ≤ n, excluding output.  
**Watch for** · List pop(0) shifts remaining elements. Values alone obscure expiration.

| Interview question | Short answer |
|---|---|
| Why deque? | Constant-time operations at both ends. |
| LIFO versus FIFO? | Newest versus oldest first. |
| Window maximum location? | Front of decreasing deque. |
| Queue via stacks? | Transfer only when the output stack empties. |
| Amortized dequeue there? | O(1) per operation across a sequence. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Queue Using Stacks | Easy | Separate inbox and outbox. |
| Recent Calls | Easy | Evict outdated events. |
| Design Circular Queue | Medium | Track size and head. |
| Reveal Cards Increasing | Medium | Simulate index rotations. |
| Shortest Subarray at Least K | Hard | Maintain increasing prefix candidates. |

## 15 Heaps

**Must-know** · Repeated minimum, streaming top-k or merging sorted sources.

For the k largest values keep a min-heap of size k. Its root is the weakest winner.  
Replace the root only when a better value arrives.

```python
from heapq import heappush, heapreplace
def kth_largest(a, k):
    h = []
    for x in a:
        if len(h) < k: heappush(h, x)
        elif x > h[0]: heapreplace(h, x)
    return h[0]
```

**Cost** · O(n log(k+1)) time, O(k) space for 1 ≤ k ≤ n.  
**Watch for** · A heap is partially ordered. Tied priorities may trigger comparison of non-orderable payloads.

| Interview question | Short answer |
|---|---|
| Peek? | O(1). |
| Push and pop? | O(log n). |
| Build from a list? | Heapify in O(n). |
| Tie-break? | Add an increasing sequence number. |
| Running median? | Balance lower and upper heaps. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Last Stone Weight | Easy | Negate values for a max-heap. |
| Kth Largest in a Stream | Easy | Bound the heap size. |
| Top K Frequent | Medium | Count then select. |
| Reorganize String | Medium | Hold the previous choice out briefly. |
| Merge k Sorted Lists | Hard | Keep one head per list. |

## 16 Trees

**Must-know** · Hierarchical nodes with left and right subproblems.

Postorder combines child answers before returning to the parent. A node can join two downward paths but can extend only one upward.  
Here height counts nodes and diameter counts edges.

```python
def diameter(root):
    best = 0
    def height(node):
        nonlocal best
        if node is None: return 0
        l, r = height(node.left), height(node.right)
        best = max(best, l+r)
        return 1+max(l, r)
    height(root)
    return best
```

**Cost** · O(n) time, O(h) call stack for height h.  
**Watch for** · A longest path may avoid the root. A skewed tree can hit Python’s recursion limit.

| Interview question | Short answer |
|---|---|
| Preorder use? | Visit parent before descendants, useful for copying. |
| Inorder? | Left, node, right. |
| Postorder? | Children before parent. |
| Level order? | BFS with a queue. |
| Common ancestor cue? | Targets split across child subtrees or one is the ancestor. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Maximum Depth | Easy | Return one plus child maximum. |
| Diameter of Binary Tree | Easy | Combine both heights. |
| Level Order Traversal | Medium | Process one queue width. |
| Lowest Common Ancestor | Medium | Propagate nonempty matches. |
| Binary Tree Maximum Path Sum | Hard | Discard negative child gains. |

## 17 Binary search trees

**Must-know** · An ordered tree supports eliminating a whole subtree per comparison.

Each descendant must satisfy every inherited bound. Validate a strict BST by carrying an open interval.  
A node’s local parent comparison alone is insufficient.

```python
def valid(node, lo=None, hi=None):
    if node is None: return True
    x = node.val
    if lo is not None and x <= lo: return False
    if hi is not None and x >= hi: return False
    return valid(node.left, lo, x) and valid(node.right, x, hi)
```

**Cost** · Validation O(n) time and O(h) stack. Search and insertion O(h) time.  
**Watch for** · Establish a duplicate policy. A BST need not be balanced.

| Interview question | Short answer |
|---|---|
| Balanced height? | O(log n). |
| Worst height? | O(n). |
| Inorder result? | Strictly increasing under this policy. |
| Delete two-child node? | Replace with successor then remove its old occurrence. |
| Fast rank queries? | Maintain subtree sizes. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Search in a BST | Easy | Discard one side. |
| Minimum BST Difference | Easy | Compare consecutive inorder values. |
| Validate BST | Medium | Carry global bounds. |
| Kth Smallest in BST | Medium | Stop on the kth inorder visit. |
| Recover a BST | Hard | Locate inorder inversions. |

## 18 Graph BFS

**Must-know** · Fewest edges, spreading in rounds or nearest source on an unweighted graph.

BFS visits by increasing distance. Mark on enqueue to keep each vertex out of the queue after first discovery.  
Seed multiple sources at distance zero for simultaneous spread.

```python
from collections import deque
def distances(g, start):
    d, q = {start: 0}, deque([start])
    while q:
        u = q.popleft()
        for v in g.get(u, ()):
            if v not in d:
                d[v] = d[u]+1
                q.append(v)
    return d
```

**Cost** · O(V+E) time, O(V) space on adjacency lists.  
**Watch for** · A visited node has minimum hop count, which need not be minimum weighted cost.

| Interview question | Short answer |
|---|---|
| Recover a path? | Store a predecessor at discovery. |
| Unreachable vertex? | Absent from d. |
| Disconnected graph? | Start again from each unseen vertex. |
| Matrix representation? | O(V²) scanning. |
| Weights zero and one? | Use 0–1 BFS with a deque. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Find Path Exists | Easy | Mark on enqueue. |
| Flood Fill | Easy | Explore matching neighbors. |
| Rotting Oranges | Medium | Seed all rotten cells. |
| Open the Lock | Medium | Treat combinations as nodes. |
| Word Ladder | Hard | Build one-edit neighbor buckets. |

## 19 Graph DFS

**Must-know** · Reachability, components, cycles or finishing order.

DFS pursues one branch before returning. Use a stack when paths can be long.  
For a directed cycle distinguish active ancestors from completed vertices.

```python
def reachable(g, s):
    seen, stack = {s}, [s]
    while stack:
        u = stack.pop()
        for v in g.get(u, ()):
            if v not in seen:
                stack.append(v)
                seen.add(v)
    return seen
```

**Cost** · O(V+E) time, O(V) extra space.  
**Watch for** · This simple stack computes reachability. Finishing times require entry and exit events.

| Interview question | Short answer |
|---|---|
| Directed back edge? | An edge to a currently active ancestor. |
| Undirected simple cycle? | Seen neighbor other than parent. |
| Count undirected components? | Launch once per unseen vertex. |
| Shortest path guarantee? | No. |
| When iterative? | Unknown depth or a low recursion limit. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Find Center of Star | Easy | Inspect shared endpoints. |
| Island Perimeter | Easy | Count exposed sides. |
| Number of Islands | Medium | Mark a whole component. |
| Clone Graph | Medium | Map originals before following edges. |
| Critical Connections | Hard | Track low-link values. |

## 20 Dynamic programming

**Must-know** · Overlapping subproblems and a small state describing future choices.

Write state meaning, base cases, transition and evaluation order before compressing memory.  
For nonadjacent rewards, either skip this item or add it to the answer two positions back.

```python
def max_reward(a):
    prev2 = prev1 = 0
    for x in a:
        prev2, prev1 = prev1, max(prev1, prev2+x)
    return prev1
```

**Cost** · O(n) time and O(1) space when skipping every item is allowed.  
**Watch for** · For 0/1 knapsack iterate capacities downward to avoid reusing an item.

| Interview question | Short answer |
|---|---|
| Memoization? | Cache recursive results. |
| Tabulation? | Fill states in dependency order. |
| Typical time? | States times work per state. |
| 2D example? | LCS on two prefix lengths. |
| Reconstruct choices? | Keep decisions or recover from the full table. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Climbing Stairs | Easy | Combine the two previous states. |
| Min Cost Climbing Stairs | Easy | Choose either previous step. |
| Coin Change | Medium | Initialize unreachable sums to infinity. |
| Longest Increasing Subsequence | Medium | Track best tails by length. |
| Edit Distance with Costs | Hard | Compare insertion, deletion and replacement. |

## 21 Greedy algorithms

**Must-know** · A local choice appears safe and leaves a smaller instance.

For maximum count of nonoverlapping positive-length intervals, choose earliest finish. Swap the first interval of an optimum for that choice.  
It ends no later, so all later choices still fit.

```python
def max_count(intervals):
    end, count = float("-inf"), 0
    for s, t in sorted(intervals, key=lambda p: p[1]):
        if s >= end:
            end, count = t, count+1
    return count
```

**Cost** · O(n log n) time and O(n) sorted-copy space.  
**Watch for** · This proof fails for weighted benefits. Touching endpoints are allowed here.

| Interview question | Short answer |
|---|---|
| Proof methods? | Exchange or staying ahead. |
| Greedy versus DP? | Commit when safe, otherwise compare alternatives. |
| Coin counterexample? | For 1,3,4 and amount 6, two 3s beat 4+1+1. |
| Why not earliest start? | A long first interval can block many. |
| Weighted variant? | DP with predecessor lookup. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Assign Cookies | Easy | Satisfy the least demanding first. |
| Lemonade Change | Easy | Preserve small bills. |
| Jump Game | Medium | Track farthest reach. |
| Non-overlapping Intervals | Medium | Maximize kept meetings. |
| Candy | Hard | Enforce constraints from both directions. |

## 22 Matrices

**Must-know** · Grid neighbors, 2D boundaries or transformations.

Use row and column consistently. For clockwise square rotation, transpose then reverse each row.  
Swapping only above the diagonal prevents undoing earlier swaps.

```python
def rotate(a):
    n = len(a)
    for r in range(n):
        for c in range(r+1, n):
            a[r][c], a[c][r] = a[c][r], a[r][c]
    for row in a: row.reverse()
```

**Cost** · O(n²) time and O(1) extra space for a square matrix with distinct rows.  
**Watch for** · Negative indices wrap in Python. Rectangular rotation changes dimensions.

| Interview question | Short answer |
|---|---|
| Grid BFS cost? | O(rows × columns) for fixed neighbor count. |
| Flatten position? | row × width + column. |
| Spiral trap? | Check remaining bounds before reverse passes. |
| Aliased rows? | Construct each row separately. |
| Sorted grid shortcut? | Start top-right when rows and columns increase. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Transpose Matrix | Easy | Swap coordinates. |
| Reshape Matrix | Easy | Map flat indices. |
| Rotate Image | Medium | Transpose then reverse. |
| Spiral Matrix | Medium | Shrink four boundaries. |
| Maximal Rectangle | Hard | Convert rows into histograms. |

## 23 Intervals

**Must-know** · Ranges intersect, combine or compete for a resource.

Sort by start and retain the largest endpoint in the current merged run.  
For closed intervals equality is overlap.

```python
def merge(intervals):
    ans = []
    for l, r in sorted(intervals):
        if ans and l <= ans[-1][1]:
            ans[-1][1] = max(r, ans[-1][1])
        else: ans.append([l, r])
    return ans
```

**Cost** · O(n log n) time, O(n) space.  
**Watch for** · For half-open intervals that only touch, use strict comparison if adjacency must remain separate.

| Interview question | Short answer |
|---|---|
| Intersection endpoints? | Maximum start and minimum end. |
| Why max end? | Nested intervals cannot shrink coverage. |
| Minimum rooms? | Sweep starts and finishes or use a min-heap. |
| Tied events? | Process end first for half-open ranges. |
| Two sorted lists? | Advance the one ending earlier. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Attend All Meetings | Easy | Check consecutive ends. |
| Merge Intervals | Medium | Extend only overlapping runs. |
| Insert Interval | Medium | Copy disjoint sides. |
| Interval List Intersections | Medium | Discard the earlier finish. |
| Employee Free Time | Hard | Find gaps in merged coverage. |

## 24 Topological sort

**Good-to-know** · Dependencies mandate a valid execution order.

Kahn’s algorithm removes zero-indegree vertices and releases their outgoing constraints.  
A nonempty remainder means some cycle prevents completion.

```python
from collections import deque
def topo(g):
    deg = [0]*len(g)
    for edges in g:
        for v in edges: deg[v] += 1
    q = deque(i for i, d in enumerate(deg) if d == 0)
    out = []
    while q:
        u = q.popleft()
        out.append(u)
        for v in g[u]:
            deg[v] -= 1
            if deg[v] == 0: q.append(v)
    return out if len(out) == len(g) else None
```

**Cost** · O(V+E) time, O(V) space for vertices 0 through V−1.  
**Watch for** · Define edges prerequisite → dependent. Include isolated vertices.

| Interview question | Short answer |
|---|---|
| Unique order? | Only one available choice at every step in a DAG. |
| DFS alternative? | Reverse finish order after checking for cycles. |
| Can undirected graphs use it? | Requires directed constraints. |
| Are all blocked nodes cyclic? | Some are only downstream. |
| Lexicographic minimum? | Use a min-heap of available nodes. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Verify a Course Plan | Easy | Compare endpoint positions. |
| Course Schedule | Medium | Count processed nodes. |
| Course Schedule II | Medium | Record the removal order. |
| Parallel Courses | Medium | Process the current frontier together. |
| Alien Dictionary | Hard | Use first differences and reject invalid prefixes. |

## 25 Dijkstra’s algorithm

**Good-to-know** · Minimum path cost with nonnegative edge weights.

Extract the least tentative distance, then relax outgoing edges. A later improvement leaves a stale heap entry.  
Skip stale entries before scanning neighbors.

```python
from heapq import heappush, heappop
def shortest(g, s):
    d, h = {s: 0}, [(0, s)]
    while h:
        cost, u = heappop(h)
        if cost != d[u]: continue
        for v, w in g.get(u, ()):
            alt = cost+w
            if alt < d.get(v, float("inf")):
                d[v] = alt
                heappush(h, (alt, v))
    return d
```

**Cost** · O((V+E) log(E+2)) time, O(V+E) space for lazy heap entries.  
**Watch for** · Assumes comparable vertex IDs on ties. Negative edges invalidate the finalization argument.

| Interview question | Short answer |
|---|---|
| When stop for a target? | On its first nonstale pop. |
| Unit weights? | BFS. |
| Negative edges? | Bellman–Ford if appropriate, checking negative cycles. |
| Relaxation? | Replace a distance with a shorter route. |
| Recover route? | Update predecessors on improvements. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Verify Route Cost | Easy | Sum the specified edges. |
| Network Delay Time | Medium | Check all nodes are reached. |
| Path With Minimum Effort | Medium | Relax the maximum edge on a path. |
| Maximum Probability Path | Medium | Maximize products of probabilities. |
| Minimum Weighted Subgraph | Hard | Combine forward and reverse distances. |

## 26 Bit manipulation

**Good-to-know** · Pairs cancel, subsets fit a mask or flags toggle independently.

XOR cancels equal values. To count set bits, clear the lowest active bit on each pass.  
Python integers need an explicit width for fixed-width signed tasks.

```python
def popcount(x):
    if x < 0: raise ValueError("expected nonnegative")
    n = 0
    while x:
        x &= x-1
        n += 1
    return n
```

**Cost** · O(set bits) word operations and O(1) words for fixed-width values.  
**Watch for** · Negative Python integers can keep the loop running forever without the guard.

| Interview question | Short answer |
|---|---|
| Test bit i? | Use (x >> i) & 1. |
| Set bit? | OR with 1 shifted by i. |
| Toggle bit? | XOR with its mask. |
| Power of two? | Positive and x AND (x−1) equals zero. |
| Two equal XOR terms? | Zero. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Single Number | Easy | XOR the input. |
| Counting Bits | Easy | Reuse the right-shifted count. |
| Sum Without Plus | Medium | Separate carry and sum. |
| Single Number III | Medium | Partition by a differing bit. |
| Minimum XOR Sum | Hard | Memoize the used indices mask. |

## 27 Tries

**Optional** · Many prefix searches or words sharing starting characters.

Store an edge per character and mark word endings separately. A traversable prefix need not be an inserted word.  
Use a sentinel that cannot be a character.

```python
def insert(root, word):
    node = root
    for c in word:
        node = node.setdefault(c, {})
    node[None] = True

def contains(root, word):
    node = root
    for c in word:
        if c not in node: return False
        node = node[c]
    return None in node
```

**Cost** · Expected O(L) time, O(L) new nodes on insertion, O(1) lookup workspace.  
**Watch for** · Removing a word must preserve shared prefixes and longer words.

| Interview question | Short answer |
|---|---|
| Root represents? | Empty prefix. |
| Empty word? | Mark the root. |
| Memory cost? | Distinct prefixes plus per-node maps. |
| Autocomplete cost? | Find prefix then traverse relevant descendants. |
| Exact lookup only? | A hash set is often simpler. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Count Prefix Matches | Easy | Walk the requested prefix. |
| Implement Trie | Medium | Separate prefix and end marker. |
| Replace Words | Medium | Stop at first terminal root. |
| Word Dictionary | Medium | Branch on wildcard. |
| Word Search II | Hard | Prune paths absent from the trie. |

## 28 Union-find

**Optional** · Repeated connectivity queries while adding undirected edges.

Represent each set by a root. Merge smaller trees under larger ones and shorten paths during lookup.  
A failed merge detects a redundant edge.

```python
class DSU:
    def __init__(self, n):
        self.p, self.sz = list(range(n)), [1]*n
    def find(self, x):
        while self.p[x] != x:
            self.p[x] = self.p[self.p[x]]
            x = self.p[x]
        return x
    def union(self, x, y):
        x, y = self.find(x), self.find(y)
        if x == y: return False
        if self.sz[x] < self.sz[y]: x, y = y, x
        self.p[y] = x
        self.sz[x] += self.sz[y]
        return True
```

**Cost** · O(n) setup and space, O(α(n)) amortized per operation with both optimizations.  
**Watch for** · Component sizes are meaningful at roots. Ordinary DSU cannot undo arbitrary deletions.

| Interview question | Short answer |
|---|---|
| Same component? | Compare representatives. |
| Count sets? | Start at n, decrement on successful union. |
| Path compression? | Move nodes toward roots during find. |
| Kruskal use? | Accept edges joining different components. |
| Directed reachability? | Use directed graph traversal instead. |

| Practice | Difficulty | One-line hint |
|---|---|---|
| Undirected Path Exists | Easy | Compare representatives. |
| Number of Provinces | Medium | Union connected cities. |
| Redundant Connection | Medium | Return a failed union. |
| Accounts Merge | Medium | Union shared email owners. |
| Swim in Rising Water | Hard | Activate cells by increasing elevation. |
