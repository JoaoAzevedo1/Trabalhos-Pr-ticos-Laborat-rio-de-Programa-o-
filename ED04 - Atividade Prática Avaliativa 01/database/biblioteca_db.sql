CREATE DATABASE IF NOT EXISTS biblioteca_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE biblioteca_db;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS usuario (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS livro (
    id INT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    editora VARCHAR(100) NOT NULL,
    ano_publicacao INT NOT NULL CHECK (ano_publicacao > 0),
    isbn VARCHAR(20) NOT NULL UNIQUE,
    quantidade INT NOT NULL CHECK (quantidade >= 0),
    PRIMARY KEY (id)
);

INSERT INTO usuario (nome, email, senha) VALUES
    ('Ana Souza', 'ana@biblioteca.local', 'pbkdf2-sha256$600000$ySNnmkuCwG6cl4SHjqR7Sg==$Utr9kBt2SUyx4YGaJBw4zA4uvXe+ZhzXBqiLR3g+CTE='),
    ('Bruno Lima', 'bruno@biblioteca.local', 'pbkdf2-sha256$600000$AsOg22E/y7lC1grIdT3b7w==$CDVGlFPqIqoCtJRFhO3M4WFFvhGofGbr5KJ2sV71xNQ=')
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade) VALUES
    ('A casa do ipê', 'Clara Alves', 'Editora Horizonte', 2021, '9786500123411', 4),
    ('Caminhos do bairro', 'Rafael Lima', 'Editora Travessia', 2019, '9786500123428', 2),
    ('Histórias da praça', 'Clara Alves', 'Editora Horizonte', 2023, '9786500123435', 0)
ON DUPLICATE KEY UPDATE id = id;
