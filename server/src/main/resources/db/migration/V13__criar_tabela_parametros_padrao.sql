CREATE TABLE parametros_padrao (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id bigint NOT NULL,
    parametros_calculo jsonb NOT NULL,
    atualizado_em timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uk_parametros_padrao_usuario UNIQUE (usuario_id),
    CONSTRAINT fk_parametros_padrao_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    CONSTRAINT ck_parametros_padrao_versao_esquema CHECK (parametros_calculo ? 'versaoEsquema')
);
