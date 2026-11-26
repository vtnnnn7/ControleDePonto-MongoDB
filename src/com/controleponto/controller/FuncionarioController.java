package com.controleponto.controller;

import org.bson.Document;

import com.controleponto.model.Funcionario;
import com.controleponto.utils.Conexao;
import com.mongodb.ErrorCategory;
import com.mongodb.MongoException;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;

public class FuncionarioController {

	private MongoCollection<Document> col() {
		return Conexao.colecao(Conexao.COL_FUNCIONARIO);
	}

	public boolean cadastrar(Funcionario f) {
		try {
			f.setId(Conexao.proximoId(Conexao.COL_FUNCIONARIO));
			col().insertOne(f.paraDocumento());
			System.out.println("Funcionario cadastrado! ID: " + f.getId());
			return true;
		} catch (MongoWriteException e) {
			if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
				System.out.println("Ja existe um funcionario cadastrado com esse CPF.");
			} else {
				System.out.println("Erro ao cadastrar: " + e.getMessage());
			}
		} catch (MongoException e) {
			System.out.println("Erro ao cadastrar: " + e.getMessage());
		}
		return false;
	}

	/** Lista todos os funcionarios e devolve quantos foram exibidos. */
	public int listar() {
		int total = 0;
		try {
			for (Document d : col().find().sort(new Document("_id", 1))) {
				if (total == 0) {
					System.out.printf("%-5s %-28s %-15s %-20s %s%n", "ID", "NOME", "CPF", "CARGO", "SALARIO");
				}
				Funcionario f = Funcionario.deDocumento(d);
				System.out.printf("%-5d %-28s %-15s %-20s R$ %.2f%n", f.getId(), f.getNome(), f.getCpf(),
						f.getCargo(), f.getSalario());
				total++;
			}
			if (total == 0) {
				System.out.println("Nenhum funcionario cadastrado.");
			}
		} catch (MongoException e) {
			System.out.println("Erro ao listar: " + e.getMessage());
		}
		return total;
	}

	public Funcionario buscar(int id) {
		try {
			Document d = col().find(new Document("_id", id)).first();
			return d == null ? null : Funcionario.deDocumento(d);
		} catch (MongoException e) {
			System.out.println("Erro ao buscar funcionario: " + e.getMessage());
			return null;
		}
	}

	/** Usado pelo registro de ponto: MongoDB nao valida referencias sozinho. */
	public boolean existe(int id) {
		return Conexao.contar(Conexao.COL_FUNCIONARIO, new Document("_id", id)) > 0;
	}

	public void exibir(Funcionario f) {
		System.out.println("ID: " + f.getId());
		System.out.println("Nome: " + f.getNome());
		System.out.println("CPF: " + f.getCpf());
		System.out.println("Cargo: " + f.getCargo());
		System.out.printf("Salario: R$ %.2f%n", f.getSalario());
	}

	public boolean atualizar(Funcionario f) {
		try {
			Document novos = new Document("nome", f.getNome()).append("cpf", f.getCpf())
					.append("cargo", f.getCargo()).append("salario", f.getSalario());
			col().updateOne(new Document("_id", f.getId()), new Document("$set", novos));
			return true;
		} catch (MongoWriteException e) {
			if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
				System.out.println("Ja existe outro funcionario cadastrado com esse CPF.");
			} else {
				System.out.println("Erro ao atualizar: " + e.getMessage());
			}
		} catch (MongoException e) {
			System.out.println("Erro ao atualizar: " + e.getMessage());
		}
		return false;
	}

	/** Quantos registros de ponto referenciam este funcionario. */
	public int contarPontos(int id) {
		try {
			return Conexao.contar(Conexao.COL_REGISTRO_PONTO, new Document("funcionario_id", id));
		} catch (MongoException e) {
			System.out.println("Erro ao verificar registros de ponto: " + e.getMessage());
			return -1;
		}
	}

	public boolean excluir(int id) {
		try {
			return col().deleteOne(new Document("_id", id)).getDeletedCount() > 0;
		} catch (MongoException e) {
			System.out.println("Erro ao excluir funcionario: " + e.getMessage());
			return false;
		}
	}

	/** Remove primeiro os pontos (documentos que referenciam) e depois o funcionario. */
	public boolean excluirComPontos(int id) {
		try {
			Conexao.colecao(Conexao.COL_REGISTRO_PONTO).deleteMany(new Document("funcionario_id", id));
			return col().deleteOne(new Document("_id", id)).getDeletedCount() > 0;
		} catch (MongoException e) {
			System.out.println("Erro ao excluir funcionario e seus pontos: " + e.getMessage());
			return false;
		}
	}
}
