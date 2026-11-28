# workOS

How software gets built. Technology-specific rules live in Ruleset skills. For new work, the preferred language is Kotlin, tested with JUnit.

## Test-driven development

Every line of production code is written in response to a failing test: red, then green, then assess refactoring, in small increments that each leave the codebase working.

- Tests drive through the `tdd` skill. For test data and coverage, load `testing` as well.
- At every green step, load `refactoring` and assess before writing the next test.
- Test behaviour through the public interface. Tests use the real schemas and types, never redefined copies.

## Code style

Functional, immutable and self-documenting:

- Immutable data and small pure functions.
- Early returns or composition in place of nested conditionals.
- Names and structure that explain themselves, so code carries no comments.
- Options objects in place of long positional parameter lists.
- Collection operations (`map`, `filter`, `reduce`) in place of loops.
- Strict typing: no escape hatches such as `any` or unchecked casts.

## Duplication

DRY means knowledge, not code. Merge code that expresses the same business concept and would change together. Keep code separate when it only looks alike but would evolve independently, even if it is structurally identical.

## Commits

Each commit waits for the owner's approval.
