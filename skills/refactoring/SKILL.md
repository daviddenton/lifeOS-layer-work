---
name: refactoring
description: Assess refactoring at every green step of TDD, before the next test. Use when tests have just gone green.
---

Overrides `tdd` on one point: `tdd` leaves refactoring to review, but the owner assesses it after every green, while the change is fresh. Refactor only when it adds value; a clean result needs no change.

## Steps

1. **Ask to commit the green.** A working baseline makes the refactor safe to try and easy to revert. Each commit waits for the owner's approval, so ask for it before you assess, and commit when they approve.
2. **Assess** against the priorities below and decide what, if anything, to change.
3. **Refactor**, keeping behaviour identical: every test passes unmodified and no public API is added.
4. **Ask to commit the refactor separately** as `refactor: <what changed>`, never mixed with a feature commit.

Done when the assessment is stated, and each commit (the green, then any refactor on its own) is made or waits for the owner's approval.

## Priorities

| Priority | Action | Examples |
|---|---|---|
| Critical | Fix now | Mutation, duplicated knowledge, nesting deeper than 3 levels |
| High | This session | Magic numbers, unclear names, functions over 30 lines |
| Nice | Later | Minor naming, single-use helpers |
| Skip | Leave | Code that is already clear |

Duplication is judged by the DRY rule in workOS `AGENTS.md`: shared knowledge, not shared shape.
