-- ORIGEM RELACIONAL (trabalho C2). Serve de base para o script de migracao para MongoDB.
CREATE DATABASE IF NOT EXISTS controle_ponto CHARACTER SET utf8mb4;
USE controle_ponto;

CREATE TABLE IF NOT EXISTS funcionario (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nome    VARCHAR(100)  NOT NULL,
    cpf     VARCHAR(14)   NOT NULL UNIQUE,
    cargo   VARCHAR(50)   NOT NULL,
    salario DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS registro_ponto (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    funcionario_id INT         NOT NULL,
    data_hora      DATETIME    NOT NULL,
    tipo           VARCHAR(10) NOT NULL,
    CONSTRAINT fk_ponto_funcionario FOREIGN KEY (funcionario_id)
        REFERENCES funcionario (id) ON UPDATE CASCADE ON DELETE RESTRICT
);
