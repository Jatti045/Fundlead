"""Synthetic review fixtures. Decimal proposal is not a production rounding policy."""
from decimal import Decimal
from math import isfinite
from json import dumps

for raw, scale, accepted in [
    ("0", 2, True), ("-0.01", 2, False), ("1.005", 2, False),
    ("123.45", 2, True), ("123.456", 3, True), ("100.1", 0, False),
    ("9007199254740993", 2, False), ("0.30000000000000004", 2, False)
]:
    legacy = float(raw)
    amount = Decimal(raw)
    exact = (isfinite(legacy) and amount >= 0 and
             Decimal(str(legacy)) == amount and
             amount == amount.quantize(Decimal(1).scaleb(-scale)))
    assert exact == accepted
    print(raw, scale, "legacy", legacy >= 0, "proposed", exact)

# Current TransactionDataResponse shape. Synthetic values only.
for shape, budget in [
    ("unbudgeted income", None),
    ("budgeted expense", dict(id="c" * 36, category="Food", limit=100.0, spent=52.31)),
]:
    transaction = dict(
        id="a" * 36, name="Synthetic transaction", date="2026-02-01T00:00:00Z",
        category="Food" if budget else "Income", type="EXPENSE" if budget else "INCOME",
        isTransfer=False, amount=52.31, baseCurrency="CAD", originalAmount=52.31,
        originalCurrency="CAD", description=None, budget=budget,
        budgetId=budget["id"] if budget else None, classification=None,
        isCreditCardPayment=False,
    )
    response = dict(success=True, message="Transaction created successfully",
                    data=dict(transaction=transaction))
    snapshot_bytes = len(dumps(response, separators=(",", ":")).encode("utf-8"))
    print(shape, "snapshot bytes", snapshot_bytes)
    receipt_bytes = snapshot_bytes + 36 + 16 + 64
    for writes_per_day in (1, 5, 20):
        print("writes per owner per day", writes_per_day, "annual raw bytes",
              receipt_bytes * 10_000 * writes_per_day * 365)
