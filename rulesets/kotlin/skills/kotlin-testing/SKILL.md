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

Every fake has a **contract**: a test run against both the fake and the real implementation, so the fake cannot drift from reality.

Write a contract as a test **interface** by strong preference (JUnit 5 runs `@Test` methods declared in an interface). Split a large contract into smaller interfaces, one per concern, and make the main contract extend them all, so each implementation picks up every concern and each concern reads on its own. Use an abstract class only when an interface would make the tests less clean, for example when the contract must hold state that each test sets up, or needs constructor parameters.

```kotlin
interface FindingUsersContract {
    val repository: UserRepository

    @Test
    fun `finds a saved user`() {
        val user = aUser()
        repository.save(user)
        assertEquals(user, repository.findById(user.id))
    }
}

interface PagingUsersContract {
    val repository: UserRepository
    // @Test methods for paging
}

interface UserRepositoryContract : FindingUsersContract, PagingUsersContract

class FakeUserRepositoryTest : UserRepositoryContract {
    override val repository = FakeUserRepository()
}

class PostgresUserRepositoryTest : UserRepositoryContract {
    override val repository = PostgresUserRepository(testDatabase)
}
```

Cover edge and failure cases in the contract (missing ids, pagination, errors) so that both implementations prove them.

## Approval tests

Lock down output whose exact form matters with **approval tests**: API responses, complex calculations, generated text. Normalise non-deterministic fields (timestamps, generated ids) before comparing. Approve changes deliberately, by reviewing the received-vs-approved diff.

## Test data

Factories are top-level functions with default arguments: `fun aUser(name: String = "Alice", status: UserStatus = ACTIVE) = User(...)`. Overrides use named arguments, and variants use `copy`.

## Naming

Name tests after business behaviour, in backticks: `` `rejects an order when stock is insufficient` ``. For complex scenarios, use given/when/then: `` `given an expired card when paying then the order fails` ``.
