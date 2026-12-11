package br.edu.infnet.api_javalin.repositorio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.edu.infnet.api_javalin.modelo.Equipamento;

public class EquipamentoRepositorio {

	private final Map<Integer, Equipamento> equipamentos = new LinkedHashMap<Integer, Equipamento>();

	private int proximoId = 1;
	
	public synchronized Equipamento incluir(String nome, String tipo, boolean disponivel) {
		
		Equipamento equipamento = new Equipamento(proximoId++, nome, tipo, disponivel);
		
		equipamentos.put(equipamento.id(), equipamento);
		
		return equipamento;
	}

	public synchronized List<Equipamento> obterLista() {

		return new ArrayList<Equipamento>(equipamentos.values());
	}

	public synchronized Equipamento obterPorId(int id) {
		return equipamentos.get(id);
	}
}