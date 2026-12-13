"""Synthetic review fixtures. Decimal proposal is not a production rounding policy."""
from decimal import Decimal
from math import isfinite
from json import dumps
import re

# The proposed string grammar uses plain, unsigned decimal notation.
for raw, scale, legacy_accepted, decimal_accepted in [
    ("0", 2, True, True),
    ("-0.01", 2, False, False),
    ("1.005", 2, True, False),
    ("123.45", 2, True, True),
    ("123.4500", 2, True, True),
    ("123.456", 3, True, True),
    ("100", 0, True, True),
    ("100.1", 0, True, False),
    ("9007199254740993", 2, True, False),
    ("0.30000000000000004", 2, True, False),
    ("1e2", 2, True, False),
    ("NaN", 2, False, False),
    ("Infinity", 2, False, False),
]:
    legacy = float(raw)
    amount = Decimal(raw)
    legacy_valid = isfinite(legacy) and legacy >= 0
    exact = (legacy_valid and re.fullmatch(r"[0-9]+(?:\.[0-9]+)?", raw) is not None
             and Decimal(str(legacy)) == amount
             and amount == amount.quantize(Decimal(1).scaleb(-scale)))
    assert (legacy_valid, exact) == (legacy_accepted, decimal_accepted), raw
    print(raw, scale, "legacy", legacy_valid, "proposed", exact)

# Illustrative response size. Excludes tuple/index overhead and compression.
sample = dumps(dict(success=True, message="Transaction created", data=dict(
    id="a"*36, userId="b"*36, budgetId="c"*36, name="Synthetic purchase",
    category="Food", amount=52.31, originalCurrency="CAD", originalAmount=52.31,
    date="2026-02-01T00:00:00Z", type="EXPENSE")))
print("Bytes per snapshot", len(sample.encode()))
print("Annual raw bytes", (len(sample.encode()) + 36 + 16 + 64)*10000*5*365)
