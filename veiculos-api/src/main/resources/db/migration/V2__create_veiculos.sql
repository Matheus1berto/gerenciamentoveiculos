CREATE TABLE veiculos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    marca VARCHAR(100) NOT NULL,
    modelo VARCHAR(150) NOT NULL,
    ano INTEGER NOT NULL CHECK (ano >= 1886 AND ano <= 2100),
    cor VARCHAR(50) NOT NULL,
    placa VARCHAR(10) NOT NULL UNIQUE,
    preco_usd NUMERIC(15, 4) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_veiculos_marca ON veiculos(marca);
CREATE INDEX idx_veiculos_ano ON veiculos(ano);
CREATE INDEX idx_veiculos_cor ON veiculos(cor);
CREATE INDEX idx_veiculos_ativo ON veiculos(ativo);
