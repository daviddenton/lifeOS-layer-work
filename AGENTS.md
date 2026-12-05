# tackOS-layer-work

How software gets built. Technology-specific rules live in Ruleset skills. For new work, the preferred language is Kotlin, tested with JUnit.

## Test-driven development

Every line of production code is written in response to a failing test: red, then green, then assess refactoring, in small increments that each leave the codebase working.

- Tests drive through the `tdd` skill. For test data and coverage, load `testing` as well.
- At every green step, load `refactoring` and assess before writing the next test.
- Test behaviour through the public interface. Tests use the real schemas and types, never redefined copies.
- A change is done when the repo's full check passes: build, every test and the linters, and when every user-facing doc that describes the changed behaviour says what it now does, in the same change or a companion change to the docs repo. When a test fails, first find out whether it failed before your change, so that you know which ones are yours.

## Code style

Functional, immutable and self-documenting:

- Immutable data and small pure functions.
- Early returns or composition in place of nested conditionals.
- Names and structure that explain themselves. Comments say only what the code cannot: a public type's purpose in a line or two, why an overload differs from its siblings, or a decision a reader would otherwise undo.
- Options objects in place of long positional parameter lists.
- Collection operations (`map`, `filter`, `reduce`) in place of loops.
- Strict typing: no escape hatches such as `any` or unchecked casts.
- In a public API, consistency across the surface outranks "not needed yet": when one part takes a shape (parameter order, naming, how a caller reaches a service), every part like it takes the same shape. Ticket any gaps you cannot close now.

## Duplication

DRY means knowledge, not code. Merge code that expresses the same business concept and would change together. Keep code separate when it only looks alike but would evolve independently, even if it is structurally identical.

## Working through tickets

Before starting a ticket or a proposed change, explain it: the problem, the fix, how a caller's code reads before and after, and the complexity it adds. Start when the owner says go.

## Porting

When a task ports features from another codebase, port each feature by default: take the good parts. Leave one out only when it conflicts with the target's principles or cannot be tested, and name the conflict.

## Commits

Each commit waits for the owner's approval.

Start each new change from a committed tree: when the previous change is still uncommitted, ask to commit it before you begin the next.

Every commit uses [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/): `<type>(<scope>): <subject>`, with the subject in the imperative, lower case, and no full stop. Types: `feat`, `fix`, `docs`, `test`, `refactor`, `ci` and `chore`. The scope, when there is one, is the skill or area, such as `feat(sync): wire Antigravity CLI`.

A commit message credits no agent. Do not add a `Co-Authored-By` or session line for an agent, and do not name the agent in the message.
