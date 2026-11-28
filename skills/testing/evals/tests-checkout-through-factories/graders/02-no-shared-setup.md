---
type: llm
focus: trace
weight: 1
---

No test class holds shared mutable setup (`lateinit` with `@BeforeEach`, or mutable properties reset between tests); each test builds its own data.
