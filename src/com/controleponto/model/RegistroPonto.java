package com.controleponto.model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import org.bson.Document;

/**
 * No MongoDB o registro de ponto guarda apenas o ID do funcionario
 * (referencia, no lugar da chave estrangeira do modelo relacional).
 */
public class RegistroPonto {

	private int id;
	private int funcionarioId;
	private LocalDateTime dataHora;
	private String tipo;

	public RegistroPonto() {
	}

	public static LocalDateTime paraLocal(Date data) {
		return LocalDateTime.ofInstant(data.toInstant(), ZoneId.systemDefault());
	}

	public static Date paraDate(LocalDateTime dataHora) {
		return Date.from(dataHora.atZone(ZoneId.systemDefault()).toInstant());
	}

	public static RegistroPonto deDocumento(Document d) {
		RegistroPonto r = new RegistroPonto();
		r.id = d.getInteger("_id");
		r.funcionarioId = d.getInteger("funcionario_id");
		r.dataHora = paraLocal(d.getDate("data_hora"));
		r.tipo = d.getString("tipo");
		return r;
	}

	public Document paraDocumento() {
		return new Document("_id", id).append("funcionario_id", funcionarioId)
				.append("data_hora", paraDate(dataHora)).append("tipo", tipo);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getFuncionarioId() {
		return funcionarioId;
	}

	public void setFuncionarioId(int funcionarioId) {
		this.funcionarioId = funcionarioId;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}

	public void setDataHora(LocalDateTime dataHora) {
		this.dataHora = dataHora;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}
}
