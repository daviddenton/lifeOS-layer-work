---
name: kotlin-style
description: Strict typing and functional patterns for Kotlin beyond the official style guide. Use when writing any Kotlin code.
---

# Kotlin Strict Mode

Follow the [official Kotlin style guide](https://kotlinlang.org/docs/coding-conventions.html) as the baseline. This skill covers additional strict patterns for type safety and functional programming.

## Core Rules

1. **No `Any?`** - use specific types. Use `Any` only when truly any type is acceptable
2. **No unsafe casts** (`as Type`) without explicit null checks or justified suppression
3. **Immutable collections in public APIs** - prefer `List<T>` over `MutableList<T>`
4. **Value types over primitives** for domain modeling
5. **Sealed classes over enums** when data is associated with variants
6. **No comments** - never add explanatory, section, or narrative comments to code

---

## No Comments

**Never add comments to code.** Not explanatory comments, not section headers, not "why" notes, not
KDoc narrating what a class is for. This is absolute - there is no threshold of "but this bit is
subtle enough to deserve one".

If something needs explaining, the code is wrong. Fix the code:

- Unclear name -> rename it
- Unclear intent -> extract a named function or value type
- Surprising behaviour -> write a test that documents it by name
- Non-obvious constraint -> encode it in the type

Tests are the documentation. A test named `a null criteria description survives marshalling` says
everything a comment above the adapter would have said, and it fails when the claim stops being
true - which a comment never does.

```kotlin
// BAD - comment explaining a workaround
// Comparable because Moshi keeps deserialised maps in a tree, which orders its keys
class QuestionId private constructor(value: String) : StringValue(value), Comparable<QuestionId>

// GOOD - a test carries the same knowledge and enforces it
@Test
fun `question ids survive a round trip as map keys`() { ... }
```

The only exception is content the language requires to function - a licence header where the build
enforces one, or an annotation that happens to read like a comment. If in doubt, leave it out.

---

## Type Safety Patterns

### Value Types Over Primitives

**Why:** Type safety prevents incorrect parameter passing and domain modeling errors.

```kotlin
// ✅ CORRECT - Strong typing prevents errors
data class UserId(val value: String)
data class EmailAddress(val value: String)
data class Amount(val cents: Long)

// User cannot accidentally pass email where userId expected
fun findUser(userId: UserId): User?
fun sendEmail(email: EmailAddress, subject: String)
fun processPayment(amount: Amount): Result<String>
```

**❌ WRONG - Primitives allow incorrect usage:**

```kotlin
fun findUser(userId: String): User?
fun sendEmail(email: String, subject: String)  
fun processPayment(cents: Long): Result<String>

// Easy to mix up parameters
findUser(emailAddress) // Compiles but wrong!
processPayment(dollarAmount) // Wrong unit!
```

#### Forkhandles Value Types

**Library:** `dev.forkhandles:values4k` provides type-safe value types with validation.

**When to use:** ID fields, names, domain primitives that need validation.

```kotlin
// ✅ CORRECT - Forkhandles value type
import dev.forkhandles.values.NonBlankStringValueFactory
import dev.forkhandles.values.StringValue

class ToolUseId private constructor(value: String) : StringValue(value) {
    companion object : NonBlankStringValueFactory<ToolUseId>(::ToolUseId)
}

class UserId private constructor(value: String) : StringValue(value) {
    companion object : NonBlankStringValueFactory<UserId>(::UserId)
}

// Type-safe usage
fun findTool(id: ToolUseId): Tool?
fun findUser(id: UserId): User?

// Cannot mix them up
findTool(userId) // ❌ Compile error - type mismatch
```

**Common factories:**
- `NonBlankStringValueFactory` - non-empty strings
- `IntValueFactory` - integers with optional range validation
- `LongValueFactory` - longs with optional range validation
- `UUIDValueFactory` - UUID format validation

**❌ WRONG - Simple wrapper without validation:**

```kotlin
// No validation, easy to create invalid values
data class ToolUseId(val value: String)

val invalid = ToolUseId("") // Allowed but semantically wrong
```

### Sealed Classes for Rich Alternatives

**When:** Need alternatives with associated data or complex behavior.

```kotlin
// ✅ CORRECT - Sealed class ensures exhaustive handling with data
sealed class ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>()
    data class Error(val code: Int, val message: String) : ApiResult<Nothing>()
    object Loading : ApiResult<Nothing>()
}

// Compiler ensures all cases handled
when (result) {
    is ApiResult.Success -> handleSuccess(result.value)
    is ApiResult.Error -> handleError(result.code, result.message)
    ApiResult.Loading -> showLoadingSpinner()
}
```

**Use enum when:**
- Simple constants without associated data
- Fixed set of values that won't change

**Use sealed class when:**
- Need to associate data with variants
- Want exhaustive pattern matching
- May add new variants in future

---

## Immutability Patterns

### Immutable Collections in Public APIs

**Rule:** Always use immutable collection types in public interfaces.

```kotlin
// ✅ CORRECT - Immutable collections in public API
data class ShoppingCart(
    val items: List<CartItem>,
    val discounts: Set<Discount>
) {
    fun addItem(item: CartItem): ShoppingCart = 
        copy(items = items + item)
        
    fun removeItem(itemId: String): ShoppingCart = 
        copy(items = items.filterNot { it.id == itemId })
}

// ✅ CORRECT - Return immutable view of internal state
class OrderProcessor {
    private val _orders = mutableListOf<Order>()
    
    fun getOrders(): List<Order> = _orders.toList()
    
    fun addOrder(order: Order) {
        _orders.add(order)
    }
}
```

**❌ WRONG - Mutable collections in public APIs:**

```kotlin
// Exposes internal state for mutation
data class ShoppingCart(
    val items: MutableList<CartItem>
)

// Callers can mutate returned list
fun getOrders(): MutableList<Order> = _orders
```

---

## Functional Patterns

### Factory Functions for Complex Construction

**When:** Object construction requires validation or complex logic.

```kotlin
// ✅ CORRECT - Factory function with validation
data class Email private constructor(val value: String) {
    companion object {
        fun of(value: String): Email {
            require(value.contains("@")) { "Invalid email format" }
            return Email(value.lowercase())
        }
    }
}

data class Money private constructor(val cents: Long, val currency: String) {
    companion object {
        fun dollars(amount: Double): Money = Money((amount * 100).toLong(), "USD")
        fun euros(amount: Double): Money = Money((amount * 100).toLong(), "EUR")
    }
}

// Usage is clear and safe
val email = Email.of("user@example.com")
val price = Money.dollars(19.99)
```

**Use factory functions when:**
- Need validation before construction
- Multiple ways to create the same type
- Want to hide implementation details
- Construction logic is complex

### Extension Functions for Domain Operations

**Rule:** Use extensions to add domain-specific operations without polluting core classes.

```kotlin
// ✅ CORRECT - Extensions for domain operations
fun List<Transaction>.totalAmount(): Money = 
    fold(Money.dollars(0.0)) { acc, txn -> acc + txn.amount }

fun String.toEmail(): Email? = try {
    Email.of(this)
} catch (e: IllegalArgumentException) {
    null
}

fun LocalDate.isBusinessDay(): Boolean = 
    dayOfWeek !in listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

// Natural usage in domain logic
val total = transactions.totalAmount()
val email = userInput.toEmail()
val canProcess = today.isBusinessDay()
```

**Why extensions over members:**
- ✅ Don't pollute core classes with every possible operation
- ✅ Can be defined in specific contexts/modules
- ✅ Composable and discoverable
- ✅ Maintain immutability patterns

### Pure Functions for Transformations

**Rule:** Prefer pure functions (no side effects) for data transformations.

```kotlin
// ✅ CORRECT - Pure functions return new values
fun List<Order>.filterByStatus(status: OrderStatus): List<Order> = 
    filter { it.status == status }

fun Money.convertTo(currency: String, rate: Double): Money = 
    Money((cents * rate).toLong(), currency)

fun User.withUpdatedEmail(email: Email): User = 
    copy(email = email, updatedAt = Instant.now())
```

**Why pure functions:**
- ✅ No side effects (predictable)
- ✅ Easy to test in isolation
- ✅ Composable with other operations
- ✅ Thread-safe by default

---


## Null Safety

### Explicit Optionality Over Platform Types

**Rule:** Always annotate nullability explicitly. Avoid platform types from Java interop.

```kotlin
// ✅ CORRECT - Explicit optionality
fun User.findPreference(key: String): String? = 
    preferences.find { it.key == key }?.value

fun Order.findItem(productId: ProductId): OrderItem? = 
    items.find { it.productId == productId }

// Safe usage with explicit null handling
val theme = user.findPreference("theme")
val displayName = if (theme != null) {
    "Theme: $theme"
} else {
    "Default theme"
}

// Or use safe calls and elvis operator
val displayName = user.findPreference("theme")?.let { "Theme: $it" } ?: "Default theme"
```

**❌ WRONG - Platform types or unchecked assumptions:**

```kotlin
// Dangerous platform types from Java interop
val javaResult: String = javaService.getValue() // Could be null!

// Unsafe assumptions
val userId = user.id!! // Could throw if null!
```

### Non-Null Default Values

**Rule:** Provide sensible non-null defaults to minimize nullability.

```kotlin
// ✅ CORRECT - Sensible defaults prevent nulls
data class UserPreferences(
    val theme: String = "light",
    val notifications: Boolean = true,
    val language: String = "en"
)

data class SearchRequest(
    val query: String,
    val filters: List<Filter> = emptyList(),
    val sortBy: SortOption = SortOption.RELEVANCE,
    val limit: Int = 20
)
```

### Empty Collections Over Null

**Rule:** Prefer empty collections (`emptyList()`, `emptySet()`, `emptyMap()`) over nullable collections.

```kotlin
// ✅ CORRECT - Empty list as default
data class SamplingRequest(
    val messages: List<Message>,
    val tools: List<Tool> = emptyList(),
    val stopSequences: List<String> = emptyList()
)

data class Order(
    val items: List<OrderItem>, // Required, non-empty
    val discounts: List<Discount> = emptyList(), // Optional, defaults to empty
    val tags: Set<String> = emptySet()
)

// Simple consumption - no null checks needed
fun processSampling(request: SamplingRequest) {
    request.tools.forEach { tool -> /* ... */ }
    if (request.tools.isNotEmpty()) { /* ... */ }
}
```

**❌ WRONG - Nullable collections:**

```kotlin
// Requires null checks everywhere
data class SamplingRequest(
    val messages: List<Message>,
    val tools: List<Tool>? = null,
    val stopSequences: List<String>? = null
)

// Awkward consumption
fun processSampling(request: SamplingRequest) {
    request.tools?.forEach { tool -> /* ... */ }
    if (request.tools?.isNotEmpty() == true) { /* ... */ }
}
```

**Why empty collections over null:**
- ✅ More explicit: "zero items" vs ambiguous null
- ✅ Simpler code: no null-checking needed
- ✅ Type safety: non-nullable `List<T>` is safer than `List<T>?`
- ✅ Kotlin idioms: the standard library prefers this pattern
- ✅ Clearer intent: empty list means "no items provided" unambiguously

**Semantic equivalence:**
- `null`: "Not provided" or "unknown"
- `emptyList()`: "Provided, but empty"
- **For optional parameters, these are semantically identical** - use empty collections for clarity

---

## Error Handling

### Sealed Classes for Result Types

**Rule:** Use sealed classes for explicit result modeling instead of throwing exceptions for expected failures.

```kotlin
// ✅ CORRECT - Explicit result modeling
sealed class ValidationResult<out T> {
    data class Valid<T>(val value: T) : ValidationResult<T>()
    data class Invalid(val errors: List<String>) : ValidationResult<Nothing>()
}

sealed class DatabaseResult<out T> {
    data class Success<T>(val value: T) : DatabaseResult<T>()
    data class NotFound(val id: String) : DatabaseResult<Nothing>()
    data class ConnectionError(val cause: Throwable) : DatabaseResult<Nothing>()
}

// Extensions for ergonomic handling
fun <T> ValidationResult<T>.getOrThrow(): T = when (this) {
    is ValidationResult.Valid -> value
    is ValidationResult.Invalid -> throw IllegalArgumentException(errors.joinToString())
}

fun <T, R> DatabaseResult<T>.map(transform: (T) -> R): DatabaseResult<R> = when (this) {
    is DatabaseResult.Success -> DatabaseResult.Success(transform(value))
    is DatabaseResult.NotFound -> this
    is DatabaseResult.ConnectionError -> this
}
```

**Use sealed classes when:**
- Failure is expected and recoverable
- Want to force explicit error handling
- Multiple types of failures possible
- Functional programming style preferred

**Use exceptions when:**
- Truly exceptional conditions (programming errors)
- Integrating with Java code that expects exceptions
- Following established library patterns

### Domain-Specific Exception Types

**Rule:** Create rich exception types that carry context for debugging.

```kotlin
// ✅ CORRECT - Rich exception types with context
class ValidationException(
    val field: String,
    val value: Any?,
    val constraint: String,
    cause: Throwable? = null
) : RuntimeException("Validation failed for field '$field': $constraint", cause)

class OrderProcessingException(
    val orderId: OrderId,
    val step: ProcessingStep,
    message: String,
    cause: Throwable? = null
) : RuntimeException("Order ${orderId.value} failed at step $step: $message", cause)

enum class ProcessingStep {
    VALIDATION, PAYMENT, INVENTORY_CHECK, FULFILLMENT
}
```

**Why rich exceptions:**
- ✅ Carry relevant context for debugging  
- ✅ Allow specific error handling based on type
- ✅ Self-documenting error conditions
- ✅ Easier to write meaningful error messages

---

## Architecture Patterns

### Manual Dependency Injection

**Rule:** Use constructor injection rather than dependency injection frameworks.

```kotlin
// ✅ CORRECT - Manual dependency injection
class OrderService(
    private val orderRepository: OrderRepository,
    private val paymentService: PaymentService,
    private val emailService: EmailService
) {
    fun processOrder(order: Order): Result<Order> {
        return orderRepository.save(order)
            .flatMap { paymentService.charge(it.total) }
            .onSuccess { emailService.sendConfirmation(order.customer.email) }
    }
}

// ✅ CORRECT - Factory function for wiring
fun createOrderService(
    database: Database,
    paymentClient: PaymentClient,
    emailClient: EmailClient
): OrderService = OrderService(
    orderRepository = DatabaseOrderRepository(database),
    paymentService = ExternalPaymentService(paymentClient),
    emailService = EmailService(emailClient)
)
```

**❌ WRONG - Framework dependency injection:**

```kotlin
// Couples code to framework
@Service
class OrderService @Autowired constructor(
    private val orderRepository: OrderRepository,
    private val paymentService: PaymentService
)
```

**Why manual injection:**
- ✅ No framework coupling
- ✅ Explicit dependencies (easy to see what's needed)
- ✅ Compile-time safety
- ✅ Simple to test (just pass dependencies)

### Interface Design

**Rule:** Use domain-focused interface names, avoid technical suffixes.

```kotlin
// ✅ CORRECT - Domain-focused names
interface UserRepository {
    fun findById(id: UserId): User?
    fun save(user: User): User
}

interface PaymentProcessor {
    fun charge(amount: Money, paymentMethod: PaymentMethod): Result<PaymentConfirmation>
}

interface EmailNotifications {
    fun sendWelcome(email: Email, user: User)
    fun sendPasswordReset(email: Email, resetToken: String)
}

// ✅ CORRECT - Behavior-focused naming
interface CanCalculateShipping {
    fun calculateShipping(order: Order, destination: Address): Money
}

interface CanValidateOrder {
    fun validate(order: Order): ValidationResult<Order>
}
```

**❌ WRONG - Technical suffixes:**

```kotlin
// Generic technical names that don't express domain intent
interface UserService { }
interface PaymentManager { }
interface EmailServiceImpl { }
interface OrderHandler { }
```

**Why domain-focused names:**
- ✅ Express business intent clearly
- ✅ More discoverable and memorable
- ✅ Avoid generic technical jargon
- ✅ Align with domain language

### Functions Over Stateless Classes

**Rule:** Use functions implementing interfaces when no state is needed.

```kotlin
// ✅ CORRECT - Function implementing interface
interface PriceCalculator {
    fun calculate(product: Product, quantity: Int): Money
}

fun createPriceCalculator(discountRules: List<DiscountRule>): PriceCalculator =
    PriceCalculator { product, quantity ->
        val basePrice = product.price * quantity
        discountRules.fold(basePrice) { price, rule -> rule.apply(price, product) }
    }

// ✅ CORRECT - Pure function approach
interface HashGenerator {
    fun generate(input: String): String
}

fun sha256HashGenerator(): HashGenerator = 
    HashGenerator { input -> 
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
```

**❌ WRONG - Unnecessary wrapper classes:**

```kotlin
// Stateless class that's just a wrapper
class PriceCalculatorImpl(private val discountRules: List<DiscountRule>) : PriceCalculator {
    override fun calculate(product: Product, quantity: Int): Money {
        val basePrice = product.price * quantity
        return discountRules.fold(basePrice) { price, rule -> rule.apply(price, product) }
    }
}
```

**When to use functions vs classes:**
- **Functions:** No state, pure computation, simple delegation
- **Classes:** Need state management, complex lifecycle, multiple responsibilities

### Package Organization

**Rule:** Organize by domain feature, not technical layer.

```kotlin
// ✅ CORRECT - Feature-based organization
com.company.ecommerce/
├── user/
│   ├── User.kt              // Domain types
│   ├── UserRepository.kt    // Interfaces
│   ├── UserService.kt       // Business logic
│   └── UserController.kt    // Web layer
├── order/
│   ├── Order.kt
│   ├── OrderRepository.kt
│   ├── OrderService.kt
│   └── OrderController.kt
├── payment/
│   ├── Payment.kt
│   ├── PaymentProcessor.kt
│   └── PaymentService.kt
└── shared/
    ├── Money.kt             // Cross-cutting types
    ├── Email.kt
    └── Result.kt
```

**❌ WRONG - Technical layer organization:**

```kotlin
// Splits related functionality across packages
com.company.ecommerce/
├── domain/
│   ├── User.kt
│   ├── Order.kt
│   └── Payment.kt
├── service/
│   ├── UserService.kt
│   ├── OrderService.kt
│   └── PaymentService.kt
├── repository/
│   ├── UserRepository.kt
│   └── OrderRepository.kt
└── controller/
    ├── UserController.kt
    └── OrderController.kt
```

**Why feature-based:**
- ✅ Related code is co-located
- ✅ Easier to find all order-related functionality
- ✅ Natural module boundaries for large projects
- ✅ Supports independent development of features

### Contract-First Design

**Rule:** Define interfaces before implementations, design from the outside in.

```kotlin
// ✅ CORRECT - Start with the interface (contract)
interface OrderProcessing {
    fun submitOrder(order: Order): Result<OrderConfirmation>
    fun cancelOrder(orderId: OrderId): Result<Unit>
    fun getOrderStatus(orderId: OrderId): Result<OrderStatus>
}

// Then define the data types needed
data class OrderConfirmation(
    val orderId: OrderId,
    val estimatedDelivery: LocalDate,
    val total: Money
)

// Finally, implement the interface
class StandardOrderProcessing(
    private val orderRepository: OrderRepository,
    private val paymentProcessor: PaymentProcessor,
    private val shippingCalculator: ShippingCalculator
) : OrderProcessing {
    override fun submitOrder(order: Order): Result<OrderConfirmation> {
        // Implementation follows the contract
    }
}
```

**Benefits of contract-first:**
- ✅ Forces you to think about the public API
- ✅ Multiple implementations can share the same contract
- ✅ Easy to create test doubles (fakes, mocks)
- ✅ Clear separation between interface and implementation

---

## Code Style Guidelines

### Expressions Over Statements

**Rule:** Prefer expressions that return values over statements with side effects.

```kotlin
// ✅ CORRECT - Expression-based
fun calculateDiscount(user: User, amount: Money): Money = when {
    user.isPremium -> amount * 0.9
    amount > Money.dollars(100.0) -> amount * 0.95
    else -> amount
}

fun formatMessage(user: User): String = when (user.status) {
    UserStatus.ACTIVE -> "Welcome back, ${user.name}!"
    UserStatus.SUSPENDED -> "Account suspended. Contact support."
    UserStatus.PENDING -> "Account pending verification."
}

// ✅ CORRECT - Single expression functions
fun User.isEligibleForDiscount(): Boolean = 
    isPremium || totalSpent > Money.dollars(500.0)

fun Order.calculateTax(): Money = 
    items.sumOf { it.price * taxRate }
```

**❌ WRONG - Unnecessary statements:**

```kotlin
// Verbose statement-based approach
fun calculateDiscount(user: User, amount: Money): Money {
    if (user.isPremium) {
        return amount * 0.9
    } else if (amount > Money.dollars(100.0)) {
        return amount * 0.95
    } else {
        return amount
    }
}

// Unnecessary local variables
fun formatMessage(user: User): String {
    val status = user.status
    val result = when (status) {
        UserStatus.ACTIVE -> "Welcome back, ${user.name}!"
        UserStatus.SUSPENDED -> "Account suspended. Contact support."
        UserStatus.PENDING -> "Account pending verification."
    }
    return result
}
```

### Functional Collection Operations

**Rule:** Use functional collection methods instead of imperative loops.

```kotlin
// ✅ CORRECT - Functional style
fun Order.calculateTotal(): Money = 
    items.sumOf { it.price * it.quantity }

fun User.getActiveOrders(): List<Order> = 
    orders.filter { it.status == OrderStatus.ACTIVE }

fun Orders.groupByStatus(): Map<OrderStatus, List<Order>> = 
    groupBy { it.status }

fun List<Product>.findByCategory(category: Category): List<Product> = 
    filter { it.category == category }
        .sortedBy { it.name }

// ✅ CORRECT - Chaining operations
fun processOrders(orders: List<Order>): List<OrderSummary> = orders
    .filter { it.status == OrderStatus.COMPLETED }
    .groupBy { it.customerId }
    .map { (customerId, customerOrders) ->
        OrderSummary(
            customerId = customerId,
            totalAmount = customerOrders.sumOf { it.total },
            orderCount = customerOrders.size
        )
    }
    .sortedByDescending { it.totalAmount }
```

**❌ WRONG - Imperative loops:**

```kotlin
// Verbose imperative style
fun Order.calculateTotal(): Money {
    var total = Money.dollars(0.0)
    for (item in items) {
        total = total + (item.price * item.quantity)
    }
    return total
}

fun processOrders(orders: List<Order>): List<OrderSummary> {
    val completedOrders = mutableListOf<Order>()
    for (order in orders) {
        if (order.status == OrderStatus.COMPLETED) {
            completedOrders.add(order)
        }
    }
    
    val groupedOrders = mutableMapOf<CustomerId, MutableList<Order>>()
    for (order in completedOrders) {
        if (!groupedOrders.containsKey(order.customerId)) {
            groupedOrders[order.customerId] = mutableListOf()
        }
        groupedOrders[order.customerId]!!.add(order)
    }
    
    // ... more imperative code
}
```

### Scope Functions for Context

**Rule:** Use scope functions (let, run, apply, also) appropriately for context and transformation.

```kotlin
// ✅ CORRECT - let for null-safe operations
fun sendEmailToUser(userId: UserId): Result<Unit> = 
    userRepository.findById(userId)?.let { user ->
        emailService.send(user.email, welcomeTemplate)
    } ?: Result.failure("User not found")

// ✅ CORRECT - run for grouping related operations
fun createUserAccount(request: CreateUserRequest): User = User(
    id = generateUserId(),
    email = request.email,
    preferences = UserPreferences().run {
        copy(
            language = request.language ?: "en",
            timezone = request.timezone ?: "UTC"
        )
    }
)

// ✅ CORRECT - apply for object configuration
fun createHttpClient(): HttpClient = HttpClient().apply {
    timeout = Duration.ofSeconds(30)
    retryPolicy = RetryPolicy.exponentialBackoff()
    followRedirects = true
}
```

### Avoid Nested Conditionals

**Rule:** Use early returns and guard clauses instead of deeply nested conditionals.

```kotlin
// ✅ CORRECT - Early returns with guard clauses
fun processPayment(order: Order, paymentMethod: PaymentMethod): PaymentResult {
    if (order.items.isEmpty()) {
        return PaymentResult.failure("Empty order")
    }
    
    if (order.total <= Money.dollars(0.0)) {
        return PaymentResult.failure("Invalid amount")
    }
    
    if (!paymentMethod.isValid()) {
        return PaymentResult.failure("Invalid payment method")
    }
    
    return paymentService.charge(paymentMethod, order.total)
}

// ✅ CORRECT - When expressions for complex branching
fun calculateShippingCost(order: Order, destination: Address): Money = when {
    order.total > Money.dollars(100.0) -> Money.dollars(0.0) // Free shipping
    destination.isInternational() -> Money.dollars(25.0)
    destination.isExpress() -> Money.dollars(15.0)
    else -> Money.dollars(5.0)
}
```

**❌ WRONG - Deeply nested conditionals:**

```kotlin
fun processPayment(order: Order, paymentMethod: PaymentMethod): PaymentResult {
    if (order.items.isNotEmpty()) {
        if (order.total > Money.dollars(0.0)) {
            if (paymentMethod.isValid()) {
                return paymentService.charge(paymentMethod, order.total)
            } else {
                return PaymentResult.failure("Invalid payment method")
            }
        } else {
            return PaymentResult.failure("Invalid amount")
        }
    } else {
        return PaymentResult.failure("Empty order")
    }
}
```

---

## Summary Checklist

When writing Kotlin code, verify:

**Foundation:**
- [ ] Following [Kotlin style guide](https://kotlinlang.org/docs/coding-conventions.html) as baseline

**Type Safety:**
- [ ] No `Any?` - using specific types with clear nullability
- [ ] No unsafe casts without justification and `@Suppress`
- [ ] Value types over primitives for domain modeling (UserId vs String)
- [ ] Sealed classes over enums when data is associated with variants
- [ ] Explicit optionality (`?`) rather than platform types
- [ ] Non-null defaults to minimize nullability

**Immutability:**
- [ ] Immutable collections (`List<T>`) in public APIs, not `MutableList<T>`
- [ ] Pure functions for data transformations (no side effects)

**Architecture:**
- [ ] Manual dependency injection (constructor injection, no frameworks)
- [ ] Domain-focused interface names (avoid `*Service`, `*Manager`, `*Impl`)
- [ ] Functions over stateless wrapper classes
- [ ] Package organization by feature/domain, not technical layer
- [ ] Contract-first design (define interfaces before implementations)

**Functional Patterns:**
- [ ] Factory functions with validation for complex object construction
- [ ] Extension functions for domain-specific operations
- [ ] Expression-based functions over statement-based (single `=` when possible)
- [ ] Functional collection operations (`map`, `filter`) over imperative loops
- [ ] Appropriate use of scope functions (`let`, `run`, `apply`)
- [ ] Early returns and guard clauses instead of nested conditionals

**Error Handling:**
- [ ] Sealed classes for expected error conditions (Result types)
- [ ] Rich exception types with contextual information

