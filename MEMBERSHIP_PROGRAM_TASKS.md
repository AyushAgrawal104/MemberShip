# Membership Program - Task-Based Implementation Plan

Save the following as:

```text
MEMBERSHIP_PROGRAM_TASKS.md
```

---

# EPIC 1: Project Bootstrap

## Task 1.1 - Create Spring Boot Project

### Description

Create a Spring Boot application with required dependencies.

### Dependencies

* Spring Web
* Spring Data JPA
* H2 Database
* Lombok
* Spring Validation
* OpenAPI / Swagger
* JUnit 5

### Acceptance Criteria

* Application starts successfully.
* Health endpoint is accessible.

---

## Task 1.2 - Create Package Structure

### Description

Create project package structure.

### Packages

```text
controller
service
repository
entity
dto
mapper
strategy
factory
event
scheduler
exception
config
```

### Acceptance Criteria

* Package structure exists.
* Follows layered architecture.

---

## Task 1.3 - Configure H2 Database

### Description

Configure H2 and JPA.

### Acceptance Criteria

* H2 console accessible.
* Schema auto-created.
* Application starts successfully.

---

# EPIC 2: Core Domain Models

## Task 2.1 - Create MembershipPlan Entity

### Fields

```java
id
name
durationInDays
```

### Acceptance Criteria

* Table created successfully.

---

## Task 2.2 - Create MembershipTier Entity

### Fields

```java
id
name
rank
```

### Notes

```text
SILVER = 1
GOLD = 2
PLATINUM = 3
```

### Acceptance Criteria

* Table created successfully.

---

## Task 2.3 - Create MembershipOffering Entity

### Fields

```java
id
planId
tierId
price
active
```

### Acceptance Criteria

* Table created successfully.

---

## Task 2.4 - Create Subscription Entity

### Fields

```java
id
userId
offeringId
purchasedTierId
startDate
expiryDate
status
version
```

### Status Values

```java
ACTIVE
EXPIRED
CANCELLED
```

### Acceptance Criteria

* Table created successfully.
* Optimistic locking enabled using `@Version`.

---

## Task 2.5 - Create UserTierState Entity

### Fields

```java
userId
purchasedTierId
earnedTierId
effectiveTierId
lastEvaluatedAt
version
```

### Acceptance Criteria

* Table created successfully.

---

# EPIC 3: Benefits Framework

## Task 3.1 - Create BenefitType Enum

### Values

```java
FREE_DELIVERY
CATEGORY_DISCOUNT
ITEM_DISCOUNT
EARLY_ACCESS
PRIORITY_SUPPORT
EXCLUSIVE_COUPON
```

---

## Task 3.2 - Create ScopeType Enum

### Values

```java
CATEGORY
PRODUCT
PRODUCT_GROUP
```

---

## Task 3.3 - Create TierBenefit Entity

### Fields

```java
id
tierId
benefitType
scopeType
scopeId
configJson
```

### Acceptance Criteria

* Table created successfully.

---

# EPIC 4: Tier Rule Engine

## Task 4.1 - Create RuleType Enum

### Values

```java
ORDER_COUNT
MONTHLY_SPEND
COHORT
```

---

## Task 4.2 - Create TierRuleConfig Entity

### Fields

```java
id
tierId
ruleType
operator
value
```

---

## Task 4.3 - Create TierRuleGroup Entity

### Fields

```java
id
tierId
operator
```

### Supported Operators

```java
AND
OR
```

---

## Task 4.4 - Create TierRule Strategy Interface

### Contract

```java
boolean evaluate(...)
```

### Acceptance Criteria

* Interface created.

---

## Task 4.5 - Implement OrderCountRule

### Acceptance Criteria

* Evaluates order count rule.

---

## Task 4.6 - Implement MonthlySpendRule

### Acceptance Criteria

* Evaluates monthly spend rule.

---

## Task 4.7 - Implement CohortRule

### Acceptance Criteria

* Evaluates cohort rule.

---

## Task 4.8 - Implement TierRuleFactory

### Responsibilities

* Resolve rule implementation dynamically.

### Acceptance Criteria

* No if-else chain for rule execution.

---

## Task 4.9 - Implement RuleEngineService

### Responsibilities

* Evaluate rule groups.
* Support AND.
* Support OR.

### Acceptance Criteria

* Rule composition works correctly.

---

# EPIC 5: Subscription Management

## Task 5.1 - Implement SubscriptionService

### Features

* Subscribe
* Upgrade
* Downgrade
* Cancel

### Acceptance Criteria

* Subscription lifecycle supported.

---

## Task 5.2 - Implement Tier Floor Logic

### Rule

```java
effectiveTier =
max(
    purchasedTier,
    earnedTier
)
```

### Acceptance Criteria

* User never falls below purchased tier while subscription is active.

---

## Task 5.3 - Implement EffectiveTierService

### Responsibilities

* Centralize tier floor calculations.

### Acceptance Criteria

* Effective tier logic reused everywhere.

---

# EPIC 6: Benefit Resolution Engine

## Task 6.1 - Create BenefitHandler Strategy

### Contract

```java
BenefitResult apply(...)
```

---

## Task 6.2 - Implement FreeDeliveryBenefitHandler

---

## Task 6.3 - Implement CategoryDiscountBenefitHandler

---

## Task 6.4 - Implement ProductDiscountBenefitHandler

---

## Task 6.5 - Implement EarlyAccessBenefitHandler

---

## Task 6.6 - Implement PrioritySupportBenefitHandler

---

## Task 6.7 - Implement CouponBenefitHandler

---

## Task 6.8 - Implement BenefitHandlerFactory

### Responsibilities

* Resolve benefit handler dynamically.

### Acceptance Criteria

* No if-else chain.

---

## Task 6.9 - Implement BenefitResolverService

### Responsibilities

* Load benefits for effective tier.
* Resolve applicable benefits.

### Acceptance Criteria

* Benefits returned correctly.

---

# EPIC 7: User Order Statistics

## Task 7.1 - Create MonthlyUserStats Entity

### Fields

```java
id
userId
month
orderCount
totalSpend
version
```

### Acceptance Criteria

* Table created successfully.

---

## Task 7.2 - Implement StatsService

### Responsibilities

* Increment order count.
* Increment spend.

### Acceptance Criteria

* User stats updated correctly.

---

# EPIC 8: Event-Driven Architecture

## Task 8.1 - Create OrderCompletedEvent

### Fields

```java
eventId
orderId
userId
amount
timestamp
```

---

## Task 8.2 - Configure BlockingQueue

### Implementation

```java
LinkedBlockingQueue<OrderCompletedEvent>
```

### Acceptance Criteria

* Queue bean created.

---

## Task 8.3 - Implement EventPublisher

### Responsibilities

```java
queue.put(event)
```

### Acceptance Criteria

* Event successfully published.

---

## Task 8.4 - Implement MembershipEventConsumer

### Responsibilities

```java
queue.take()
```

### Acceptance Criteria

* Consumer runs continuously in background.

---

## Task 8.5 - Implement Event Processing Workflow

### Flow

```text
Order Completed
      |
Publish Event
      |
Consume Event
      |
Update Stats
      |
Evaluate Tier
      |
Update Effective Tier
```

### Acceptance Criteria

* End-to-end event processing works.

---

# EPIC 9: Idempotency

## Task 9.1 - Create ProcessedEvent Entity

### Fields

```java
eventId
processedAt
```

---

## Task 9.2 - Implement Duplicate Event Protection

### Logic

```java
if(alreadyProcessed) {
    return;
}
```

### Acceptance Criteria

* Same event processed only once.

---

# EPIC 10: Scheduler Framework

## Task 10.1 - Enable Scheduling

### Acceptance Criteria

* Spring scheduler enabled.

---

## Task 10.2 - Implement MembershipExpiryScheduler

### Workflow

```text
ACTIVE

expiryDate < currentDate

=> EXPIRED
```

### Acceptance Criteria

* Expired memberships updated.

---

## Task 10.3 - Implement TierRecalculationScheduler

### Workflow

```text
Load Stats

Evaluate Tier

Apply Tier Floor

Persist Results
```

### Purpose

Handle users with no recent orders.

### Acceptance Criteria

* Tier recalculation occurs without new events.

---

# EPIC 11: Checkout Integration

## Task 11.1 - Create MembershipContext DTO

### Fields

```java
subscriptionStatus
effectiveTier
benefits
```

---

## Task 11.2 - Implement MembershipContextService

### Workflow

```text
Load Subscription

Determine Effective Tier

Resolve Benefits

Return Context
```

### Acceptance Criteria

* Membership context assembled correctly.

---

## Task 11.3 - Implement Membership Context API

### Endpoint

```http
GET /users/{userId}/membership-context
```

### Acceptance Criteria

* Checkout service can consume membership benefits.

---

# EPIC 12: REST APIs

## Task 12.1 - Plans API

### Endpoints

```http
GET /plans
GET /plans/{id}
```

---

## Task 12.2 - Tiers API

### Endpoints

```http
GET /tiers
GET /tiers/{id}
```

---

## Task 12.3 - Offerings API

### Endpoints

```http
GET /membership-offerings
GET /membership-offerings/{id}
```

---

## Task 12.4 - Subscribe API

### Endpoint

```http
POST /subscriptions
```

---

## Task 12.5 - Upgrade API

### Endpoint

```http
PUT /subscriptions/{id}/upgrade
```

---

## Task 12.6 - Downgrade API

### Endpoint

```http
PUT /subscriptions/{id}/downgrade
```

---

## Task 12.7 - Cancel API

### Endpoint

```http
DELETE /subscriptions/{id}
```

---

## Task 12.8 - Membership Status API

### Endpoint

```http
GET /subscriptions/users/{userId}
```

---

# EPIC 13: Seed Data

## Task 13.1 - Seed Membership Plans

### Values

```text
MONTHLY
QUARTERLY
YEARLY
```

---

## Task 13.2 - Seed Membership Tiers

### Values

```text
SILVER
GOLD
PLATINUM
```

---

## Task 13.3 - Seed Membership Offerings

### Requirement

Create all 9 combinations.

---

## Task 13.4 - Seed Benefits

### Silver

```text
Free Delivery
5% Electronics Discount
```

### Gold

```text
Free Delivery
10% Electronics Discount
Early Access
```

### Platinum

```text
Free Delivery
15% Electronics Discount
Priority Support
Exclusive Coupon
```

---

## Task 13.5 - Seed Tier Rules

### Gold

```text
Order Count >= 20

OR

Monthly Spend >= 5000
```

### Platinum

```text
Order Count >= 50

AND

Monthly Spend >= 20000
```

---

# EPIC 14: Testing

## Task 14.1 - Test Subscription Service

---

## Task 14.2 - Test Rule Engine

---

## Task 14.3 - Test Benefit Resolver

---

## Task 14.4 - Test Tier Floor Logic

---

## Task 14.5 - Test Event Processing

---

## Task 14.6 - Test Scheduler Logic

---

## Task 14.7 - Test Idempotency Logic

---

# Final Deliverables

* Runnable Spring Boot Application
* H2 Database
* OpenAPI / Swagger Documentation
* Unit Tests
* Seed Data
* README
* SOLID Design
* Clean Architecture
* Event-Driven Processing
* Checkout Integration Contract
* Production-Ready Code Structure
