package com.controleponto.utils;

import org.bson.Document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

/**
 * Conexao unica com o MongoDB.
 *
 * Configuracao por variaveis de ambiente (com valores padrao para uso local):
 *   MONGO_URI = mongodb://localhost:27017
 *   MONGO_DB  = controle_ponto
 */
public class Conexao {

	public static final String COL_FUNCIONARIO = "funcionario";
	public static final String COL_REGISTRO_PONTO = "registro_ponto";

	private static MongoClient cliente;

	private static String env(String nome, String padrao) {
		String valor = System.getenv(nome);
		return (valor == null || valor.isBlank()) ? padrao : valor;
	}

	public static synchronized MongoClient cliente() {
		if (cliente == null) {
			cliente = MongoClients.create(env("MONGO_URI", "mongodb://localhost:27017"));
		}
		return cliente;
	}

	public static MongoDatabase banco() {
		return cliente().getDatabase(env("MONGO_DB", "controle_ponto"));
	}

	public static MongoCollection<Document> colecao(String nome) {
		return banco().getCollection(nome);
	}

	/** Conta documentos usando o comando nativo "count" do MongoDB. */
	public static int contar(String colecao, Document filtro) {
		Document resposta = banco().runCommand(new Document("count", colecao).append("query", filtro));
		return ((Number) resposta.get("n")).intValue();
	}

	public static int contar(String colecao) {
		return contar(colecao, new Document());
	}

	/** Proximo _id inteiro: maior _id da colecao + 1 (a colecao vazia comeca em 1). */
	public static int proximoId(String colecao) {
		Document ultimo = colecao(colecao).find().sort(new Document("_id", -1)).limit(1).first();
		return ultimo == null ? 1 : ultimo.getInteger("_id") + 1;
	}

	public static synchronized void fechar() {
		if (cliente != null) {
			cliente.close();
			cliente = null;
		}
	}
}
