-- Se já houver meses duplicados, a migração falha aqui e nada é alterado:
-- as duplicatas precisam ser resolvidas à mão antes de aplicar a restrição.
ALTER TABLE meses
    ADD CONSTRAINT uk_meses_usuario_mes_referencia UNIQUE (usuario_id, mes_referencia);
