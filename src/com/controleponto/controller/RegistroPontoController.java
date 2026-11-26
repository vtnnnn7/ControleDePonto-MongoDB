package com.controleponto.controller;

import java.time.LocalDateTime;
import java.util.Arrays;

import org.bson.Document;

import com.controleponto.model.Funcionario;
import com.controleponto.model.RegistroPonto;
import com.controleponto.utils.Conexao;
import com.controleponto.utils.Entrada;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;

public class RegistroPontoController {

	private final FuncionarioController funcionarios = new FuncionarioController();

	private MongoCollection<Document> col() {
		return Conexao.colecao(Conexao.COL_REGISTRO_PONTO);
	}

	public boolean registrar(int idFuncionario, LocalDateTime dataHora, String tipo) {
		try {
			// Sem chave estrangeira no MongoDB: a verificacao e feita aqui.
			if (!funcionarios.existe(idFuncionario)) {
				System.out.println("Funcionario nao encontrado.");
				return false;
			}
			RegistroPonto r = new RegistroPonto();
			r.setId(Conexao.proximoId(Conexao.COL_REGISTRO_PONTO));
			r.setFuncionarioId(idFuncionario);
			r.setDataHora(dataHora);
			r.setTipo(tipo);
			col().insertOne(r.paraDocumento());
			System.out.println("Ponto registrado! ID: " + r.getId());
			return true;
		} catch (MongoException e) {
			System.out.println("Erro ao registrar: " + e.getMessage());
			return false;
		}
	}

	/** Lista os pontos com o nome do funcionario (usa $lookup) e devolve a quantidade. */
	public int listar() {
		int total = 0;
		try {
			for (Document d : col().aggregate(Arrays.asList(
					new Document("$lookup", new Document("from", Conexao.COL_FUNCIONARIO)
							.append("localField", "funcionario_id").append("foreignField", "_id").append("as", "func")),
					new Document("$unwind", new Document("path", "$func").append("preserveNullAndEmptyArrays", true)),
					new Document("$sort", new Document("_id", 1))))) {
				if (total == 0) {
					System.out.printf("%-5s %-6s %-28s %-17s %s%n", "ID", "FUNC.", "NOME", "DATA/HORA", "TIPO");
				}
				Document func = (Document) d.get("func");
				System.out.printf("%-5d %-6d %-28s %-17s %s%n", d.getInteger("_id"), d.getInteger("funcionario_id"),
						func == null ? "(funcionario removido)" : func.getString("nome"),
						RegistroPonto.paraLocal(d.getDate("data_hora")).format(Entrada.FORMATO_DATA_HORA),
						d.getString("tipo"));
				total++;
			}
			if (total == 0) {
				System.out.println("Nenhum registro de ponto cadastrado.");
			}
		} catch (MongoException e) {
			System.out.println("Erro ao listar: " + e.getMessage());
		}
		return total;
	}

	public RegistroPonto buscar(int id) {
		try {
			Document d = col().find(new Document("_id", id)).first();
			return d == null ? null : RegistroPonto.deDocumento(d);
		} catch (MongoException e) {
			System.out.println("Erro ao buscar registro de ponto: " + e.getMessage());
			return null;
		}
	}

	public void exibir(RegistroPonto r) {
		Funcionario f = funcionarios.buscar(r.getFuncionarioId());
		System.out.println("ID do registro: " + r.getId());
		System.out.println("Funcionario: " + r.getFuncionarioId() + " - " + (f == null ? "(removido)" : f.getNome()));
		System.out.println("Data/hora: " + r.getDataHora().format(Entrada.FORMATO_DATA_HORA));
		System.out.println("Tipo: " + r.getTipo());
	}

	public boolean atualizar(RegistroPonto r) {
		try {
			if (!funcionarios.existe(r.getFuncionarioId())) {
				System.out.println("Funcionario nao encontrado.");
				return false;
			}
			Document novos = new Document("funcionario_id", r.getFuncionarioId())
					.append("data_hora", RegistroPonto.paraDate(r.getDataHora())).append("tipo", r.getTipo());
			col().updateOne(new Document("_id", r.getId()), new Document("$set", novos));
			return true;
		} catch (MongoException e) {
			System.out.println("Erro ao atualizar registro de ponto: " + e.getMessage());
			return false;
		}
	}

	public boolean excluir(int id) {
		try {
			return col().deleteOne(new Document("_id", id)).getDeletedCount() > 0;
		} catch (MongoException e) {
			System.out.println("Erro ao excluir registro de ponto: " + e.getMessage());
			return false;
		}
	}
}
