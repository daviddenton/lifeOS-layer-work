---
name: http4k-style
description: Patterns for http4k implementations. Use when writing http4k-based applications.
---

# http4k Style Guide

Patterns specific to http4k framework implementations.

## JSON Serialization with Value Types

**Pattern:** Value types must be registered in JSON mapping configuration.

**Critical:** Forgetting to register causes runtime serialization failures.

```kotlin
// ✅ CORRECT - Value type registered in mappings
// 1. Define the value type
class ToolUseId private constructor(value: String) : StringValue(value) {
    companion object : NonBlankStringValueFactory<ToolUseId>(::ToolUseId)
}

// 2. Register in JSON configuration (CRITICAL!)
fun <T> AutoMappingConfiguration<T>.withMcpMappings() = apply {
    withStandardMappings()
    withAiMappings()
    value(Base64Blob)
    value(McpEntity)
    value(ToolUseId)  // ← MUST add here
    // ... other value types
}
```

**❌ WRONG - Value type not registered:**

```kotlin
// Value type defined...
class ToolUseId private constructor(value: String) : StringValue(value) {
    companion object : NonBlankStringValueFactory<ToolUseId>(::ToolUseId)
}

// ... but NOT registered in mappings!
fun <T> AutoMappingConfiguration<T>.withMcpMappings() = apply {
    withStandardMappings()
    value(SessionId)
    // ToolUseId missing ← Runtime error: "No adapter for ToolUseId"
}
```

**Implementation checklist:**
1. Create value type (see kotlin-style skill for pattern)
2. **Register in mapping function** - Add `value(TypeName)` call
3. Verify JSON round-trip in tests

**Common locations:**
- Value types: `org/http4k/ai/mcp/model/`
- Mappings: `org/http4k/ai/mcp/util/ConfigurableMcpJson.kt`
- Function: `withMcpMappings()` or similar

**Why this matters:**
- Runtime error only appears when serializing/deserializing
- Easy to forget during development
- Tests catch this if they exercise JSON serialization
