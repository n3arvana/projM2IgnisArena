CREATE TABLE IF NOT EXISTS evento (
    id_evento INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    jogo VARCHAR(80) NOT NULL,
    data_hora TIMESTAMP NOT NULL,
    local VARCHAR(150) NOT NULL,
    endereco VARCHAR(200),
    capacidade_total INT NOT NULL,
    capacidade_disponivel INT NOT NULL,
    preco_base DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL,
    telefone VARCHAR(20),
    data_nascimento DATE NOT NULL,
    endereco VARCHAR(200)
);

-- Relacionamento 1:n -> um evento tem vários bilhetes,
-- um cliente tem vários bilhetes.
CREATE TABLE IF NOT EXISTS bilhete (
    id_bilhete INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    tipo VARCHAR(20) NOT NULL,
    lote INT NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    data_compra TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    id_cliente INT NOT NULL,
    id_evento INT NOT NULL,
    CONSTRAINT fk_bilhete_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente),
    CONSTRAINT fk_bilhete_evento FOREIGN KEY (id_evento) REFERENCES evento(id_evento)
);

-- Relacionamento 1:1 -> cada bilhete tem exatamente um comprovante/QR Code.
-- ON DELETE CASCADE: ao excluir o bilhete, seu comprovante (apenas um
-- recibo/QR vinculado a ele) é removido junto — sem isso, excluir
-- qualquer bilhete emitido falhava por violação de chave estrangeira.
CREATE TABLE IF NOT EXISTS comprovante (
    id_comprovante INT AUTO_INCREMENT PRIMARY KEY,
    codigo_qr VARCHAR(80) NOT NULL UNIQUE,
    data_emissao TIMESTAMP NOT NULL,
    validado_na_entrada BOOLEAN NOT NULL DEFAULT FALSE,
    id_bilhete INT NOT NULL UNIQUE,
    CONSTRAINT fk_comprovante_bilhete FOREIGN KEY (id_bilhete)
        REFERENCES bilhete(id_bilhete) ON DELETE CASCADE
);

-- Relacionamento 1:n -> um bilhete pode ter vários adicionais (Decorator).
-- O adicional não existe sem o bilhete, por isso ON DELETE CASCADE.
-- O valor fica gravado no momento da compra (histórico não muda se o preço mudar).
CREATE TABLE IF NOT EXISTS bilhete_adicional (
    id_adicional INT AUTO_INCREMENT PRIMARY KEY,
    id_bilhete INT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    valor DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_adicional_bilhete FOREIGN KEY (id_bilhete)
        REFERENCES bilhete(id_bilhete) ON DELETE CASCADE
);
