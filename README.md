# Java Concepts

Java language, JVM, concurrency, Spring and system design from [@dsa.java.hub](https://instagram.com/dsa.java.hub).
Data structures and LeetCode problems live in the sister repo [dsaproblems](https://github.com/thejavadsahub/dsaproblems).

## What's in here

| Folder | What is in it |
|---|---|
| `bugspots/` | Intentionally buggy code: try to spot the bug before checking the fix |
| `collections/` | List, Set, Map, HashMap internals, iterators |
| `concurrency/` | Threads, locks, volatile, thread pools, virtual threads, CompletableFuture, ThreadLocal |
| `database/` | Indexes, N+1 queries, transactions, SQL vs NoSQL (plain-Java models of what a database does) |
| `exceptions/` | Checked and unchecked exceptions, custom exceptions, try-with-resources |
| `functional/` | Lambdas, functional interfaces, streams, Optional |
| `fundamentals/` | Variables, autoboxing, generics, Strings, Java 21 features |
| `memory/` | Stack vs heap, garbage collection, JIT warm-up, G1 vs ZGC |
| `oop/` | Encapsulation, inheritance, polymorphism, interfaces, enums, access modifiers |
| `quicktips/` | Short, focused tips and comparisons |
| `security/` | JWT |
| `spring/` | Plain-Java models of what Spring does: request flow, dependency injection, auto-configuration |
| `springboot/` | A real Spring Boot 4 project with Gradle (the only folder with a build tool) |
| `systemdesign/` | System design simulations: caching, scaling, queues, reliability, full designs |
| `web/` | REST API design and status codes |

## How to run

Everything except `springboot/` needs no build tool - just plain `javac`/`java`, from this repo's root:

```bash
javac -d . fundamentals/VariablesAndVar.java
java fundamentals.VariablesAndVar
```

Every folder is its own Java package (matching the folder name exactly), so the class to run is `<folder>.<ClassName>`.
A few files print more with extra JVM flags: `memory/GcGenerations.java` explains the GC logging flags in its header comment.

## Spring Boot demos (`springboot/`)

A real Spring Boot 4 project (Java 21, Gradle). It is the only folder with a build tool. The Gradle wrapper downloads
Gradle and the libraries the first time, so you only need JDK 21 and an internet connection.

```bash
cd springboot
./gradlew test               # starts each demo and checks the lines that tell its story (Windows: gradlew.bat test)
./gradlew runTransactional   # @Transactional is ignored on self-invocation, and the fix
./gradlew runSingleton       # a singleton bean with per-user state mixes up users, and the fix
./gradlew runLazyloading     # LazyInitializationException and two fixes
./gradlew runAdvice          # one @RestControllerAdvice for every controller
./gradlew runSecuritychain   # the real Spring Security filter chain, in order
```

More detail: [springboot/README.md](springboot/README.md).

## Roadmaps

### Java backend roadmap 2026

1. **Core Java**: syntax, OOP, exceptions  
   [VariablesAndVar](fundamentals/VariablesAndVar.java), [PolymorphismDemo](oop/PolymorphismDemo.java), [CheckedVsUncheckedExceptions](exceptions/CheckedVsUncheckedExceptions.java)
2. **Collections + Streams**: List / Map, lambdas, streams  
   [MapOverview](collections/MapOverview.java), [LambdaExpressionsDemo](functional/LambdaExpressionsDemo.java), [StreamsApiBasics](functional/StreamsApiBasics.java)
3. **DSA**: arrays, hashing, trees  
   [dsaproblems](https://github.com/thejavadsahub/dsaproblems)
4. **SQL**: joins, indexes, transactions  
   [DatabaseIndexDemo](database/DatabaseIndexDemo.java), [DirtyReadDemo](database/DirtyReadDemo.java), [SqlVsNoSqlDemo](database/SqlVsNoSqlDemo.java)
5. **Spring Boot**: DI, REST, config  
   [DependencyInjectionDemo](spring/DependencyInjectionDemo.java), [RequestFlowDemo](spring/RequestFlowDemo.java), [AutoConfigurationDemo](spring/AutoConfigurationDemo.java), [RestApiDemo](web/RestApiDemo.java)
6. **Spring Data JPA**: entities, repositories, N+1  
   [NPlusOneDemo](database/NPlusOneDemo.java), [LazyLoadingDemo](springboot/src/main/java/demos/lazyloading/LazyLoadingDemo.java)
7. **Testing**: JUnit 5, Mockito, Testcontainers (only JUnit 5 so far)  
   [DemoOutputTest](springboot/src/test/java/demos/DemoOutputTest.java)
8. **Git + Gradle**: branches, PRs, builds (Gradle only so far)  
   [build](springboot/build.gradle)
9. **Docker**: images, containers, compose  
   _no code yet_
10. **Deploy**: CI/CD, cloud, logs  
   _no code yet_

### System design roadmap

1. **Fundamentals**: Latency, Throughput, Scale up/out  
   [UrlRequestJourney](systemdesign/UrlRequestJourney.java), [CachingLevels](systemdesign/CachingLevels.java)
2. **Load Balancing**: Round robin, Least conn  
   [LoadBalancerDemo](systemdesign/LoadBalancerDemo.java), [GatewayVsLoadBalancerVsProxy](systemdesign/GatewayVsLoadBalancerVsProxy.java)
3. **Caching**: LRU, CDN, Cache-aside  
   [LruCacheDemo](systemdesign/LruCacheDemo.java), [CdnLatencySim](systemdesign/CdnLatencySim.java), [CacheWriteStrategies](systemdesign/CacheWriteStrategies.java), [CacheStampedeDemo](systemdesign/CacheStampedeDemo.java)
4. **Databases**: SQL vs NoSQL, Indexes, Transactions  
   [SqlVsNoSqlDemo](database/SqlVsNoSqlDemo.java), [DatabaseIndexDemo](database/DatabaseIndexDemo.java), [DirtyReadDemo](database/DirtyReadDemo.java), [OptimisticVsPessimisticLocking](systemdesign/OptimisticVsPessimisticLocking.java), [ConnectionPoolDemo](systemdesign/ConnectionPoolDemo.java)
5. **Scaling Data**: Replication, Sharding, Consistent hash  
   [ReplicationSim](systemdesign/ReplicationSim.java), [ReadReplicaLag](systemdesign/ReadReplicaLag.java), [ShardingSim](systemdesign/ShardingSim.java), [ConsistentHashingDemo](systemdesign/ConsistentHashingDemo.java), [ShardedCounterDemo](systemdesign/ShardedCounterDemo.java)
6. **Async & Limits**: Message queue, Rate limiter  
   [MessageQueueSim](systemdesign/MessageQueueSim.java), [KafkaPartitionsConsumerGroups](systemdesign/KafkaPartitionsConsumerGroups.java), [RateLimiterDemo](systemdesign/RateLimiterDemo.java)
7. **Reliability**: CAP, Circuit breaker, Idempotency  
   [CapTheoremSim](systemdesign/CapTheoremSim.java), [CircuitBreakerSim](systemdesign/CircuitBreakerSim.java), [IdempotencyDemo](systemdesign/IdempotencyDemo.java), [RetryBackoffJitter](systemdesign/RetryBackoffJitter.java), [OutboxPattern](systemdesign/OutboxPattern.java), [SagaPattern](systemdesign/SagaPattern.java)
8. **Full Designs**: URL shortener, News feed, Chat  
   [UrlShortener](systemdesign/UrlShortener.java), [NewsFeedFanout](systemdesign/NewsFeedFanout.java), [ChatDeliveryTicks](systemdesign/ChatDeliveryTicks.java)

### Java backend interview checklist

1. **Collections**: HashMap, ArrayList vs Linked, Comparator  
   [HashMapBuckets](collections/HashMapBuckets.java), [ArrayListVsLinkedList](collections/ArrayListVsLinkedList.java), [ComparableVsComparator](collections/ComparableVsComparator.java)
2. **Strings**: == vs equals, String pool, Immutable  
   [StringPoolDemo](fundamentals/StringPoolDemo.java), [StringImmutabilityDemo](fundamentals/StringImmutabilityDemo.java), [IntegerCacheDemo](fundamentals/IntegerCacheDemo.java)
3. **JVM Memory & GC**: Stack vs heap, Young / old gen  
   [StackVsHeapDemo](memory/StackVsHeapDemo.java), [GcGenerations](memory/GcGenerations.java), [G1VsZgcPauses](memory/G1VsZgcPauses.java)
4. **Concurrency**: Deadlock, volatile, Thread pool  
   [DeadlockDemo](concurrency/DeadlockDemo.java), [VolatileVisibilityDemo](concurrency/VolatileVisibilityDemo.java), [ThreadPoolDemo](concurrency/ThreadPoolDemo.java)
5. **Modern Java**: Virtual threads, Streams, Optional  
   [VirtualThreadsDemo](concurrency/VirtualThreadsDemo.java), [StreamsApiBasics](functional/StreamsApiBasics.java), [OptionalClassDemo](functional/OptionalClassDemo.java), [Java21Features](fundamentals/Java21Features.java)
6. **Spring Core**: DI / IoC, Auto-config, Request flow  
   [DependencyInjectionDemo](spring/DependencyInjectionDemo.java), [AutoConfigurationDemo](spring/AutoConfigurationDemo.java), [RequestFlowDemo](spring/RequestFlowDemo.java)
7. **Data Access**: N+1 queries, Transactions  
   [NPlusOneDemo](database/NPlusOneDemo.java), [DirtyReadDemo](database/DirtyReadDemo.java)
8. **APIs & Security**: REST + status, JWT  
   [RestApiDemo](web/RestApiDemo.java), [JwtDemo](security/JwtDemo.java)

## Topic index

Every plain-Java file in this repo (the Spring Boot project has its own [README](springboot/README.md)).

| Folder | Topic | File |
|---|---|---|
| `bugspots/` | Spot the bug: Concurrent modification bug | [ConcurrentModificationBug](bugspots/ConcurrentModificationBug.java) |
| `collections/` | ArrayList vs LinkedList for get(i) and add(0, x) | [ArrayListVsLinkedList](collections/ArrayListVsLinkedList.java) |
| `collections/` | Comparable vs Comparator | [ComparableVsComparator](collections/ComparableVsComparator.java) |
| `collections/` | Fail-fast iterators and ConcurrentModificationException | [FailFastIteratorDemo](collections/FailFastIteratorDemo.java) |
| `collections/` | First non repeating char | [FirstNonRepeatingChar](collections/FirstNonRepeatingChar.java) |
| `collections/` | How HashMap picks a bucket for a key | [HashMapBuckets](collections/HashMapBuckets.java) |
| `collections/` | Hash map internals | [HashMapInternals](collections/HashMapInternals.java) |
| `collections/` | List.of vs Collections.unmodifiableList | [ListOfVsUnmodifiableList](collections/ListOfVsUnmodifiableList.java) |
| `collections/` | List overview | [ListOverview](collections/ListOverview.java) |
| `collections/` | Map overview | [MapOverview](collections/MapOverview.java) |
| `collections/` | Remove duplicates with set | [RemoveDuplicatesWithSet](collections/RemoveDuplicatesWithSet.java) |
| `collections/` | Set overview | [SetOverview](collections/SetOverview.java) |
| `concurrency/` | CompletableFuture: 3 independent calls of about 1 second each, one after another vs all at once | [CompletableFutureParallel](concurrency/CompletableFutureParallel.java) |
| `concurrency/` | Concurrent collections intro | [ConcurrentCollectionsIntro](concurrency/ConcurrentCollectionsIntro.java) |
| `concurrency/` | Deadlock and the lock-ordering fix | [DeadlockDemo](concurrency/DeadlockDemo.java) |
| `concurrency/` | Race condition demo | [RaceConditionDemo](concurrency/RaceConditionDemo.java) |
| `concurrency/` | ReentrantLock vs synchronized when the lock is busy | [ReentrantLockVsSynchronized](concurrency/ReentrantLockVsSynchronized.java) |
| `concurrency/` | Synchronized keyword demo | [SynchronizedKeywordDemo](concurrency/SynchronizedKeywordDemo.java) |
| `concurrency/` | ThreadLocal leak on a reused pool thread | [ThreadLocalLeak](concurrency/ThreadLocalLeak.java) |
| `concurrency/` | Thread pool vs new Thread() for every task | [ThreadPoolDemo](concurrency/ThreadPoolDemo.java) |
| `concurrency/` | Thread vs runnable | [ThreadVsRunnable](concurrency/ThreadVsRunnable.java) |
| `concurrency/` | Virtual threads (Java 21) vs platform threads | [VirtualThreadsDemo](concurrency/VirtualThreadsDemo.java) |
| `concurrency/` | volatile and visibility | [VolatileVisibilityDemo](concurrency/VolatileVisibilityDemo.java) |
| `database/` | Database index: full table scan vs B-tree lookup | [DatabaseIndexDemo](database/DatabaseIndexDemo.java) |
| `database/` | Transactions: dirty read vs READ COMMITTED | [DirtyReadDemo](database/DirtyReadDemo.java) |
| `database/` | The N+1 query problem (what JPA does with a LAZY @OneToMany inside a loop) | [NPlusOneDemo](database/NPlusOneDemo.java) |
| `database/` | SQL vs NoSQL: the same 3 orders stored in two data models | [SqlVsNoSqlDemo](database/SqlVsNoSqlDemo.java) |
| `exceptions/` | Checked vs unchecked exceptions | [CheckedVsUncheckedExceptions](exceptions/CheckedVsUncheckedExceptions.java) |
| `exceptions/` | Custom exception and try with resources | [CustomExceptionAndTryWithResources](exceptions/CustomExceptionAndTryWithResources.java) |
| `functional/` | Functional interface demo | [FunctionalInterfaceDemo](functional/FunctionalInterfaceDemo.java) |
| `functional/` | Lambda expressions demo | [LambdaExpressionsDemo](functional/LambdaExpressionsDemo.java) |
| `functional/` | map vs flatMap in streams | [MapVsFlatMap](functional/MapVsFlatMap.java) |
| `functional/` | Optional class demo | [OptionalClassDemo](functional/OptionalClassDemo.java) |
| `functional/` | Optional: 3 right ways to use it and 3 wrong ones | [OptionalRightAndWrong](functional/OptionalRightAndWrong.java) |
| `functional/` | Streams API basics | [StreamsApiBasics](functional/StreamsApiBasics.java) |
| `fundamentals/` | Generics basics demo | [GenericsBasicsDemo](fundamentals/GenericsBasicsDemo.java) |
| `fundamentals/` | The Integer cache: why 127 == 127 is true but 128 == 128 is false | [IntegerCacheDemo](fundamentals/IntegerCacheDemo.java) |
| `fundamentals/` | Java 21 features that remove boilerplate: records, sealed interfaces and pattern-matching switch | [Java21Features](fundamentals/Java21Features.java) |
| `fundamentals/` | String + in a loop vs StringBuilder | [StringConcatBenchmark](fundamentals/StringConcatBenchmark.java) |
| `fundamentals/` | Why String is immutable | [StringImmutabilityDemo](fundamentals/StringImmutabilityDemo.java) |
| `fundamentals/` | == vs equals() and the String pool | [StringPoolDemo](fundamentals/StringPoolDemo.java) |
| `fundamentals/` | Variables and var | [VariablesAndVar](fundamentals/VariablesAndVar.java) |
| `fundamentals/` | Wrapper autoboxing demo | [WrapperAutoboxingDemo](fundamentals/WrapperAutoboxingDemo.java) |
| `memory/` | G1 vs ZGC: the same workload, two garbage collectors, real pause times | [G1VsZgcPauses](memory/G1VsZgcPauses.java) |
| `memory/` | Garbage collection basics | [GarbageCollectionBasics](memory/GarbageCollectionBasics.java) |
| `memory/` | Java GC: the young generation (Eden + survivor spaces) and the old generation | [GcGenerations](memory/GcGenerations.java) |
| `memory/` | JIT warm-up: the first call of a method is slow, the 10,000th is fast | [JitWarmupDemo](memory/JitWarmupDemo.java) |
| `memory/` | Stack vs heap demo | [StackVsHeapDemo](memory/StackVsHeapDemo.java) |
| `oop/` | Abstraction demo | [AbstractionDemo](oop/AbstractionDemo.java) |
| `oop/` | Access modifiers demo | [AccessModifiersDemo](oop/AccessModifiersDemo.java) |
| `oop/` | Constructor chaining | [ConstructorChaining](oop/ConstructorChaining.java) |
| `oop/` | Encapsulation demo | [EncapsulationDemo](oop/EncapsulationDemo.java) |
| `oop/` | Enums demo | [EnumsDemo](oop/EnumsDemo.java) |
| `oop/` | Equals hash code contract | [EqualsHashCodeContract](oop/EqualsHashCodeContract.java) |
| `oop/` | Final keyword demo | [FinalKeywordDemo](oop/FinalKeywordDemo.java) |
| `oop/` | Immutable class demo | [ImmutableClassDemo](oop/ImmutableClassDemo.java) |
| `oop/` | Inheritance demo | [InheritanceDemo](oop/InheritanceDemo.java) |
| `oop/` | Interface vs abstract class | [InterfaceVsAbstractClass](oop/InterfaceVsAbstractClass.java) |
| `oop/` | Overloading vs overriding | [OverloadingVsOverriding](oop/OverloadingVsOverriding.java) |
| `oop/` | Polymorphism demo | [PolymorphismDemo](oop/PolymorphismDemo.java) |
| `oop/` | Static vs instance | [StaticVsInstance](oop/StaticVsInstance.java) |
| `oop/` | This vs super | [ThisVsSuper](oop/ThisVsSuper.java) |
| `quicktips/` | List vs set vs map | [ListVsSetVsMap](quicktips/ListVsSetVsMap.java) |
| `security/` | JWT (HS256) auth flow | [JwtDemo](security/JwtDemo.java) |
| `spring/` | Spring Boot auto-configuration: conditions decide which beans appear | [AutoConfigurationDemo](spring/AutoConfigurationDemo.java) |
| `spring/` | Dependency injection / IoC in Spring | [DependencyInjectionDemo](spring/DependencyInjectionDemo.java) |
| `spring/` | How a Spring Boot request flows: Controller -> Service -> Repository -> database, and back | [RequestFlowDemo](spring/RequestFlowDemo.java) |
| `systemdesign/` | Bloom filter for "is this username taken?" | [BloomFilterDemo](systemdesign/BloomFilterDemo.java) |
| `systemdesign/` | Cache stampede (thundering herd) | [CacheStampedeDemo](systemdesign/CacheStampedeDemo.java) |
| `systemdesign/` | Cache write strategies on a shopping cart: write-through, write-back and write-around | [CacheWriteStrategies](systemdesign/CacheWriteStrategies.java) |
| `systemdesign/` | The 5 levels of caching between a user and the data: browser, CDN, app memory, Redis, DB buffer | [CachingLevels](systemdesign/CachingLevels.java) |
| `systemdesign/` | CAP theorem: two replicas of the value x | [CapTheoremSim](systemdesign/CapTheoremSim.java) |
| `systemdesign/` | CDN: edge servers vs one origin | [CdnLatencySim](systemdesign/CdnLatencySim.java) |
| `systemdesign/` | Chat delivery ticks: sent, delivered, read | [ChatDeliveryTicks](systemdesign/ChatDeliveryTicks.java) |
| `systemdesign/` | Circuit breaker | [CircuitBreakerSim](systemdesign/CircuitBreakerSim.java) |
| `systemdesign/` | Connection pool: why opening a database connection for every request is slow | [ConnectionPoolDemo](systemdesign/ConnectionPoolDemo.java) |
| `systemdesign/` | Consistent hashing vs hash % N when a 4th server joins 3 existing ones | [ConsistentHashingDemo](systemdesign/ConsistentHashingDemo.java) |
| `systemdesign/` | CQRS: Command Query Responsibility Segregation | [CqrsDemo](systemdesign/CqrsDemo.java) |
| `systemdesign/` | Distributed lock: the last item in stock and two servers that both try to sell it | [DistributedLockDemo](systemdesign/DistributedLockDemo.java) |
| `systemdesign/` | API gateway vs load balancer vs reverse proxy: one request goes through each box | [GatewayVsLoadBalancerVsProxy](systemdesign/GatewayVsLoadBalancerVsProxy.java) |
| `systemdesign/` | Geohash: find the drivers near you without checking every driver | [GeohashDemo](systemdesign/GeohashDemo.java) |
| `systemdesign/` | Idempotency: the double-charge bug | [IdempotencyDemo](systemdesign/IdempotencyDemo.java) |
| `systemdesign/` | Inverted index: searching "redmi" without scanning product rows | [InvertedIndexDemo](systemdesign/InvertedIndexDemo.java) |
| `systemdesign/` | Kafka partitions and consumer groups | [KafkaPartitionsConsumerGroups](systemdesign/KafkaPartitionsConsumerGroups.java) |
| `systemdesign/` | Load balancer: round robin vs least connections | [LoadBalancerDemo](systemdesign/LoadBalancerDemo.java) |
| `systemdesign/` | LRU cache with a capacity of 4 | [LruCacheDemo](systemdesign/LruCacheDemo.java) |
| `systemdesign/` | Message queue in a traffic spike | [MessageQueueSim](systemdesign/MessageQueueSim.java) |
| `systemdesign/` | Monolith vs microservices with 4 features: Users, Orders, Payments and Search | [MonolithVsMicroservices](systemdesign/MonolithVsMicroservices.java) |
| `systemdesign/` | News feed: fan-out on write (push) vs fan-out on read (pull) | [NewsFeedFanout](systemdesign/NewsFeedFanout.java) |
| `systemdesign/` | Offset pagination vs cursor (keyset) pagination | [OffsetVsCursorPagination](systemdesign/OffsetVsCursorPagination.java) |
| `systemdesign/` | One iPhone left, two buyers (A and B) at the same moment | [OptimisticVsPessimisticLocking](systemdesign/OptimisticVsPessimisticLocking.java) |
| `systemdesign/` | Outbox pattern: saving an order AND telling other services about it | [OutboxPattern](systemdesign/OutboxPattern.java) |
| `systemdesign/` | Polling vs WebSockets for a chat | [PollingVsWebSocket](systemdesign/PollingVsWebSocket.java) |
| `systemdesign/` | Rate limiting: at most 4 requests per 4 seconds, fixed window vs sliding window | [RateLimiterDemo](systemdesign/RateLimiterDemo.java) |
| `systemdesign/` | Read replica lag | [ReadReplicaLag](systemdesign/ReadReplicaLag.java) |
| `systemdesign/` | Leader-follower replication with failover | [ReplicationSim](systemdesign/ReplicationSim.java) |
| `systemdesign/` | Retry storm: fixed-interval retries vs exponential backoff with jitter | [RetryBackoffJitter](systemdesign/RetryBackoffJitter.java) |
| `systemdesign/` | Saga pattern: one business action across several services, without a distributed transaction | [SagaPattern](systemdesign/SagaPattern.java) |
| `systemdesign/` | Sharded counter: the likes of a viral reel | [ShardedCounterDemo](systemdesign/ShardedCounterDemo.java) |
| `systemdesign/` | Sharding: one database vs 3 shards chosen by user_id % 3, with the same stream of queries | [ShardingSim](systemdesign/ShardingSim.java) |
| `systemdesign/` | What happens when you type flipkart.com and press Enter: the 6 stops of a request | [UrlRequestJourney](systemdesign/UrlRequestJourney.java) |
| `systemdesign/` | URL shortener end to end: a counter id becomes a short base62 code, and reads go through a cache | [UrlShortener](systemdesign/UrlShortener.java) |
| `web/` | REST API design and status codes, with a real HTTP server and client from the JDK | [RestApiDemo](web/RestApiDemo.java) |
