# Firestore schema and security model

All data for a shop lives under the owner's Firebase Auth uid. One user = one shop.

```
users/{uid}
  ownerName: string(1..60)    shopName: string(1..80)    phone: string    language: "en"|"hi"
  updatedAt: timestamp (server)   schemaVersion: int   deletionRequested?: true  (one-way)

users/{uid}/customers/{customerId}
  name: string(1..60)   nameLower: name.lower()   phone: "" | 10-digit Indian mobile   address: string(..200)
  totalCreditPaise: int   totalPaymentPaise: int   balancePaise: int (= credit − payment)
  txnCount: int   lastTxnId: string   archived: bool
  createdAt, updatedAt, lastActivityAt: timestamp (server)

users/{uid}/transactions/{txnId}          ← immutable ledger
  customerId, customerName (snapshot)   type: "CREDIT"|"PAYMENT"
  amountPaise: int (1 .. 1,000,000,000 = ₹1 crore)   note: string(..200)
  occurredAt: timestamp (user-chosen, ≤ now+1d)   createdAt: timestamp (server)
  reversalOf: txnId | null   reversedBy: txnId | null
```

Index: `transactions (customerId ASC, occurredAt DESC)` — `firebase/firestore.indexes.json`.

## Write protocol (FirestoreLedgerRepository)

| Operation | Single atomic batch |
|---|---|
| Credit / payment | `set` transaction + `update` customer with `increment(±amount)` on credit/payment/balance, `increment(1)` txnCount, `lastTxnId = txnId` |
| Reversal | `set` reversal (same type & amount, `reversalOf = original`) + `update` original `reversedBy` + customer `increment(−amount)` |
| Delete customer | soft delete: `archived = true` (history kept). Typed confirmation if balance ≠ 0 |
| Delete account | set `deletionRequested`, delete transactions, customers, profile; then delete the Auth user (after OTP re-verification) |

Batched writes (not `runTransaction`) are used deliberately: transactions fail offline, while batches are
applied to the local cache immediately and synced later. Server-side increments make concurrent writes
from several devices correct.

## Rules guarantees (`firebase/firestore.rules`)

* Only `request.auth.uid == uid` can read/write `users/{uid}/**`; everything else is denied.
* Customers are created with zero totals; money fields change only via a ledger update that is bound to a
  brand-new transaction created in the same batch (`existsAfter`/`getAfter`), by exactly its amount.
* `balancePaise == totalCreditPaise − totalPaymentPaise` always.
* Transactions are append-only; the only update allowed is stamping `reversedBy` once, from a reversal that
  mirrors the original (type, amount, customer). Reversals cannot be reversed.
* Archived customers accept no new entries and cannot be un-archived.
* Hard deletes are allowed only after the owner set `deletionRequested`.

Covered by 52 emulator tests in `firebase/tests/test_rules.py`.
