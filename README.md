# Kotlin Foundation Library

🚀 **Enterprise-grade Spring Boot starter library for Kotlin applications**

## Quick Start

Add the starter to your project:

```kotlin
dependencies {
    implementation("com.joowons.foundation:kotlin-foundation-starter:1.0.0")
}
```

That's it! Auto-configuration handles the rest.

## What's Included

- 🏗️ **Clean Architecture** patterns (Entities, Use Cases, Gateways)
- 📦 **Domain-Driven Design** building blocks (Aggregates, Value Objects, Domain Events)
- ⚡ **CQRS** implementation (Command/Query separation)
- 🌐 **Web Layer** standardization (Controllers, API responses, Exception handling)
- 📊 **Data Access** patterns (Repositories, Specifications, Caching)
- 🔧 **Service Layer** abstractions (Domain Services, Application Services)
- 🔗 **Integration** patterns (External APIs, Circuit breakers, Retry policies)
- 📈 **Monitoring** infrastructure (Logging, Metrics, Health checks)

## Example Usage

### Domain Entity
```kotlin
@Entity
class Product : AggregateRoot<ProductId> {
    fun updatePrice(newPrice: Money) {
        addDomainEvent(ProductPriceUpdated(id, price, newPrice))
        this.price = newPrice
    }
}
```

### Use Case
```kotlin
@UseCase
class UpdateProductPriceUseCase : UseCase<UpdatePriceCommand, ProductResponse> {
    override fun execute(command: UpdatePriceCommand): ProductResponse {
        // Business logic here
    }
}
```

### Controller
```kotlin
@RestController
class ProductController : BaseRestController() {
    @PutMapping("/products/{id}/price")
    fun updatePrice(@RequestBody command: UpdatePriceCommand) =
        executeCommand { updatePriceUseCase.execute(command) }
}
```

## Architecture

This library implements a hybrid of:
- **Clean Architecture** for dependency inversion
- **Hexagonal Architecture** for ports and adapters
- **Domain-Driven Design** for rich domain models
- **CQRS** for scalable read/write operations
- **Event-Driven Architecture** for loose coupling

## Modules

| Module | Purpose |
|--------|---------|
| `architecture-core` | Core DDD and Clean Architecture patterns |
| `cqrs` | Command Query Responsibility Segregation |
| `web` | Web layer patterns and standardized responses |
| `data` | Repository patterns and data access |
| `service` | Service layer patterns and business logic |
| `integration` | External system integration patterns |
| `monitoring` | Observability and performance monitoring |
| `starter` | Spring Boot auto-configuration |

## Documentation

- 📚 **[Complete Guide](CLAUDE.md)** - Comprehensive documentation and examples
- 🏗️ **Architecture Patterns** - Detailed architectural guidance
- 💡 **Usage Examples** - Real-world implementation examples
- ⚙️ **Configuration** - Customization options

## Benefits

✅ **80% less boilerplate** - Focus on business logic, not infrastructure
✅ **Consistent architecture** - Enforced best practices across projects
✅ **Rapid development** - New projects start with full enterprise patterns
✅ **Centralized maintenance** - Update once, benefit everywhere
✅ **Production-ready** - Built-in monitoring, error handling, and performance optimization

## Requirements

- Kotlin 1.9+
- Spring Boot 3.2+
- Java 21+

## Getting Started

1. **Add the dependency** to your Spring Boot project
2. **Create domain entities** extending the provided base classes
3. **Implement use cases** using the UseCase interface
4. **Build controllers** extending BaseRestController
5. **Enjoy** standardized, production-ready architecture!

## License

MIT License - See [LICENSE](LICENSE) file for details

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guidelines.

---

Built with ❤️ for enterprise Kotlin development