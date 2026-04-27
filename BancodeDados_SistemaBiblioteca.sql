	DROP DATABASE IF EXISTS BancodeDados_SistemaBiblioteca;
	CREATE DATABASE BancodeDados_SistemaBiblioteca;
	USE BancodeDados_SistemaBiblioteca;

	-- =========================
	-- TABELA LIVROS
	-- =========================
	CREATE TABLE livros (
		id INT AUTO_INCREMENT PRIMARY KEY,
		titulo VARCHAR(150) NOT NULL,
		autor VARCHAR(150) NOT NULL,
		ano INT NOT NULL,
		quantidade INT NOT NULL
	);

	-- =========================
	-- TABELA CLIENTES
	-- =========================
	CREATE TABLE clientes (
		id INT AUTO_INCREMENT PRIMARY KEY,
		nome VARCHAR(150) NOT NULL,
		cpf VARCHAR(14) NOT NULL UNIQUE,
		email VARCHAR(150),
		telefone VARCHAR(20)
	);

	-- =========================
	-- TABELA EMPRÉSTIMOS
	-- =========================
	CREATE TABLE emprestimos (
		id INT AUTO_INCREMENT PRIMARY KEY,
		cliente_id INT NOT NULL,
		livro_id INT NOT NULL,
		data_emprestimo DATE NULL,
		data_devolucao DATE NULL,
		status VARCHAR(30) DEFAULT 'EM ABERTO',

		FOREIGN KEY (cliente_id) REFERENCES clientes(id),
		FOREIGN KEY (livro_id) REFERENCES livros(id)
	);

	-- =========================
	-- TABELA RESERVAS
	-- =========================
	CREATE TABLE reservas (
		id INT AUTO_INCREMENT PRIMARY KEY,
		cliente_id INT NOT NULL,
		livro_id INT NOT NULL,
		status VARCHAR(30) DEFAULT 'ATIVA',

		FOREIGN KEY (cliente_id) REFERENCES clientes(id),
		FOREIGN KEY (livro_id) REFERENCES livros(id)
	);
