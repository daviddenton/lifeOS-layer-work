---
name: java-style
description: Strict typing and functional patterns for Java beyond the official style guide. Use when writing any Java code.
---

## Language-Specific Principles

### Functional Architecture
- Use type aliases for domain-specific vocabularies (`typealias HttpHandler = (Request) -> Response`)
- Leverage function interfaces for clean functional composition (`fun interface Filter`)
- Prefer immutable data classes with copy() for safe state management
- Design functions as first-class citizens

### Type System Exploitation
- Use sealed interfaces for type-safe state modeling
- Leverage value classes (`@JvmInline value class`) for type safety without runtime overhead
- Apply strategic operator overloading for intuitive APIs
- Implement lens systems for type-safe data extraction

### Error Handling
- Use Result types for principled error handling without exceptions
- Design type-safe failure modes with detailed error information
- Avoid throwing exceptions in pure functional code

### Performance Patterns
- Avoid reflection for better performance and GraalVM compatibility
- Design for minimal allocations in hot paths
- Use zero-dependency core modules when possible

## Current Guidelines
- Follow core TDD principles with property-based testing
- Leverage Kotlin's functional programming features extensively
- Maintain immutability where possible with copy-with-modification patterns
- Use small, pure functions that compose naturally
- Create fluent APIs with extension functions and DSLs
- Apply interface segregation for better composition and testing

## Advanced Patterns
- **Function Composition**: Chain operations through functional interfaces and type aliases
- **DSL Creation**: Use extension functions and operator overloading for domain-specific languages
- **Modular Architecture**: Optional dependencies prevent bloat, each feature as separate module
- **Property-Based Testing**: Generate test cases automatically to verify code properties

## Preferred technologies
- HTTP stack: http4k
- JSON: Moshi
- Assertions: Strikt (if not already using something like Hamcrest in project)

# style notes (please tidy these claude!)
- No wildcard imports - single only
- rely on type inference instead of explicit typing including return types which should be omitted unless really required
- prefer using "it" when there is a single parameter in a lambda block
- prefer single line expressions whenever possible
- use when over if unless you can fit the result on a single line of code
- omit braces from when branches if there is only a single line of code
- **don't comment code** unless I ask to you
- **NO RANDOM COMMENTS WHICH SAY "THIS THIS IS NOT REQUIRED ANY MORE"**
- don't mix test cases for different objects in one file
- when working with Approval tests, ensure the old approval tests are cleaned up.
- approve actual files with `approve` if the output seems reasonable and run the tests again
- use chained constructor calls - so only ever have one entrypoint to the super class where there is one (in java)
- **always avoid using return statements** when a function could just be an expression
- don't use braces in when block case statements when there is only a single expression
- use whens over ifs when it would be neater to do so

