package com.controleponto.model;

import org.bson.Document;

public class Funcionario {

	private int id;
	private String nome;
	private String cpf;
	private String cargo;
	private double salario;

	public Funcionario() {
	}

	/** Monta o objeto a partir do documento do MongoDB (_id vira id). */
	public static Funcionario deDocumento(Document d) {
		Funcionario f = new Funcionario();
		f.id = d.getInteger("_id");
		f.nome = d.getString("nome");
		f.cpf = d.getString("cpf");
		f.cargo = d.getString("cargo");
		f.salario = ((Number) d.get("salario")).doubleValue();
		return f;
	}

	/** Converte para o documento que sera gravado na colecao "funcionario". */
	public Document paraDocumento() {
		return new Document("_id", id).append("nome", nome).append("cpf", cpf).append("cargo", cargo)
				.append("salario", salario);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getCargo() {
		return cargo;
	}

	public void setCargo(String cargo) {
		this.cargo = cargo;
	}

	public double getSalario() {
		return salario;
	}

	public void setSalario(double salario) {
		this.salario = salario;
	}
}
