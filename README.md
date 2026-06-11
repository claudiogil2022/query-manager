# VMetrix Query Manager - Technical Challenge

Proof of Concept for a metadata-driven query engine that builds dynamic SQL from a high-level REST payload.

## What was implemented

- Metadata-driven model loaded from `META_*` tables at runtime.
- Logical entities and camelCase fields mapped to physical tables/columns.
- Automatic JOIN resolution based on relationship metadata.
- Nested filter groups with recursive `AND` / `OR` processing.
- Comparator validation by data type (`string`, `number`, `date`, `timestamp`).
- Bind parameters only (`:p1`, `:p2`, ...), with no value concatenation in SQL.
- API endpoints:
  - `POST /api/query/build`
  - `POST /api/query/validate`
  - `GET /api/metadata/entities`
  - `GET /api/metadata/comparators`
- Bonus endpoints kept:
  - `POST /api/query/execute`
  - `POST /api/metadata/reload`

## Data model and seed data

The DDL and seed scripts are under:

- `src/main/resources/schema.sql`
- `src/main/resources/data.sql`

They include:

- Business tables: `TRANSACTION`, `INSTRUMENT`, `PARTY`
- Metadata tables: `META_ENTITY`, `META_FIELD`, `META_RELATIONSHIP`, `META_COMPARATOR`
- Mandatory seed data from the challenge:
  - 10 `PARTY` rows
  - 8 `INSTRUMENT` rows
  - 15 `TRANSACTION` rows

## Run locally

Prerequisites:

- Java 8+
- Maven 3.8+

Run:

```bash
mvn spring-boot:run
```

API base URL:

- `http://localhost:8080`

Swagger UI:

- `http://localhost:8080/swagger-ui.html`

H2 console:

- `http://localhost:8080/h2-console`

## Run tests

```bash
mvn test
```

## Example payload (`POST /api/query/build`)

```json
{
  "select": [
    { "entity": "transaction", "field": "txnDate" },
    { "entity": "transaction", "field": "amount" },
    { "entity": "instrument", "field": "ticker" },
    { "entity": "counterparty", "field": "partyName", "alias": "counterpartyName" }
  ],
  "filters": {
    "operator": "AND",
    "conditions": [
      { "entity": "transaction", "field": "status", "comparator": "equals", "value": "SETTLED" },
      { "entity": "transaction", "field": "amount", "comparator": "greaterThan", "value": 1000000 }
    ]
  },
  "sorting": [
    { "entity": "transaction", "field": "txnDate", "direction": "desc" }
  ],
  "maxResults": 500
}
```

## Design decisions and patterns

- **Builder/orchestrator style** in `SqlBuilderService` to coordinate validation + SQL generation.
- **Composite pattern** in `FilterNode` for recursive filter trees.
- **Strategy-like metadata lookup** in `MetadataCache` + `MetadataService` to decouple metadata from engine code.
- **Separation of concerns**:
  - `ValidationService`: semantic request validation
  - `JoinResolver`: graph traversal and join path resolution
  - `FilterProcessor`: filter SQL + bind parameter conversion
  - `SqlGenerator`: final SQL assembly

## AI usage in development

### Which AI tool(s) were used

- AI pair-programming assistant in the IDE (JetBrains integration).

### Tasks where AI helped

- Refactoring request/response DTOs to the challenge contract.
- Reworking SQL generation to use metadata SQL aliases.
- Updating validation rules for new comparators and nested filter payload.
- Rebuilding integration and unit tests for the new API shape.
- Drafting this README structure and endpoint examples.

### Corrections applied to AI-generated output

- Adjusted H2 setup to allow `TRANSACTION` table name (`NON_KEYWORDS=TRANSACTION`).
- Reworked parts of metadata endpoints to keep Java 8 compatibility.
- Simplified assertions and naming in tests to keep them stable and readable.

### What was learned about effective AI usage

- AI is most effective for iterative refactors when requirements are explicit.
- It is important to validate generated code against framework/runtime constraints (Java version, DB quirks).
- Best results came from short loops: generate -> inspect -> adjust -> retest.

