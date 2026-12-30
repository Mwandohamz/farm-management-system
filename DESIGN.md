# Farm Management System — Design Explanation

This explains, in plain language, how the system is put together and
why it's built the way it is — written so you can walk through any
part of it confidently if asked.

## 1. The big picture

The whole program is one idea: **everything on a farm is either an
Animal or a Crop, and both are a kind of FarmEntity.** Once that's
true, a lot of the rest falls out naturally:

```
FarmEntity (abstract)
 ├── Animal (abstract)         implements Sellable
 │    ├── Cow
 │    ├── Chicken
 │    └── Sheep
 └── Crop (abstract)           implements Sellable
      ├── Wheat
      ├── Corn
      └── Vegetables

Farm            -- has many Animals, Crops, a food store, a profit total
FarmManager     -- has many Farms (by name)
Action/ActionType -- a FarmEntity *has a* list of these (its history)
```

## 2. Where each required OOP concept actually lives

**Abstraction & Inheritance** — `FarmEntity` is `abstract`: you can
never create a bare `FarmEntity`, only a concrete thing like `Cow` or
`Wheat`. It holds what's common to *everything* on the farm: an id, a
name, a stock count, and a history. `Animal` and `Crop` are also
abstract — they add what's common to *their* branch only (feeding and
sound for animals; growing and harvesting for crops), but still don't
know their own product or price. Only the six concrete leaf classes
(`Cow`, `Chicken`, `Sheep`, `Wheat`, `Corn`, `Vegetables`) are complete.

**Polymorphism** — `produce()` is declared once in `FarmEntity` and
means something different in each leaf class: a `Cow` returns `"Milk"`,
a `Wheat` returns `"Grain"`. Likewise `makeSound()` is one method name
with six different cries hiding behind it, and `harvestYield()` /
`yieldPerProduction()` let each subclass decide its own numbers without
`Farm` ever needing an `if (crop instanceof Wheat)` check anywhere.

**Encapsulation** — every field in every class is `private`. The only
way in or out is through a getter, or through a method that validates
first: `setName()` rejects a blank name, `Animal.feed()` rejects an
amount that isn't greater than zero, `Crop.harvest()` refuses to run
unless the crop is actually mature — these are the exact two examples
the brief itself gives.

**Interfaces** — `Sellable` is a one-method contract: `sell(int
quantity)`. Both `Animal` and `Crop` implement it, but they share the
actual selling logic by calling a protected helper,
`FarmEntity.sellFromStock()`, so the validation (positive quantity,
not more than what's in stock) and the profit math only exist in one
place.

**Composition** — a `FarmEntity` *has a* `List<Action>`, it isn't a
list itself. Every feed, harvest, and sale appends one `Action`
(action type + date + quantity) to that list, which is what the farm
report prints back out per entity.

**Exception handling** — three custom checked exceptions, each tied to
one specific failure:
- `InvalidQuantityException` — a number the user gave doesn't make
  sense (feeding a non-positive amount, selling zero/negative, or
  selling more than is in stock).
- `InsufficientFoodException` — thrown by `Farm.feedAnimal()` when the
  **farm's shared food store** doesn't have enough to cover the feed
  request. This is deliberately a farm-level resource, not a per-animal
  one — see the design decision below.
- `CropNotMatureException` — thrown by `Crop.harvest()` when the crop
  hasn't finished growing yet.

All three are caught in `Main`'s menu loop and printed as a friendly
"Action failed: ..." message rather than crashing the program — you
can see this happen three separate times in `sample-console-output.txt`
(lines ~85, ~113, ~172, ~284), plus the day-simulation bonus feature
catching `InsufficientFoodException` per-animal so one hungry animal
doesn't stop the whole simulated day.

## 3. Design decisions worth knowing (in case you're asked "why?")

- **Food is a farm resource, not a per-animal one.** The brief's own
  example is "feeding with insufficient food" — that's a statement
  about the *farm* running low on feed, not about an individual
  animal's biology. So `Farm` holds one `foodInventory` number that
  every `feedAnimal()` call draws down, restocked via a "Restock farm
  food" menu option. This keeps the exception meaningful and testable.
- **Feeding and producing are one user action.** The brief lists "Feed
  animals" as the only animal-side action (there's no separate
  "collect produce" step listed), so feeding a `Cow` successfully also
  immediately calls its `produce()` and adds milk to its stock — mirrors
  how `Crop.harvest()` both validates and yields product in one call.
- **IDs are assigned by one static counter in `FarmEntity`.** Every
  animal and crop, farm-wide, gets a unique id starting at 1001,
  satisfying the bonus "static counters for generating unique IDs"
  without each subclass needing its own counter.
- **`FarmManager` owns multiple named `Farm`s** (a `Map<String,
  Farm>`), satisfying the bonus "manage multiple farms." The console's
  "Create / switch farm" option lets you move between them; profits and
  food inventories are tracked separately per farm.
- **Prices and yields are illustrative, in Zambian Kwacha (ZMW)** since
  that's the context of the brief: e.g. milk at ZMW 15/litre, 10 litres
  per feeding for a cow. These numbers aren't meant to be realistic
  farm economics — they're just concrete enough to make `sell()` and
  the profit total demonstrable.
- **A crop resets after harvest** (growth days back to 0, immature
  again) so the same `Wheat` object can be grown and harvested more
  than once across a longer simulation — relevant to the "simulate days
  passing" bonus.

## 4. How a few key operations flow, start to finish

**Feeding a cow:**
`Main` reads the id and amount → `Farm.feedAnimal(id, amount)` → checks
`amount` against `foodInventory` (→ `InsufficientFoodException` if
short) → `animal.feed(amount)` validates `amount > 0` (→
`InvalidQuantityException` if not) and logs a `FEED` action →
`foodInventory` is reduced → `animal.produce()` adds to that animal's
stock and returns the product name → `Main` prints the sound and the
result.

**Harvesting a crop:**
`Main` reads the crop id → `Farm.harvestCrop(id)` → `Crop.harvest()`
checks `isMature()` (→ `CropNotMatureException` if not) → adds
`harvestYield()` units to stock, logs a `HARVEST` action, resets
growth → returns `produce()`'s product label.

**Selling anything:**
`Main` reads an id and quantity → `Farm.sell(id, quantity)` finds
whichever `Animal` or `Crop` owns that id → calls its `sell(quantity)`
(the `Sellable` method) → which delegates to
`FarmEntity.sellFromStock()` → validates quantity (→
`InvalidQuantityException` if non-positive or more than stock),
deducts stock, logs a `SELL` action, and returns `quantity * unitPrice`
as profit, which `Farm` adds to its running total.

## 5. Project layout

```
src/main/java/com/goldenlay/farm/
├── Main.java                  entry point / console menu
├── model/
│   ├── FarmEntity.java        abstract base: id, name, stock, selling, history
│   ├── Animal.java            abstract: feed(), makeSound(), produce()
│   ├── Crop.java              abstract: grow(), harvest(), produce()
│   ├── animals/{Cow,Chicken,Sheep}.java
│   └── crops/{Wheat,Corn,Vegetables}.java
├── interfaces/Sellable.java
├── actions/{Action,ActionType}.java
├── exceptions/{InsufficientFoodException,CropNotMatureException,InvalidQuantityException}.java
└── manager/{Farm,FarmManager}.java
```
