-- Existing rows have no recoverable source decimal or currency provenance.
SET LOCAL lock_timeout = '5s';
ALTER TABLE user_monthly_incomes
  ADD COLUMN income_exact NUMERIC,
  ADD COLUMN income_currency VARCHAR(3),
  ADD CONSTRAINT coherent_income_precision CHECK (
    (income_exact IS NULL AND income_currency IS NULL) OR
    (income_exact IS NOT NULL AND income_currency IS NOT NULL
      AND income_currency ~ '^[A-Z]{3}$' AND income_exact >= 0
      AND income_exact < 'Infinity'::numeric AND income_exact::double precision = income)
  );

-- Older binaries update only income. Clear prior metadata before validation.
-- Exact writers restore it within the same transaction.
CREATE FUNCTION clear_income_precision() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  NEW.income_exact := NULL;
  NEW.income_currency := NULL;
  RETURN NEW;
END;
$$;
CREATE TRIGGER clear_income_precision_on_write
  BEFORE UPDATE OF income ON user_monthly_incomes
  FOR EACH ROW EXECUTE FUNCTION clear_income_precision();
