ALTER TABLE tickets
    ADD COLUMN sla_breach_cycle INTEGER;

UPDATE tickets
SET sla_breach_cycle = sla_cycle
WHERE sla_breached = TRUE;
