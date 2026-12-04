CREATE DATABASE IF NOT EXISTS empresa_a;
USE empresa_a;

CREATE TABLE IF NOT EXISTS produto (
    id INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(10) NOT NULL,
    descricao VARCHAR(100) NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    estoque INT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (codigo)
);

INSERT IGNORE INTO produto (codigo, descricao, preco, estoque) VALUES
('PRD-001', 'Engrenagem helicoidal Z20', 37.50, 120),
('PRD-002', 'Eixo de transmissao 40 mm', 89.90, 35),
('PRD-003', 'Rolamento 6205', 18.90, 300),
('PRD-004', 'Correia em V A-42', 24.00, 80);

SELECT * FROM produto;
