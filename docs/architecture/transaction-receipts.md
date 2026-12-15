# Transaction submission receipts

For keyed creates, retain the receipt until the owner account is deleted. There is no age cutoff. Unkeyed creates have no replay guarantee. The mobile draft map in useTransactionOperation loses its UUIDs on success, dismissal or process loss, but a delayed HTTP request has no reliable deadline.

| Event after a committed create | Server behavior |
| --- | --- |
| Same owner, UUID and matching fingerprint | Return the original 201 creation snapshot, including after edits or ledger deletion. Do not apply another budget delta. |
| Same owner and UUID, different fingerprint on otherwise valid input | Return 409. Keep the original receipt. |
| Another owner uses that UUID | Authenticate and validate independently. Never disclose the first owner's result. |
| Account deletion commits | V29 cascades the receipt deletion. Reject the former session. |

TransactionService.createLocked serializes writes on the owner. TransactionSubmissionRepository stores the fingerprint and serialized TransactionDataResponse alongside the owner and UUID in the write transaction. A rollback must leave neither a receipt nor a committed debit. Treat replay as evidence of creation, never as evidence that the ledger row still exists.

The snapshot can retain names, dates, amounts, currencies, categories and budget details after ledger deletion. Keep it out of telemetry. At 10,000 owners and five keyed creates per day, the synthetic examples in docs/benchmarks/contracts.py imply 9.95 to 12.14 GB per year before row overhead, indexes, compression or backups. Monitor aggregate storage without sampling payloads.

A timed purge would allow old requests to recreate deleted expenses. Any future expiry needs a separately approved client contract and a reserved owner/key tombstone. At the cutoff, reject a matching expired retry without creating a transaction and keep altered requests in conflict. Never automatically retry with a fresh key.
