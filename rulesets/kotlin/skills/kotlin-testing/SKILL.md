---
name: kotlin-testing
description: Kotlin and JUnit test patterns that extend tdd and testing - fakes over mocks, contract tests, approval tests, test naming. Use when writing or reviewing Kotlin tests.
---

Extends `tdd` (loop, seams) and `testing` (coverage, factories) for Kotlin. Tests use JUnit 5.

## Fakes over mocks

Replace a dependency with a small hand-written **fake**: an in-memory implementation of the same interface, plus test helpers (`addUser`, `simulateFailure`). This applies to external systems too: HTTP services, databases, queues. Fakes stay readable, debuggable and close to real behaviour, while mock-framework stubbing (`every { } returns`, `verify { }`) couples a test to calls rather than outcomes. Reach for a mocking framework only when a fake is impossible.

```kotlin
class FakeUserRepository : UserRepository {
    private val users = mutableMapOf<UserId, User>()
    override fun findById(id: UserId) = users[id]
    override fun save(user: User) = user.also { users[it.id] = it }
    fun hasUser(id: UserId) = id in users
}
```

## Contract tests

Every fake has a **contract**: an abstract test class run against both the fake and the real implementation, so the fake cannot drift from reality.

```kotlin
abstract class UserRepositoryContract {
    abstract fun repository(): UserRepository

    @Test
    fun `finds a saved user`() {
        val repo = repository()
        val user = aUser()
        repo.save(user)
        assertEquals(user, repo.findById(user.id))
    }
}

class FakeUserRepositoryTest : UserRepositoryContract() {
    override fun repository() = FakeUserRepository()
}

class PostgresUserRepositoryTest : UserRepositoryContract() {
    override fun repository() = PostgresUserRepository(testDatabase)
}
```

Cover edge and failure cases in the contract (missing ids, pagination, errors) so that both implementations prove them.

## Approval tests

Lock down output whose exact form matters with **approval tests**: API responses, complex calculations, generated text. Normalise non-deterministic fields (timestamps, generated ids) before comparing. Approve changes deliberately, by reviewing the received-vs-approved diff.

## Test data

Factories are top-level functions with default arguments: `fun aUser(name: String = "Alice", status: UserStatus = ACTIVE) = User(...)`. Overrides use named arguments, and variants use `copy`.

## Naming

Name tests after business behaviour, in backticks: `` `rejects an order when stock is insufficient` ``. For complex scenarios, use given/when/then: `` `given an expired card when paying then the order fails` ``.
