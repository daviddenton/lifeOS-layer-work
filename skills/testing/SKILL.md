---
name: testing
description: Test data factories and coverage rules that extend tdd. Use when writing test data or factories, or when judging whether tests cover enough.
---

Extends the `tdd` skill, which owns the loop, seams and anti-patterns. This skill adds the owner's rules for test data and coverage; where the two differ, this one wins.

## Coverage

Every behaviour at an agreed seam is tested, including each edge and failure branch: the agreed seams get full coverage through behaviour. (`tdd` accepts "you can't test everything"; within a seam, the owner does not.) When coverage drops, ask which behaviour is untested, not which line.

Code behind a seam earns its coverage through the seam: a validator is covered by testing the operation it guards, never by calling it directly.

## Test data

Build test data with **factory functions**:

- Each returns a complete, valid object with sensible defaults, and takes overrides for only the fields a test cares about.
- Each validates through the real production schema or type, imported, so a schema change breaks the tests that depend on it.
- Factories compose: an order factory calls the item and customer factories.
- Every test builds its own data. Shared mutable setup (`let` + `beforeEach`, `lateinit` + `@BeforeEach`) leaks state between tests, so call the factory inside the test instead.

## Coverage theater

Tests that inflate coverage while proving nothing:

- Spying on the function under test and asserting it was called.
- Asserting only that a collaborator was called, never the outcome.
- Testing trivial getters and setters.
- Covering every line through the happy path only, leaving branches untested.

Each one should instead assert an observable outcome at the seam.

## Test files

Organise test files by behaviour (`process-payment.test.ts`), never one per implementation file. Internals can then move freely while the tests stay put.
