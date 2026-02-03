# Project Progress: Polyglot Distributed SMS

## 🏗 System Architecture & Implementation

### Stage 1: Project Initialization
- **Goal**: Set up a Java 8 Spring Boot environment from scratch.
- **Tech Stack**: Java 8, Spring Boot 2.7.18, Maven.
- **Key Resolution**: 
    - Handled the lack of Java 8 support on `start.spring.io` by manually configuring `pom.xml`.
    - Fixed `Unable to find a suitable main class` by ensuring the `.java` extension was present and the package structure matched the directory hierarchy.

### Stage 2: Redis Integration (Isolated)
- **Goal**: Connect a Java application to a containerized database.
- **Tech Stack**: Docker, Redis (Alpine).
- **Implementation**:
    - Used `docker run -d --name sms-redis -p 6379:6379 redis:alpine`.
    - Configured `application.properties` with `spring.redis.host=localhost`.

### Stage 3: Professional Refactoring (Layered Architecture)
- **Goal**: Move from "Scripting" to "Software Engineering."
- **Layers**:
    1. **Controller**: `BlockListController` (Handles HTTP/Traffic).
    2. **Service**: `SmsBlockService` (Handles Business Logic/Key Formatting).
    3. **Repository**: `CacheRepository` (Interface) & `RedisCacheRepository` (Implementation).
- **Design Patterns**:
    - **Dependency Inversion**: Controller depends on the `CacheRepository` interface, not the Redis class.
    - **Constructor Injection**: Modern Spring practice for robustness.
    - **Namespacing**: Using `CacheConstants` to prevent "Magic Strings" and typos.

---

## 🧠 Knowledge Base: Key Questions & Answers

### Q1: How do I use Java 8 if Spring Initializr doesn't support it?
**Answer**: You must manually create the project and use **Spring Boot 2.7.x**. This is the last major version of Spring Boot that supports Java 8. Spring Boot 3.x requires Java 17+.

### Q2: What is the role of `-X` in a `curl` command?
**Answer**: It specifies the **HTTP Method** (GET, POST, PUT, DELETE). By default, `curl` uses GET. Use `-X POST` when you want to send or save data to the server.

### Q3: Can a phone number be a Key in Redis?
**Answer**: **Yes.** It is a common industry pattern for OTPs and Blocklists. 
- **Tip**: Standardize the format (e.g., always include `+` and remove dashes) because Redis is literal. `123` and `+123` are different keys.

### Q4: Should I include the technology name (like `/redis`) in my API URL?
**Answer**: **No.** Industry norm suggests **Technology Agnosticism**. 
- **Reason**: If you switch from Redis to Memcached, you shouldn't have to break the API for your users. Use functional names like `/api/v1/blocklist` instead of `/redis/blocklist`.

### Q5: Why use an Interface for the Repository?
**Answer**: To achieve **Loose Coupling**. It allows you to swap the underlying database (e.g., move from Redis to a Mock database for testing) without changing the Controller's code.

---

## 🛠 Significant Annotations Explained

| Annotation | Role | In-Depth Explanation |
| :--- | :--- | :--- |
| `@SpringBootApplication` | The Master Switch | Combines `@Configuration`, `@EnableAutoConfiguration`, and `@ComponentScan`. Starts the Spring engine. |
| `@RestController` | The Waiter | Marks a class as a web handler. Automatically converts Java objects to JSON for the internet. |
| `@Autowired` | The Plug-in | Performs "Dependency Injection." Tells Spring to find and provide the required object automatically. |
| `@Repository` | The Specialist | Tells Spring this class handles data storage. Enables automatic translation of database errors. |
| `@Service` | The Chef | Marks a class that contains business logic (the "rules" of your app). |
| `@RequestMapping` | The Address | Sets the base URL path for all methods in a controller. |

---
## Stage 4: Robustness & Error Handling
- **Goal**: Implement a global safety net to catch and handle application failures gracefully.
- **Components**:
    - **Custom Exception**: `SmsCacheException` for domain-specific errors.
    - **Global Handler**: `GlobalExceptionHandler` using `@ControllerAdvice`.
- **Key Learning**: 
    - Centralizing error logic prevents code duplication in Controllers.
    - **Security**: Masking internal stack traces from the end-user to prevent information leakage.

---

## 🧠 Knowledge Base: New Q&A

### Q6: Should Exception Handling be done at the end or in parallel?
**Answer**: **In Parallel.** 
- **Why**: It makes debugging easier during development, ensures security from the start, and results in a more stable "production-ready" architecture. Waiting until the end often leads to "leaky" code where errors are missed.

### Q7: What is the role of `@ControllerAdvice`?
**Answer**: It is a "Global Interceptor." It watches all Controllers and catches any exceptions they throw, allowing you to return a clean, formatted response (like `ResponseEntity`) instead of a crash page.

*Last Updated: Tuesday Jan 27, 2026*

Q: What is Lombok and why use @Data?
Answer: Lombok is a library that plugs into your editor and build tool to spice up your Java. @Data is a shortcut that bundles @Getter, @Setter, @ToString, and @RequiredArgsConstructor together. It keeps your model classes clean and readable.

Q: What is the difference between @Document and @Entity?
Answer:
@Document is used for NoSQL databases like MongoDB.
@Entity is used for Relational databases (SQL) like MySQL or PostgreSQL.

Q: Why does Kafka need Zookeeper?
Answer: In traditional Kafka, Zookeeper acts as the "Manager." It keeps track of which brokers are alive, who the "leader" of a topic is, and stores configuration data. Newer Kafka versions (KRaft) are removing this dependency, but Zookeeper mode is still very common and stable for learning.
Q: What are "Advertised Listeners"?
Answer: This is the address Kafka tells clients (like your Java app) to use. Since your Java app is running on your Mac (outside the Docker network) but Kafka is inside, you must tell Kafka to "advertise" itself as localhost:9092.
How does docker ps look now? Is the whale finally swimming?
Rules Followed:
Pattern Discovery (Infrastructure Orchestration)
Context Sensitivity
Configuration Management (Docker Compose)

## Stage 7: Event-Driven Infrastructure (Kafka)
- **Goal**: Implement an asynchronous messaging system to decouple the Java service from the future Go service.
- **Tech Stack**: Docker Compose, Zookeeper, Kafka (Confluent 7.4.0).
- **Status**: Completed.
- **Key Resolution**: 
    - **Kafka Versioning**: Resolved the `KAFKA_PROCESS_ROLES` error by pinning the Kafka image to `7.4.0`. Newer versions (7.5+) default to KRaft mode, which conflicts with a Zookeeper-based setup.
    - **Orchestration**: Migrated from individual `docker run` commands to `docker-compose.yml` to manage service dependencies and internal networking.

---

## 🧠 Knowledge Base: New Q&A

### Q8: What was the root cause of the `KAFKA_PROCESS_ROLES` error?
**Answer**: Modern Kafka images (KRaft mode) require this variable to define the node's role (controller, broker, or both). Since we are using the traditional Zookeeper-managed mode, the startup script in the `latest` image was failing a "sanity check." Pinning to version `7.4.0` ensures compatibility with Zookeeper.

### Q9: Why use Docker Compose instead of individual `docker run` commands?
**Answer**: As the system grows (Redis, Mongo, Zookeeper, Kafka), managing ports, networks, and startup order manually becomes impossible. Docker Compose allows you to define the entire "stack" in one file and start it with one command (`docker-compose up -d`).

### Q10: What is the benefit of the `depends_on` attribute in Docker Compose?
**Answer**: It controls the startup order. For example, it ensures Zookeeper starts before Kafka, preventing Kafka from crashing because it can't find its manager.

---

## 🏗 Updated Infrastructure (docker-compose.yml)
| Service | Port | Role |
| :--- | :--- | :--- |
| `sms-redis` | 6379 | Fast Cache (Blocklist) |
| `sms-mongo` | 27017 | Persistent Storage (via Go Service) |
| `sms-zookeeper` | 2181 | Kafka Manager |
| `sms-kafka` | 9092 | Event Bus (Async Messaging) |

---
*Last Updated: Tuesday Jan 28, 2026*

---

## Stage 8: Kafka Producer Implementation (Java)
- **Goal**: Enable the Java service to publish "SMS Sent" events for downstream consumption.
- **Tech Stack**: Spring Kafka, Jackson (JSON Serialization).
- **Implementation Highlights**:
    - **Externalized Configuration**: Moved Kafka bootstrap servers and serialization settings to `application.properties` to maintain environment-agnostic code.
    - **Asynchronous Publishing**: Implemented `KafkaTemplate` with callbacks (`addCallback`) to ensure the main SMS flow isn't blocked by Kafka network latency.
    - **Order Guarantee**: Used the `phoneNumber` as the Kafka **Message Key**. This ensures all logs for a specific user are routed to the same partition, preserving chronological order.
    - **Durability**: Configured `acks=all` to ensure messages are replicated across brokers before acknowledging success.

---

## 🧠 Knowledge Base: Advanced Kafka Q&A

### Q11: Why use the Phone Number as a Kafka Key?
**Answer**: In Kafka, messages with the same key are guaranteed to land in the same partition. This is critical for distributed systems to ensure that if you send "Message A" then "Message B" to the same user, any downstream service (like our Go service) processes them in that exact order.

### Q12: What is the benefit of `acks=all`?
**Answer**: It is the highest level of data safety. It tells the producer to wait until the leader and all followers have written the message. While slightly slower than `acks=1`, it prevents data loss during broker failures—a non-negotiable requirement for audit logs.

### Q13: Why use JSON for a Polyglot system?
**Answer**: JSON is the "universal language." While formats like Avro are more efficient, JSON allows our Java service to produce data that a Go, Python, or Node.js service can parse instantly without sharing complex library dependencies or schema files in the early stages.

*Last Updated: Thursday Jan 29, 2026*