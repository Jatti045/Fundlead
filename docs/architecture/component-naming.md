# Naming backend components

Use a business name that communicates responsibility at the call site. Package names show architectural ownership. Add a suffix when it distinguishes roles that would otherwise be easy to confuse.

| Role | Examples | Convention |
| --- | --- | --- |
| HTTP driving adapter | `UserController`, `PlaidController` | Use `Controller` for routed Spring MVC entry points. |
| Workflow | `UserWorkflow`, `HistoricalRuleWorkflow`, `LedgerImportWorkflow` | Use `Workflow` for a use-case entry point that owns sequencing or a shared execution boundary. |
| Application service | `UserApplicationService` | Name a service for the business capability whose use cases it implements. |
| Dedicated use case | `CompleteAccountSetup`, `GetFinancialReport`, `ExecuteSyncJob` | Prefer an action and its subject. |
| Input and output ports | `BankConnections`, `RunBankSync`, `ProfileImageStorage` | Name the operation or capability. The declaration and package communicate that it is an interface. |
| Module facade | `AccountCredentialsFacade`, `HistoricalRuleFacade` | Name a focused capability used by a use case. Use `Facade` when the name helps explain that the contract hides module internals such as repositories, factories or aggregates. |
| Persistence adapter | `JpaUserAccountAdapter`, `JdbcPlaidSyncJobs`, `JpaExpenseHistory` | Name the capability and include the persistence technology where it distinguishes the implementation. |
| External adapter | `CloudinaryProfileImageStorage`, `PlaidBankGateway` | Name both the provider and the capability. |
| Domain policy or service | `ClassificationPolicy`, `FinancialReportCalculator` | Use the specific rule or decision the class owns. |
| Entity, value, or factory | `Transaction`, `BankReference`, `SyncCheckpoint` | Use the domain term. When both domain and persistence representations exist, distinguish the persistence representation with a name such as `TransactionRow` or `JpaTransactionEntity`. Reserve `Factory` for a component that actually owns construction. |
| Composition | `UserAccountConfiguration`, `BankingConfiguration` | Name the feature being wired. |

Controllers translate HTTP input and output. A workflow delegates to use cases and supplies shared sequencing or transaction boundaries. Driven adapters implement the contracts used by the use cases. See the [workflow and module facade conventions](backend-workflows.md) for placement and dependency rules.

Audit reports with commit-specific evidence retain the names at their recorded revisions. The [banking boundary](banking-provider-boundary.md) and [user-account follow-up](../audits/fintech-api/USER_SERVICE_FOLLOW_UP.md) describe their current counterparts.
