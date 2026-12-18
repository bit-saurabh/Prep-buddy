# 08 · Aptitude and communication

[Outline](OUTLINE.md) · 15 topics · 75 interview questions

**Paper first.** Write the base, units and target before substituting numbers. Use the Python examples as arithmetic checks. For spoken questions, replace bracketed prompts with your own verified experiences. Use the suggested timings as practice targets.

[01 Percentages, profit and loss](#01-percentages-profit-and-loss) · [02 Ratios, proportions and averages](#02-ratios-proportions-and-averages) · [03 Time and work](#03-time-and-work) · [04 Time, speed and distance](#04-time-speed-and-distance) · [05 Simple and compound interest](#05-simple-and-compound-interest) · [06 Probability](#06-probability) · [07 Permutations and combinations](#07-permutations-and-combinations) · [08 Logical reasoning](#08-logical-reasoning) · [09 Data interpretation](#09-data-interpretation) · [10 Self-introduction](#10-self-introduction) · [11 Project pitch](#11-project-pitch) · [12 Behavioral answers](#12-behavioral-answers) · [13 HR questions](#13-hr-questions) · [14 Number systems](#14-number-systems) · [15 Thinking aloud](#15-thinking-aloud)

## 01 Percentages, profit and loss

**Must-know** · Percent more, discount, markup or recovery to the original value.

Change % = 100 × (new−old)/old. Profit % uses cost as the denominator. Discount % uses marked price.  
Successive changes multiply. ₹1,000 up 20% then down 20% gives ₹960, a 4% loss.

```python
def final_price(base, changes):
    for percent in changes:
        base *= 1+percent/100
    return base
```

**Cost** · O(k) time for k changes, O(1) working space.  
**Watch for** · Percent and percentage points differ. Recovering a 20% drop requires 25% growth. Zero base has no ordinary relative change.

| Interview question | Short answer |
|---|---|
| ₹800 after 20% discount, original? | ₹800/0.8 = ₹1,000. |
| Cost 500, sale 600, profit? | 20% of cost. |
| Successive discounts 10% and 20%? | 28% overall. |
| 40% to 50%? | 10 points or 25% relative. |
| A is 25% above B. B below A? | 20%. |

## 02 Ratios, proportions and averages

**Must-know** · Divide a total, mix concentrations or combine group means.

For ratio a:b, split total T as Ta/(a+b) and Tb/(a+b). Weighted mean = Σwx/Σw.  
20 students average 60 and 30 average 80. Combined mean = (1,200+2,400)/50 = 72.

```python
def weighted_mean(groups):
    numerator = denominator = 0
    for mean, count in groups:
        numerator += mean*count
        denominator += count
    if denominator <= 0: raise ValueError("empty groups")
    return numerator/denominator
```

**Cost** · O(n) time, O(1) space for n groups with nonnegative counts.  
**Watch for** · Do not average two means without their group sizes. Keep measurement units consistent.

| Interview question | Short answer |
|---|---|
| Split 840 in 3:4? | 360 and 480. |
| a:b=2:3 and b:c=6:5? | 4:6:5. |
| Replace 40 with 55 in five values? | Mean rises by 3. |
| Mix equal volumes of 10% and 30%? | 20% assuming additive volumes. |
| How much 40% in 10% to reach 20%? | One part 40% to two parts 10%. |

## 03 Time and work

**Must-know** · Workers cooperate, a pipe leaks or one person leaves early.

Take total work as one. A worker finishing in d days contributes 1/d per day. Add rates for simultaneous work and subtract loss rates.  
A takes 6 days and B takes 12. Together they finish in 1/(1/6+1/12) = 4 days.

```python
from fractions import Fraction
def work_time(days, leak=Fraction(0)):
    rate = sum((Fraction(1, d) for d in days), Fraction(0)) - leak
    return 1/rate if rate > 0 else None
```

**Cost** · O(n) rational operations, O(1) live accumulators. Integer sizes can grow.  
**Watch for** · Add rates only over shared time intervals. A nonpositive net rate cannot finish the job.

| Interview question | Short answer |
|---|---|
| A takes 10 days, B takes 15, together? | 6 days. |
| After two days together? | One third complete. |
| Twice the efficiency? | Half the solo time. |
| Fill in 4 hours and drain in 12? | 6 hours net. |
| Five equal workers need 8 days. Ten workers? | 4 days if productivity scales linearly. |

## 04 Time, speed and distance

**Must-know** · Travel legs, overtaking, train crossings or round trips.

Time = distance/speed. Relative speeds add in opposite directions and subtract in the same direction. Convert km/h to m/s by multiplying by 5/18.  
Average speed = total distance / total time. Equal distances at 30 and 60 km/h average 40 km/h.

```python
def average_speed(legs):
    distance = hours = 0
    for km, speed in legs:
        distance += km
        hours += km/speed
    return distance/hours
```

**Cost** · O(n) time and O(1) space for positive-speed legs and positive total duration.  
**Watch for** · Use the arithmetic mean only for equal times. Include stoppage time if the question asks for the complete journey.

| Interview question | Short answer |
|---|---|
| 72 km/h in m/s? | 20. |
| 150 m train passes a pole at 15 m/s? | 10 seconds. |
| Same train and 300 m platform? | 30 seconds. |
| Opposing trains at 40 and 50 km/h? | 90 km/h relative. |
| Equal-distance shortcut? | 2ab/(a+b). |

## 05 Simple and compound interest

**Must-know** · An aptitude question asks for interest earned or accumulated amount.

For principal P, annual decimal rate r and years t, simple interest = Prt. Compounded m times yearly, amount = P(1+r/m)^(mt).  
₹1,000 at 10% annually for two years earns ₹200 simple or ₹210 compounded annually.

```python
def interest(principal, annual_pct, years, periods=1):
    r = annual_pct/100
    simple = principal*r*years
    compound = principal*((1+r/periods)**(periods*years)-1)
    return simple, compound
```

**Cost** · O(1) calculator operations and space for fixed-precision inputs.  
**Watch for** · Amount includes principal. Interest excludes it. Match period count and rate. Assume complete periods unless a convention is given.

| Interview question | Short answer |
|---|---|
| 10% nominal semiannual rate per period? | 5%. |
| Effective yearly rate there? | 10.25%. |
| Annual CI minus SI over two years? | Pr². |
| Simple interest doubles money in 8 years, rate? | 12.5% yearly. |
| Find original from compounded amount? | Divide by the growth factor. |

## 06 Probability

**Must-know** · At least one event, conditional information or repeated draws.

P(A or B)=P(A)+P(B)−P(A and B). P(A given B)=P(A and B)/P(B) for positive P(B). Independent probabilities multiply for intersections.  
At least one head in three fair independent tosses = 1−(1/2)³ = 7/8.

```python
from math import prod
def at_least_one(independent_probs):
    return 1-prod(1-p for p in independent_probs)
```

**Cost** · O(n) time and O(1) floating-point workspace.  
**Watch for** · Mutually exclusive positive-probability events cannot be independent. Without replacement, update the denominator.

| Interview question | Short answer |
|---|---|
| Two sixes in two fair rolls? | 1/36. |
| At least one six? | 11/36. |
| Two red from 3 red and 2 blue without replacement? | 3/5 × 2/4 = 3/10. |
| Fair die is even. Chance above 3? | 2/3. |
| Bayes’ rule? | P(A given B) = P(B given A)P(A)/P(B). |

## 07 Permutations and combinations

**Must-know** · Count committees, arrangements, selections or repeated symbols.

Choose r from n distinct objects with C(n,r)=n!/[r!(n−r)!]. Order them with P(n,r)=n!/(n−r)!.  
Choosing two of five gives 10 teams, or 20 assignments if the two roles differ.

```python
from math import comb, perm, factorial
teams = comb(5, 2)
roles = perm(5, 2)
arrangements = factorial(5)//(factorial(2)*factorial(2))  # LEVEL
```

**Cost** · A fixed count of library calls here. Big-integer time and space grow with operand size.  
**Watch for** · Check whether repetition is allowed, positions are distinct and leading zero is valid.

| Interview question | Short answer |
|---|---|
| Arrange LEVEL? | 5!/(2!2!) = 30. |
| Choose 3 from 8? | 56. |
| Four-digit PIN allowing repetition and leading zero? | 10,000. |
| Seat five distinct people around a circle? | 24 if rotations coincide and reflections differ. |
| Two particular people adjacent in a line of five? | 2 × 4! = 48. |

## 08 Logical reasoning

**Must-know** · Ordering, quantified statements or a sequence with hidden structure.

Turn clues into constraints, draw slots and reject contradictions before guessing. To check “must be true,” search for a valid counterexample.  
If A precedes B and C, configurations ABC and ACB both work. B before C is possible but not forced.

```python
from itertools import permutations
def valid_orders(people, before):
    for order in permutations(people):
        pos = {p: i for i, p in enumerate(order)}
        if all(pos[a] < pos[b] for a, b in before):
            yield order
```

**Cost** · O(n!·(n+c)) worst-case time and O(n) working space for c reusable constraints and distinct people.  
**Watch for** · Use enumeration only for small cases. “All A are B” does not imply “all B are A.”

| Interview question | Short answer |
|---|---|
| A implies B, B is false? | A must be false. |
| A implies B, B is true? | A remains unknown. |
| 2,6,12,20, next by n(n+1)? | 30. |
| What disproves a universal claim? | One counterexample. |
| How test uniqueness? | Find a second distinct valid arrangement or rule one out. |

## 09 Data interpretation

**Must-know** · Compare categories, interpret chart scales or recover missing totals.

Read units, period and denominator first. Separate absolute growth from growth rate. CAGR over t positive intervals is (end/start)^(1/t)−1.  
From 100 to 121 over two years, CAGR is 10%. From 500 to 550, absolute growth is higher but total growth is only 10%.

```python
def summarize(values):
    first, last = values[0], values[-1]
    years = len(values)-1
    return last-first, 100*(last/first-1), 100*((last/first)**(1/years)-1)
```

**Cost** · O(1) time and space for equally spaced yearly observations with positive endpoints and at least two values.  
**Watch for** · Three yearly observations span two intervals. A chart with a truncated axis can exaggerate small differences.

| Interview question | Short answer |
|---|---|
| 25 of 200 is what share? | 12.5%. |
| Share rises 20% to 24%? | 4 percentage points. |
| Pie slice for 30%? | 108 degrees. |
| Revenue doubles, units unchanged? | Average revenue per unit doubles. |
| Missing baseline from 120 after 20% growth? | 100. |

## 10 Self-introduction

**Must-know** · “Tell me about yourself.” Start with present focus, one proof and a reason for this role.

Prepare 30, 60 and 90 seconds. Add a decision at 60 seconds and a trade-off or learning at 90.  
For software roles lead with problem-solving, for full-stack use EduQuest, and for AI use a retrieval or evaluation decision you can defend.

> “I’m a final-year student focused on [role]. I work mainly in Python and JavaScript. In [project], I owned [specific contribution] and checked it by [evidence]. That taught me [lesson]. I’m interested in this role because [specific responsibility].”

**Cost** · 30–90 seconds aloud. Algorithmic time and space are inapplicable.  
**Watch for** · Avoid reciting every tool or taking sole credit for team work. Replace every bracket with a verified detail.

| Interview question | Short answer |
|---|---|
| Why software engineering? | I like turning a user problem into a feature I can verify, such as [example]. |
| Why full-stack? | I enjoy tracing one interaction from the UI through the API to the stored result. |
| Why AI? | I want to measure when a model helps and when simpler rules work better. |
| Your strongest skill? | I would choose [skill] because I used it to solve [problem]. |
| What are you learning? | I’m improving [gap] by [specific repeated practice and feedback]. |

## 11 Project pitch

**Must-know** · “Walk me through a project.” The interviewer wants one defensible decision.

Use problem → ownership → data flow → alternative → evidence → limitation. Draw the happy path and one failure path.  
Possible anchors are EduQuest authentication, Tracer embeddings and GitHub integration, CodeLens AI analysis or Daily Brew retrieval costs.

> “[User] needed [outcome]. I owned [boundary]. The request moves from [A] through [B] to [C]. We chose [approach] over [alternative] because [constraint]. I verified [result] using [method]. The main limitation is [risk].”

**Cost** · 60–90 seconds. State the complexity of the actual bottleneck separately.  
**Watch for** · Do not invent usage numbers or confuse projected savings with actual charges. State what you measured and what remains hypothetical.

| Interview question | Short answer |
|---|---|
| What did you personally build? | I owned [specific piece]. [Collaborator] handled [other piece]. |
| Hardest issue? | I reproduced [symptom], isolated [cause] and verified [fix]. |
| Why this stack? | It fit [constraint] and cost us [trade-off]. |
| Scale to 100k users? | I would first estimate active concurrency, profile the bottleneck and load-test the change. |
| What would you change? | I would address [observed limitation] and measure [outcome]. |

## 12 Behavioral answers

**Must-know** · “Tell me about a time…” Use one event with a specific action.

STAR means situation, task, action and result. Spend most time on your choices and evidence. Close with what changed in later work.  
A result can be a corrected assumption or prevented error when you lack a numeric metric.

> “During [situation], I was responsible for [task]. I first [diagnostic step]. I chose [action] because [reason]. We observed [evidence]. Since then I [changed practice].”

**Cost** · About 75 seconds, with roughly half on action. Algorithmic complexity is inapplicable.  
**Watch for** · Avoid blaming teammates or claiming a perfect outcome. Preserve the distinction between your action and the team result.

| Interview question | Short answer |
|---|---|
| Teamwork example? | I clarified [shared contract], coordinated [handoff] and checked [integration]. |
| Disagreement? | We compared [options] against [criterion] and agreed on [decision]. |
| Failure? | I missed [risk], corrected [impact] and added [prevention]. |
| Fast learning? | I used [resource], built [small example] and validated it with [feedback]. |
| Initiative? | I noticed [repeated problem], proposed [small change] and measured [effect]. |

## 13 HR questions

**Must-know** · A recruiter asks about motivation, fit or constraints.

Answer directly, give one true example and connect it to the position. For practical constraints be clear about availability, location and compensation expectations.  
Adapt sample answers to the actual job description and your circumstances.

> “The role emphasizes [responsibility]. In [project], I practised that by [action]. I can contribute [specific skill] and want to grow in [area]. How will you assess the first three months?”

**Cost** · 20–45 seconds per answer. Algorithmic complexity is inapplicable.  
**Watch for** · Avoid invented company facts and promises about relocation or joining dates that you cannot keep.

| Interview question | Short answer |
|---|---|
| Why hire you? | I can connect [role requirement] to [project evidence] and explain how I verified it. |
| Strength and weakness? | My strength is [example]. I’m working on [real gap] through [habit]. |
| Where in three years? | I want to own a feature from design through monitoring and review others’ work responsibly. |
| Open to relocation? | My actual availability is [cities and timing]. Could you clarify the work arrangement? |
| Questions for us? | What problem would I own first, and how does the team review junior engineers’ work? |

## 14 Number systems

**Good-to-know** · Divisibility, repeated cycles or grouping without leftovers.

HCF or GCD is the largest common divisor. For positive integers, LCM × GCD = a × b. Repeated remainders reduce GCD to a smaller equivalent problem.  
GCD(18,24)=6. LCM(18,24)=72.

```python
def gcd(a, b):
    a, b = abs(a), abs(b)
    while b:
        a, b = b, a % b
    return a
```

**Cost** · O(log(min(a,b)+1)) remainder steps for positive inputs and O(1) accumulator space under word arithmetic.  
**Watch for** · Use GCD for the largest equal group size and LCM for the earliest shared recurrence. Handle zeros explicitly in LCM.

| Interview question | Short answer |
|---|---|
| Divisible by 9? | Digit sum is divisible by 9. |
| Divisible by 11? | Alternating digit sum is a multiple of 11. |
| GCD of consecutive integers? | 1. |
| Last digit of 2¹⁰? | 4, from the four-step cycle. |
| Two alarms every 6 and 8 minutes? | Together again after 24 minutes. |

## 15 Thinking aloud

**Good-to-know** · An interviewer asks you to solve a problem live or changes a constraint.

Restate the contract. Ask about input scale, order, duplicates and mutation. Give a baseline, identify repeated work, state an invariant, implement and trace.  
For two-sum, describe the earlier-values map before writing code.

> “I’ll assume [constraint]. The direct approach costs [baseline]. We repeat [work], so I’ll store [state]. Before each iteration [invariant]. I’ll trace [ordinary case] and [boundary], then summarize time and auxiliary space.”

**Cost** · Budget 2 minutes to clarify, 3 to plan, 10 to code and 5 to trace in a 20-minute round. Adapt to the interviewer.  
**Watch for** · Do not narrate every keystroke. Explain the next decision. If stuck, surface a smaller example and the exact missing step.

| Interview question | Short answer |
|---|---|
| What if no answer exists? | I’ll agree on a sentinel or error before coding. |
| What if memory is tight? | I’ll compare the storage saved against extra time or input mutation. |
| How use a hint? | I’ll restate how it changes my invariant and retry the example. |
| How debug aloud? | I’ll trace the first state that contradicts the expected result. |
| How close? | I’ll give complexity, assumptions, boundary behavior and one remaining limitation. |
