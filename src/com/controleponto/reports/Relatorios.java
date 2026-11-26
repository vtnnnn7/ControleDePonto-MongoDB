package com.controleponto.reports;

import java.util.Arrays;
import java.util.Date;

import org.bson.Document;

import com.controleponto.model.RegistroPonto;
import com.controleponto.utils.Conexao;
import com.controleponto.utils.Entrada;
import com.mongodb.MongoException;

/**
 * Relatorios feitos com o pipeline de agregacao do MongoDB.
 *  1) JUNCAO entre colecoes ........ $lookup (equivalente ao JOIN)
 *  2) AGRUPAMENTO / SUMARIZACAO .... $group  (equivalente ao GROUP BY)
 *  3) Agrupamento + juncao ......... $group seguido de $lookup
 */
public class Relatorios {

	private static Document lookupFuncionario() {
		return new Document("$lookup", new Document("from", Conexao.COL_FUNCIONARIO)
				.append("localField", "funcionario_id").append("foreignField", "_id").append("as", "func"));
	}

	private static String data(Object d) {
		return RegistroPonto.paraLocal((Date) d).format(Entrada.FORMATO_DATA_HORA);
	}

	/** Relatorio 1 - JUNCAO ($lookup): cada registro de ponto com os dados do funcionario. */
	public void pontosComFuncionarios() {
		try {
			int total = 0;
			for (Document d : Conexao.colecao(Conexao.COL_REGISTRO_PONTO).aggregate(Arrays.asList(
					lookupFuncionario(),
					new Document("$unwind", "$func"),
					new Document("$project", new Document("_id", 0).append("ponto", "$_id")
							.append("nome", "$func.nome").append("cargo", "$func.cargo")
							.append("data_hora", 1).append("tipo", 1)),
					new Document("$sort", new Document("nome", 1).append("data_hora", 1))))) {
				if (total == 0) {
					System.out.println();
					System.out.printf("%-6s %-28s %-20s %-17s %s%n", "PONTO", "FUNCIONARIO", "CARGO", "DATA/HORA",
							"TIPO");
				}
				System.out.printf("%-6d %-28s %-20s %-17s %s%n", d.getInteger("ponto"), d.getString("nome"),
						d.getString("cargo"), data(d.get("data_hora")), d.getString("tipo"));
				total++;
			}
			System.out.println(total == 0 ? "Nenhum registro para exibir." : "Total de registros: " + total);
		} catch (MongoException e) {
			System.out.println("Erro no relatorio: " + e.getMessage());
		}
	}

	/** Relatorio 2 - AGRUPAMENTO ($group): quantidade de pontos por tipo. */
	public void contarRegistrosPorTipo() {
		try {
			int linhas = 0;
			for (Document d : Conexao.colecao(Conexao.COL_REGISTRO_PONTO).aggregate(Arrays.asList(
					new Document("$group", new Document("_id", "$tipo").append("quantidade", new Document("$sum", 1))
							.append("primeiro", new Document("$min", "$data_hora"))
							.append("ultimo", new Document("$max", "$data_hora"))),
					new Document("$sort", new Document("_id", 1))))) {
				if (linhas == 0) {
					System.out.println();
					System.out.printf("%-10s %-11s %-17s %s%n", "TIPO", "QUANTIDADE", "PRIMEIRO", "ULTIMO");
				}
				System.out.printf("%-10s %-11d %-17s %s%n", d.getString("_id"), d.getInteger("quantidade"),
						data(d.get("primeiro")), data(d.get("ultimo")));
				linhas++;
			}
			if (linhas == 0) {
				System.out.println("Nenhum registro de ponto cadastrado.");
			}
		} catch (MongoException e) {
			System.out.println("Erro no relatorio: " + e.getMessage());
		}
	}

	/** Relatorio 3 - $group + $lookup: total de pontos por funcionario (com o nome dele). */
	public void pontosPorFuncionario() {
		try {
			int linhas = 0;
			for (Document d : Conexao.colecao(Conexao.COL_REGISTRO_PONTO).aggregate(Arrays.asList(
					new Document("$group", new Document("_id", "$funcionario_id")
							.append("total", new Document("$sum", 1))
							.append("ultimo", new Document("$max", "$data_hora"))),
					// apos o $group, o ID do funcionario esta no campo _id
					new Document("$lookup", new Document("from", Conexao.COL_FUNCIONARIO)
							.append("localField", "_id").append("foreignField", "_id").append("as", "func")),
					new Document("$unwind", "$func"),
					new Document("$sort", new Document("total", -1).append("_id", 1))))) {
				if (linhas == 0) {
					System.out.println();
					System.out.printf("%-6s %-28s %-8s %s%n", "FUNC.", "NOME", "PONTOS", "ULTIMO PONTO");
				}
				Document func = (Document) d.get("func");
				System.out.printf("%-6d %-28s %-8d %s%n", d.getInteger("_id"), func.getString("nome"),
						d.getInteger("total"), data(d.get("ultimo")));
				linhas++;
			}
			if (linhas == 0) {
				System.out.println("Nenhum registro de ponto cadastrado.");
			}
		} catch (MongoException e) {
			System.out.println("Erro no relatorio: " + e.getMessage());
		}
	}
}
