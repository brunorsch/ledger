-- O déficit é calculado na distribuição das sobras a partir dos lançamentos do mês;
-- a coluna nunca foi atualizada depois da criação.
ALTER TABLE meses DROP COLUMN deficit;
