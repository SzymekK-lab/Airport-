-- Treść raportu z chwili utworzenia. Dzięki niej ekran, CSV i PDF pokazują te same dane.
ALTER TABLE core.report ADD COLUMN content jsonb;
CREATE INDEX report_author_created_idx ON core.report (author_id, created_at DESC);
