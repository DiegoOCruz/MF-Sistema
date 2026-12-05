CREATE TABLE caixas_numeradas (
                                  numero INTEGER PRIMARY KEY CHECK (numero > 0)
);

CREATE TABLE posicoes_estoque (
                                  caixa_numero INTEGER NOT NULL,
                                  numero_posicao SMALLINT NOT NULL
                                      CHECK (numero_posicao BETWEEN 1 AND 6),
                                  produto_id UUID,

                                  CONSTRAINT pk_posicoes_estoque
                                      PRIMARY KEY (caixa_numero, numero_posicao),

                                  CONSTRAINT fk_posicoes_caixa
                                      FOREIGN KEY (caixa_numero)
                                          REFERENCES caixas_numeradas (numero)
);