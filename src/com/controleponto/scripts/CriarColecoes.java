package com.controleponto.scripts;

import java.util.Arrays;

import org.bson.Document;

import com.controleponto.utils.Conexao;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.ValidationOptions;

/**
 * SCRIPT DE CRIACAO DAS COLECOES.
 *
 * Cria "funcionario" e "registro_ponto" com validacao de esquema ($jsonSchema)
 * e os indices necessarios. Se as colecoes ja existirem, nada e apagado;
 * para recriar do zero use o argumento --recriar (APAGA os dados).
 *
 * Relacionamento: registro_ponto.funcionario_id guarda o _id do funcionario
 * (referencia). O MongoDB nao tem chave estrangeira; a integridade e garantida
 * pelo programa (ver FuncionarioController / RegistroPontoController).
 */
public class CriarColecoes {

	public static void main(String[] args) {
		boolean recriar = Arrays.asList(args).contains("--recriar");

		try {
			MongoDatabase db = Conexao.banco();

			if (recriar) {
				db.getCollection(Conexao.COL_REGISTRO_PONTO).drop();
				db.getCollection(Conexao.COL_FUNCIONARIO).drop();
				System.out.println("Colecoes antigas removidas (--recriar).");
			}

			criar(db, Conexao.COL_FUNCIONARIO, new Document("$jsonSchema", new Document("bsonType", "object")
					.append("required", Arrays.asList("_id", "nome", "cpf", "cargo", "salario"))
					.append("properties", new Document("_id", new Document("bsonType", "int"))
							.append("nome", new Document("bsonType", "string"))
							.append("cpf", new Document("bsonType", "string"))
							.append("cargo", new Document("bsonType", "string"))
							.append("salario", new Document("bsonType", "number").append("minimum", 0)))));

			criar(db, Conexao.COL_REGISTRO_PONTO, new Document("$jsonSchema", new Document("bsonType", "object")
					.append("required", Arrays.asList("_id", "funcionario_id", "data_hora", "tipo"))
					.append("properties", new Document("_id", new Document("bsonType", "int"))
							.append("funcionario_id", new Document("bsonType", "int"))
							.append("data_hora", new Document("bsonType", "date"))
							.append("tipo", new Document("enum", Arrays.asList("ENTRADA", "SAIDA"))))));

			// CPF unico (equivale ao UNIQUE do MySQL)
			db.getCollection(Conexao.COL_FUNCIONARIO).createIndex(new Document("cpf", 1),
					new IndexOptions().unique(true).name("cpf_unico"));
			// Acelera a busca dos pontos de um funcionario (consulta feita na exclusao e no $lookup)
			db.getCollection(Conexao.COL_REGISTRO_PONTO).createIndex(new Document("funcionario_id", 1),
					new IndexOptions().name("idx_funcionario_id"));

			System.out.println("Indices criados: funcionario.cpf (unico) e registro_ponto.funcionario_id.");
			System.out.println("Pronto! Banco '" + db.getName() + "' preparado.");
		} catch (Exception e) {
			System.out.println("Erro ao criar colecoes: " + e.getMessage());
			System.exit(1);
		} finally {
			Conexao.fechar();
		}
	}

	private static void criar(MongoDatabase db, String nome, Document validador) {
		for (String existente : db.listCollectionNames()) {
			if (existente.equals(nome)) {
				System.out.println("Colecao '" + nome + "' ja existe (mantida).");
				return;
			}
		}
		db.createCollection(nome, new CreateCollectionOptions()
				.validationOptions(new ValidationOptions().validator(validador)));
		System.out.println("Colecao '" + nome + "' criada com validacao de esquema.");
	}
}
