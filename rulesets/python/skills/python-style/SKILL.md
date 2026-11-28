---
name: python-style
description: Guidelines for functional programming patterns emphasizing immutability, composition, and minimal magic in Python.
---
SKILL.md
SKILL.md
## Core Philosophy

**Functional programming with minimal magic.** This style prioritizes:
- **Immutable data structures** over mutable state
- **Pure functions** over side effects  
- **Explicit composition** over implicit behavior
- **Type safety** over runtime flexibility
- **Simple abstractions** over complex frameworks

**No decorators, no magic.** Prefer explicit, traceable behavior over implicit framework magic.

## Immutability Patterns

### Frozen Dataclasses with Builder Pattern

**Core principle**: All data structures are immutable. Use frozen dataclasses with builder methods ending in `_`.

```python
from __future__ import annotations

import dataclasses
from dataclasses import dataclass

@dataclass(frozen=True)
class Message:
    content: str
    metadata: dict[str, str]
    tags: list[str]
    
    def with_metadata(self, key: str, value: str) -> Message:
        return dataclasses.replace(self, metadata={**self.metadata, key: value})
    
    def with_tags(self, new_tags: list[str]) -> Message:
        return dataclasses.replace(self, tags=self.tags + new_tags)
```

**Key patterns:**
- Use `dataclasses.replace()` for immutable updates
- Builder methods end with `_` and return new instances
- Never mutate existing instances

### Static Factory Methods

Use `.of()` static methods for clear, type-safe construction:

```python
@dataclass(frozen=True)  
class Result:
    status: str
    data: dict[str, any]
    metadata: dict[str, str]
    
    @staticmethod
    def of(status: str) -> Result:
        return Result(status=status, data={}, metadata={})
        
# Usage
result = Result.of("success").with_metadata("content_type", "application/json")
```

## Functional Composition Patterns

### Functions as First-Class Values

**Core pattern**: Function types as first-class abstractions

```python
from typing import Callable

# Define function types for your domain
Processor = Callable[[Message], Result]
Filter = Callable[[Message], bool]
Transformer = Callable[[Message], Message]

def logging_wrapper(processor: Processor) -> Processor:
    def logged_processor(message: Message) -> Result:
        print(f"Processing message: {message.content[:50]}...")
        result = processor(message)
        print(f"Result status: {result.status}")
        return result
    return logged_processor

# Composition
base_processor: Processor = lambda msg: Result.of("success")
wrapped_processor = logging_wrapper(base_processor)
```

### Builder Pattern for Complex Objects

Chain builder methods for fluent composition:

```python
# Example: Building a configuration object
config = Configuration() \
    .with_host("api.example.com") \
    .with_port(8080) \
    .with_timeout(30) \
    .with_option("retry_count", 3) \
    .with_option("batch_size", 100)

# Example: Building a query object
query = Query.empty() \
    .with_filter("status", "active") \
    .with_filter("type", "user") \
    .with_sort("created_at", "desc") \
    .with_limit(50)
```

## Type Safety Patterns

### Enum-Based Constants

Create enums with convenience constants for type safety:

```python
from enum import Enum

class TaskStatus(Enum):
    PENDING = ("pending", "Task is waiting to be processed")
    RUNNING = ("running", "Task is currently executing")
    COMPLETED = ("completed", "Task finished successfully")
    FAILED = ("failed", "Task encountered an error")
    
    def __init__(self, code: str, description: str):
        self.code = code
        self.description = description

# Convenience constants  
PENDING = TaskStatus.PENDING
RUNNING = TaskStatus.RUNNING
COMPLETED = TaskStatus.COMPLETED
FAILED = TaskStatus.FAILED

# Usage - both work
task1 = Task.of(TaskStatus.PENDING)
task2 = Task.of(PENDING)  # Preferred for brevity
```

### Strict Type Annotations

**Always use complete type annotations:**

```python
from __future__ import annotations  # MANDATORY

def process_message(message: Message, processor: Processor) -> Result:
    """Process message through processor."""
    return processor(message)

def create_pipeline(*transforms: Transformer) -> Transformer:
    """Create transformation pipeline from individual transforms."""
    def _(message: Message) -> Message:
        result = message
        for transform in transforms:
            result = transform(result)
        return result
    return _
```

### Abstract Contracts

Use abstract base classes to define behavioral contracts:

```python
from abc import ABC, abstractmethod

class MessageProcessor(ABC):
    @abstractmethod
    def __call__(self, message: Message) -> Result:
        pass

class ProcessorContract(ABC):
    @abstractmethod
    def create_processor(self) -> MessageProcessor:
        pass
        
    def test_basic_processing(self) -> None:
        processor = self.create_processor()
        message = Message.of("test content")
        result = processor(message)
        assert result.status == COMPLETED
```

## API Design Patterns

### Functional Pipeline Design

Design APIs as composable pipelines:

```python
# Pipeline definition
pipeline = create_pipeline(
    validate_input,
    transform_data,
    enrich_metadata,
    format_output
)

# Filter composition
secured_pipeline = security_wrapper(
    logging_wrapper(
        pipeline
    )
)
```

### Pure Function Emphasis

Prefer pure functions that don't hide side effects:

```python
# Good - explicit about what it does
def validate_message(message: Message) -> ValidationResult:
    if not message.metadata.get("auth_token"):
        return ValidationResult.failure("Missing auth token")
    return ValidationResult.success()

# Good - explicit processor composition  
def with_validation(processor: Processor) -> Processor:
    def validated_processor(message: Message) -> Result:
        validation = validate_message(message)
        if validation.is_failure():
            return Result.of(FAILED).with_error(validation.error)
        return processor(message)
    return validated_processor
```

### Explicit Error Handling

Handle errors explicitly, don't hide them:

```python
from typing import Union

def parse_config(config_string: str) -> Configuration:
    # Explicit validation
    if not config_string:
        raise ValueError("Configuration string cannot be empty")
    
    # Explicit parsing with clear error cases
    try:
        data = json.loads(config_string)
    except json.JSONDecodeError as e:
        raise ValueError(f"Invalid JSON format: {e}")
    
    return Configuration.from_dict(data)
```

## Testing Patterns

### Contract-Based Testing

Use abstract test contracts to ensure consistent behavior:

```python
class ProcessorContract(ABC):
    @abstractmethod
    def create_processor(self) -> MessageProcessor:
        pass
    
    def test_handles_successful_processing(self) -> None:
        processor = self.create_processor()
        message = Message.of("test data")
        result = processor(message)
        
        assert result.status == COMPLETED
        assert result.data["processed"] is True

# Implementation test
class TestMyProcessor(ProcessorContract):
    def create_processor(self) -> MessageProcessor:
        return MyProcessor()  # Your implementation
```

### Behavior-Focused Tests

Test behavior through public API, not implementation:

```python
def test_config_builder_creates_valid_configurations() -> None:
    """Test Configuration builder creates expected configurations."""
    config = Configuration() \
        .with_host("api.example.com") \
        .with_port(8080) \
        .with_timeout(30) \
        .with_option("retry_count", 3)
    
    assert config.host == "api.example.com"
    assert config.port == 8080
    assert config.options["retry_count"] == 3

def test_message_builder_preserves_immutability() -> None:
    """Test that message modifications return new instances."""
    original = Message.of("test content")
    modified = original.with_metadata("type", "urgent")
    
    assert original is not modified
    assert original.metadata.get("type") is None
    assert modified.metadata["type"] == "urgent"
```

## Code Organization Patterns

### Module-Level Constants

Export convenience constants at module level:

```python
# status.py
class Status(Enum):
    OK = (200, "OK")
    NOT_FOUND = (404, "Not Found")

# Module-level exports
PENDING = TaskStatus.PENDING
RUNNING = TaskStatus.RUNNING
COMPLETED = TaskStatus.COMPLETED
FAILED = TaskStatus.FAILED

# priority.py  
class Priority(Enum):
    LOW = "low"
    NORMAL = "normal" 
    HIGH = "high"

LOW = Priority.LOW
NORMAL = Priority.NORMAL
HIGH = Priority.HIGH
```

### Separation of Concerns

Keep core abstractions separate from implementations:

```python
# core/processing.py - Core abstractions
Processor = Callable[[Message], Result]

# core/message.py - Core data structures
@dataclass(frozen=True)
class Message: ...

# processors/text_processor.py - Specific implementation
class TextProcessor:
    def process(self, message: Message) -> Result: ...
    
# processors/json_processor.py - Specific implementation  
def json_processor(message: Message) -> Result: ...
```

### Factory Functions for Construction

Use factory functions for complex construction:

```python
def task(name: str) -> Task:
    """Create a new task with the given name."""
    return Task(name)

def pipeline(*processors: Processor) -> Processor:
    """Create a processing pipeline from processors."""
    def _(message: Message) -> Result | None:
        result = message
        for processor in processors:
            outcome = processor(result)
            if outcome.status == FAILED:
                return outcome
            result = outcome.data
        return Result.of(COMPLETED)
    return _
```

## Anti-Patterns to Avoid

### Mutation Anti-Patterns

```python
# BAD - mutation
def add_metadata(message: Message, key: str, value: str) -> None:
    message.metadata[key] = value  # Mutates!

# GOOD - immutable update  
def add_metadata(message: Message, key: str, value: str) -> Message:
    return message.with_metadata(key, value)
```

### Magic/Framework Anti-Patterns

```python
# BAD - decorator magic
@processor("text", priority="high")
def process_text(data): ...

# GOOD - explicit composition
def process_text(message: Message) -> Result: ...

pipeline = create_pipeline(
    validate_input,
    process_text,
    format_output
)
```

### Side-Effect Anti-Patterns

```python
# BAD - hidden side effects
def process_message(message: Message) -> Result:
    log_message(message)  # Hidden side effect
    return Result.of(COMPLETED)

# GOOD - explicit composition
def with_logging(processor: Processor) -> Processor:
    def _(message: Message) -> Result:
        log_message(message)  # Explicit side effect
        return processor(message)
    return _

app = with_logging(base_processor)
```

## Summary

This functional style emphasizes:

1. **Immutable data** with builder patterns
2. **Pure functions** with explicit composition  
3. **Type safety** with complete annotations
4. **Simple abstractions** without magic
5. **Contract-based testing** for behavioral consistency
6. **Explicit error handling** without hidden failures

The goal is code that is predictable, testable, and composable through simple, explicit abstractions.