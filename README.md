# MemberShip

Spring Boot membership program implementation with H2, JPA, Swagger/OpenAPI, event processing, schedulers, seed data, and tests.

## Requirements

- Java 17+
- Gradle wrapper included

## Run

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat bootRun
```

## Useful URLs

- Health: `GET /actuator/health`
- Swagger UI: `/swagger-ui.html`
- H2 Console: `/h2-console`
- JDBC URL: `jdbc:h2:mem:membershipdb`
- User: `sa`
- Password: blank

## APIs

- `GET /plans`
- `GET /plans/{id}`
- `GET /tiers`
- `GET /tiers/{id}`
- `GET /membership-offerings`
- `GET /membership-offerings/{id}`
- `POST /subscriptions`
- `PUT /subscriptions/{id}/upgrade`
- `PUT /subscriptions/{id}/downgrade`
- `DELETE /subscriptions/{id}`
- `GET /subscriptions/users/{userId}`
- `GET /users/{userId}/membership-context`
- `POST /events/order-completed`

## Example Subscribe Request

```json
{
  "userId": 101,
  "offeringId": 1
}
```

## Seed Data

- Plans: `MONTHLY`, `QUARTERLY`, `YEARLY`
- Tiers: `SILVER`, `GOLD`, `PLATINUM`
- Offerings: all 9 plan/tier combinations
- Benefits:
  - Silver: free delivery, 5% electronics discount
  - Gold: free delivery, 10% electronics discount, early access
  - Platinum: free delivery, 15% electronics discount, priority support, exclusive coupon
- Rules:
  - Gold: order count >= 20 OR monthly spend >= 5000
  - Platinum: order count >= 50 AND monthly spend >= 20000

## Verify

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat test
```
