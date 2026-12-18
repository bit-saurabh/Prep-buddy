# 02 · OOP and design patterns

[Outline](OUTLINE.md) · 13 topics · 65 interview questions

Choose by what changes. **Creation** → Factory or Builder. **Compatibility** → Adapter. **Extra behavior** → Decorator. **Variable algorithm** → Strategy. **Multiple listeners** → Observer. **Replayable request** → Command. Cost refers to the operation shown, independent of the design pattern’s name.

[01 Classes and objects](#01-classes-and-objects) · [02 Encapsulation and abstraction](#02-encapsulation-and-abstraction) · [03 Inheritance and polymorphism](#03-inheritance-and-polymorphism) · [04 SOLID](#04-solid) · [05 Factory](#05-factory) · [06 Strategy](#06-strategy) · [07 Observer](#07-observer) · [08 Low-level design](#08-low-level-design) · [09 Singleton](#09-singleton) · [10 Builder](#10-builder) · [11 Decorator](#11-decorator) · [12 Adapter](#12-adapter) · [13 Command](#13-command)

**Reference links** · [Classes](https://docs.python.org/3/tutorial/classes.html) · [Abstract interfaces](https://docs.python.org/3/library/abc.html) · [Wrappers](https://docs.python.org/3/library/functools.html)

## 01 Classes and objects

**Must-know** · Decide what belongs to one object versus every instance.

A class defines behavior and defaults. Assign instance state in the initializer so independent objects do not share mutable data.  
A cart owns its line items, while the currency default can be shared.

```python
class Cart:
    currency = "INR"
    def __init__(self):
        self.items = []
    def add(self, item):
        self.items.append(item)
```

**Cost** · O(1) initialization, amortized O(1) add time and O(n) total list space.  
**Watch for** · A class-level list is shared. Assigning an instance attribute can shadow a class default.

| Interview question | Short answer |
|---|---|
| What is self? | The instance bound to a method. |
| Who creates the instance? | `__new__` creates it, `__init__` initializes it. |
| Class method? | Receives the class, useful for alternative constructors. |
| Static method? | Namespaced function without an implicit receiver. |
| How release files? | Use a context manager rather than relying on destruction timing. |

## 02 Encapsulation and abstraction

**Must-know** · Callers must use a capability without being able to break an invariant accidentally.

Abstraction exposes the useful operation. Encapsulation groups state and the code that protects it.  
A balance changes through validated operations.

```python
class Wallet:
    def __init__(self):
        self._balance = 0
    @property
    def balance(self):
        return self._balance
    def credit(self, amount):
        if type(amount) is not int or amount <= 0:
            raise ValueError("positive minor units required")
        self._balance += amount
```

**Cost** · O(1) time and space for bounded amounts.  
**Watch for** · An underscore is a convention. This object alone provides neither authorization nor transaction safety.

| Interview question | Short answer |
|---|---|
| Why a property? | Expose a readable value without a public setter. |
| Double underscore? | Name mangling reduces accidental overrides. |
| Abstraction example? | Pay without knowing gateway details. |
| Protect a list? | Return a copy or immutable view appropriate to the elements. |
| When use ABC? | Require a common abstract contract at instantiation. |

## 03 Inheritance and polymorphism

**Must-know** · Different implementations can answer the same call.

Polymorphism lets the caller depend on behavior. Inheritance reuses or specializes a type, while composition delegates to an owned collaborator.  
An alert can use any object supporting send.

```python
class Channel:
    def send(self, text):
        print(text)

class Inbox(Channel):
    def __init__(self):
        self.messages = []
    def send(self, text):
        self.messages.append(text)

def notify(channel, text):
    channel.send(text)
```

**Cost** · Inbox send takes amortized O(1) time and retains one reference per message.  
**Watch for** · Inheriting to reuse a method can introduce unsupported operations. Define success and failure semantics.

| Interview question | Short answer |
|---|---|
| Overriding? | Subclass supplies its own method. |
| Overloading in Python? | Repeated definitions replace earlier ones. Use defaults or dispatch. |
| Duck typing? | Compatible behavior without shared ancestry. |
| super()? | Delegates along the method resolution order. |
| Composition cue? | The collaborator can vary independently. |

## 04 SOLID

**Must-know** · A change in one requirement forces edits across unrelated code.

SRP separates reasons to change. OCP adds policies through extension. LSP preserves behavioral contracts.  
ISP keeps interfaces small. DIP makes high-level logic depend on abstractions supplied from outside.

```python
def invoice(lines, price, save):
    amount = sum(price(line) for line in lines)
    save(amount)
    return amount
```

**Cost** · O(n) time with constant pricing and save, O(1) extra space.  
**Watch for** · Separate calculation, storage and presentation when they change independently. Avoid an interface for every function.

| Interview question | Short answer |
|---|---|
| SRP violation? | One class computes tax and formats PDFs. |
| OCP repair? | Inject a pricing policy instead of editing a growing conditional. |
| LSP violation? | A replacement rejects inputs the base contract accepts. |
| ISP repair? | Split reader and writer capabilities. |
| DIP versus injection? | DIP is the dependency direction. Injection supplies collaborators. |

## 05 Factory

**Must-know** · Construction depends on configuration, provider or format.

A factory centralizes object selection and creation. The client receives a ready object through a common contract.  
A registry makes allowed options explicit.

```python
class JsonReader:
    def read(self, text):
        import json
        return json.loads(text)

def make_reader(kind):
    factories = {"json": JsonReader}
    if kind not in factories:
        raise ValueError(kind)
    return factories[kind]()
```

**Cost** · O(1) creation time and space here. Parsing costs depend on the document.  
**Watch for** · Do not instantiate every candidate before selection. Avoid a registry when one direct call suffices.

| Interview question | Short answer |
|---|---|
| Factory versus constructor? | Factory can choose a type. |
| Factory Method? | A subclass can customize a construction step. |
| Abstract Factory? | Creates related families of products. |
| Unknown key? | Reject explicitly or document a fallback. |
| Strategy difference? | Strategy varies execution, factory selects what to construct. |

## 06 Strategy

**Must-know** · Same operation, multiple interchangeable policies.

Pass the algorithm as a dependency. Keep orchestration stable while fees, sorting or scoring rules vary.  
Python functions often suffice as strategies.

```python
def total(subtotal, delivery_fee):
    return subtotal + delivery_fee(subtotal)

amount = total(500, lambda x: 0 if x >= 799 else 49)
```

**Cost** · O(1) time and space for this policy.  
**Watch for** · All policies must agree on units, inputs and whether they mutate state.

| Interview question | Short answer |
|---|---|
| Who chooses? | Caller or configuration at the boundary. |
| When avoid? | One tiny stable rule. |
| State pattern difference? | State often changes internally through transitions. |
| Test independently? | Exercise each policy on shared boundary cases. |
| Example in AI? | Swap retrieval scorers over the same candidate input. |

## 07 Observer

**Must-know** · Several subscribers should respond when a single event occurs.

The publisher owns subscriptions but delegates reactions. Snapshot listeners so additions or removals do not corrupt the current iteration.  
This version delivers synchronously.

```python
class Events:
    def __init__(self):
        self.listeners = set()
    def publish(self, event):
        for fn in tuple(self.listeners):
            fn(event)

events = Events()
events.listeners.add(print)
```

**Cost** · O(s) dispatch overhead and snapshot space plus subscriber work.  
**Watch for** · An exception stops later callbacks. Set order is unspecified. Remove abandoned listeners with discard.

| Interview question | Short answer |
|---|---|
| Why snapshot? | Safe iteration over current registrations. |
| Duplicate subscriptions? | Set semantics deduplicate equal callbacks. |
| Slow observer? | Queue work or set a budget. |
| Memory leak? | Publisher holds references to subscribers. |
| Pub-sub distinction? | A broker can decouple both location and time. |

## 08 Low-level design

**Must-know** · Asked to model a parking lot or a notification service.

Start with use cases, identity, ownership and illegal transitions. Define the public methods before choosing patterns.  
A parking lot owns occupancy. A notification service owns delivery policy and delegates to a channel.

```python
class Lot:
    def __init__(self, spots):
        self.free = set(spots)
        self.taken = {}
    def park(self, car):
        if car in self.taken or not self.free:
            raise ValueError("cannot allocate")
        self.taken[car] = self.free.pop()
        return self.taken[car]
    def leave(self, car):
        self.free.add(self.taken.pop(car))
```

**Cost** · O(n) initialization and space, expected O(1) allocation and release.  
**Watch for** · Set pop chooses an arbitrary spot. Nearest-space selection needs another structure. Shared allocation needs atomicity.

| Interview question | Short answer |
|---|---|
| Parking invariant? | Every spot is either free or assigned once. |
| Vehicle sizes? | Partition availability by compatible class. |
| Payment extension? | Separate fee calculation from ticket lifecycle. |
| Notification flow? | Validate recipient, choose channel, record outcome. |
| Prevent duplicate sends? | Persist a stable delivery key and coordinate retries with provider support. |

## 09 Singleton

**Good-to-know** · Several callers need a single shared resource within a defined scope.

A module-level object provides a simple shared instance. Decide whether scope means one process, one request or one tenant.  
This configuration object is created at import time.

```python
class Settings:
    def __init__(self):
        self.mode = "offline"

settings = Settings()
```

**Cost** · O(1) time and space for this configuration.  
**Watch for** · This provides one shared reference per loaded module, without preventing other instances. It cannot coordinate multiple processes.

| Interview question | Short answer |
|---|---|
| Main risk? | Hidden mutable dependencies. |
| How isolate callers? | Inject a settings object. |
| Lazy creation? | Delay until first use and synchronize if identity matters. |
| Across replicas? | Use an external coordination mechanism. |
| When useful? | Read-only configuration with a clear lifecycle. |

## 10 Builder

**Good-to-know** · Construction has many optional steps or cross-field constraints.

A builder accumulates choices and validates once at build time. The returned snapshot should survive later changes to the builder.  
Use plain keyword arguments for simple cases.

```python
class Query:
    def __init__(self):
        self.fields = []
    def select(self, field):
        self.fields.append(field)
        return self
    def build(self):
        if not self.fields: raise ValueError("empty selection")
        return tuple(self.fields)
```

**Cost** · Amortized O(1) add, O(n) build time and space.  
**Watch for** · Returning the internal list leaks subsequent edits. A tuple still contains references to its elements.

| Interview question | Short answer |
|---|---|
| Why return self? | Fluent chaining. |
| Where validate? | Local constraints immediately, global ones at build. |
| Factory difference? | Single selection versus staged assembly. |
| Thread safe? | Use an independent builder per request. |
| Immutable output? | Use immutable field values too. |

## 11 Decorator

**Good-to-know** · Add timing, caching or access checks without editing the wrapped function.

Decorators wrap behavior behind the same call signature. Use wraps to retain metadata.  
A finally block records time even on exceptions.

```python
from functools import wraps
from time import perf_counter

def timed(fn):
    @wraps(fn)
    def call(*args, **kwargs):
        start = perf_counter()
        try:
            return fn(*args, **kwargs)
        finally:
            print(perf_counter()-start)
    return call
```

**Cost** · For fixed arguments, O(1) wrapper work and space plus function and output I/O.  
**Watch for** · A synchronous wrapper around an async function can measure coroutine creation rather than completion.

| Interview question | Short answer |
|---|---|
| Order of @a above @b? | Equivalent to a(b(fn)). |
| Why return the result? | Preserve caller behavior. |
| What does wraps preserve? | Name, documentation and a wrapped reference among other metadata. |
| Parameterized decorator? | Return a decorator from an outer function. |
| Proxy distinction? | A proxy often controls access to a substitute. |

## 12 Adapter

**Good-to-know** · A useful external service exposes an incompatible interface.

An adapter translates input, output and errors at the integration boundary. Keep the rest of the domain independent of provider naming.  
Here the caller uses seconds and the client expects milliseconds.

```python
class ClientAdapter:
    def __init__(self, client):
        self.client = client
    def read(self, key, timeout_s):
        return self.client.fetch(key, timeout_ms=round(1000*timeout_s))
```

**Cost** · O(1) conversion time and space plus provider work.  
**Watch for** · Validate units, minimum timeouts and absent values. Preserve meaningful failure categories.

| Interview question | Short answer |
|---|---|
| Adapter goal? | Interface compatibility. |
| Facade difference? | Facade simplifies a subsystem. |
| Decorator difference? | Decorator preserves a contract while adding behavior. |
| Where put conversions? | At the external boundary. |
| How verify? | Use a fake client and check translated calls and errors. |

## 13 Command

**Optional** · Actions must be queued, replayed or undone.

Represent a request as data plus execute and undo behavior. Save sufficient previous state to reverse one action.  
This example assumes one execution followed by one undo in stack order.

```python
class Rename:
    def __init__(self, obj, new):
        self.obj, self.new = obj, new
    def execute(self):
        self.old = self.obj.name
        self.obj.name = self.new
    def undo(self):
        self.obj.name = self.old
```

**Cost** · O(1) time and space per command for reference assignment, O(n) retained history.  
**Watch for** · Undo before execute is invalid. Undo after another edit may overwrite it. External actions may require compensation.

| Interview question | Short answer |
|---|---|
| Invoker? | Triggers or queues the command. |
| Receiver? | Object doing or receiving the work. |
| Redo? | Apply again from the restored state. |
| Durable queue? | Serialize intent and identifiers rather than process references. |
| Repeated delivery? | Use an idempotency key for a logical action. |
