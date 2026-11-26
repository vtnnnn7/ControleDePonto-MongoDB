package com.controleponto.scripts;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;

import org.bson.Document;

import com.controleponto.utils.Conexao;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;

/**
 * SCRIPT DE MIGRACAO: banco relacional (trabalho C2) -> MongoDB (trabalho C3).
 *
 *   tabela funcionario     -> colecao funcionario     (id vira _id)
 *   tabela registro_ponto  -> colecao registro_ponto  (id vira _id; funcionario_id continua como referencia)
 *
 * Pode ser executado varias vezes: cada linha e gravada com "upsert" pelo _id,
 * entao nao duplica documentos.
 *
 * Origem (variaveis de ambiente):
 *   REL_URL   = jdbc:mysql://localhost:3306/controle_ponto   (para Oracle: jdbc:oracle:thin:@//host:1521/servico)
 *   REL_USER  = Vtn
 *   DB_SENHA  = senha do usuario
 * O driver JDBC do banco de origem precisa estar na pasta lib/.
 */
public class MigrarRelacionalParaMongo {

	private static String env(String nome, String padrao) {
		String v = System.getenv(nome);
		return (v == null || v.isBlank()) ? padrao : v;
	}

	public static void main(String[] args) {
		String url = env("REL_URL", "jdbc:mysql://localhost:3306/controle_ponto");
		String usuario = env("REL_USER", "Vtn");
		String senha = env("DB_SENHA", "");

		try (Connection con = DriverManager.getConnection(url, usuario, senha);
				Statement st = con.createStatement()) {

			System.out.println("Origem relacional conectada: " + url);

			MongoCollection<Document> funcionarios = Conexao.colecao(Conexao.COL_FUNCIONARIO);
			MongoCollection<Document> pontos = Conexao.colecao(Conexao.COL_REGISTRO_PONTO);

			int qtdFunc = 0;
			try (ResultSet rs = st.executeQuery("SELECT id, nome, cpf, cargo, salario FROM funcionario ORDER BY id")) {
				while (rs.next()) {
					Document doc = new Document("nome", rs.getString("nome")).append("cpf", rs.getString("cpf"))
							.append("cargo", rs.getString("cargo")).append("salario", rs.getDouble("salario"));
					gravar(funcionarios, rs.getInt("id"), doc);
					qtdFunc++;
				}
			}

			int qtdPonto = 0;
			try (ResultSet rs = st.executeQuery(
					"SELECT id, funcionario_id, data_hora, tipo FROM registro_ponto ORDER BY id")) {
				while (rs.next()) {
					Timestamp ts = rs.getTimestamp("data_hora");
					Document doc = new Document("funcionario_id", rs.getInt("funcionario_id"))
							.append("data_hora", new java.util.Date(ts.getTime())).append("tipo", rs.getString("tipo"));
					gravar(pontos, rs.getInt("id"), doc);
					qtdPonto++;
				}
			}

			System.out.println("Funcionarios migrados: " + qtdFunc);
			System.out.println("Registros de ponto migrados: " + qtdPonto);
			System.out.println("Total no MongoDB -> funcionario: " + Conexao.contar(Conexao.COL_FUNCIONARIO)
					+ " | registro_ponto: " + Conexao.contar(Conexao.COL_REGISTRO_PONTO));
		} catch (Exception e) {
			System.out.println("Erro na migracao: " + e.getMessage());
			System.exit(1);
		} finally {
			Conexao.fechar();
		}
	}

	/** Insere ou atualiza o documento com este _id (idempotente). */
	private static void gravar(MongoCollection<Document> colecao, int id, Document campos) {
		colecao.updateOne(new Document("_id", id), new Document("$set", campos), new UpdateOptions().upsert(true));
	}
}
