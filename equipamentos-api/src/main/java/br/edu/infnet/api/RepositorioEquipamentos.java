package br.edu.infnet.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Armazena dados somente em memoria; reiniciar o servidor restaura os quatro exemplos. */
public class RepositorioEquipamentos {
    private final Map<Integer, Equipamento> dados = new LinkedHashMap<>();
    private int proximoId = 5;
    private int sequenciaCodigo = 1000;

    public RepositorioEquipamentos() {
        dados.put(1, new Equipamento(1, "Computador do laboratorio", "computador", true, "LAB-0001"));
        dados.put(2, new Equipamento(2, "Projetor da sala", "projetor", true, "LAB-0002"));
        dados.put(3, new Equipamento(3, "Monitor de apoio", "monitor", false, "LAB-0003"));
        dados.put(4, new Equipamento(4, "Impressora administrativa", "impressora", true, "LAB-0004"));
    }

    /** Gera codigo proprio. A geracao nao cadastra automaticamente um equipamento. */
    public synchronized String gerarCodigo() {
        return "LAB-" + (++sequenciaCodigo);
    }

    public synchronized List<Equipamento> listar(String tipo, Integer limite) {
        List<Equipamento> resultado = new ArrayList<>();
        for (Equipamento equipamento : dados.values()) {
            if (tipo == null || equipamento.tipo().equalsIgnoreCase(tipo)) resultado.add(equipamento);
            if (limite != null && resultado.size() >= limite) break;
        }
        return resultado;
    }

    public synchronized Equipamento buscar(int id) { return dados.get(id); }

    /** API antiga continua disponivel; o codigo e gerado automaticamente. */
    public synchronized Equipamento criar(String nome, String tipo, boolean disponivel) {
        return criar(nome, tipo, disponivel, null);
    }

    public synchronized Equipamento criar(String nome, String tipo, boolean disponivel, String codigo) {
        String usado = codigo == null ? gerarCodigo() : codigo;
        validarUnicidade(usado, null);
        Equipamento novo = new Equipamento(proximoId++, nome, tipo, disponivel, usado);
        dados.put(novo.id(), novo);
        return novo;
    }

    public synchronized Equipamento atualizar(int id, String nome, String tipo, boolean disponivel) {
        return atualizar(id, nome, tipo, disponivel, null);
    }

    public synchronized Equipamento atualizar(int id, String nome, String tipo, boolean disponivel, String codigo) {
        Equipamento anterior = dados.get(id);
        if (anterior == null) return null;
        String usado = codigo == null ? anterior.codigo() : codigo;
        validarUnicidade(usado, id);
        Equipamento atualizado = new Equipamento(id, nome, tipo, disponivel, usado);
        dados.put(id, atualizado);
        return atualizado;
    }

    /** Caso didatico para comparar POST de atualizacao com PUT. */
    public synchronized Equipamento atualizarViaPost(int id, String nome, String tipo, boolean disponivel, String codigo) {
        return atualizar(id, nome, tipo, disponivel, codigo);
    }

    public synchronized boolean excluir(int id) { return dados.remove(id) != null; }

    private void validarUnicidade(String codigo, Integer idIgnorado) {
        for (Equipamento item : dados.values()) {
            if (item.codigo().equalsIgnoreCase(codigo)
                    && (idIgnorado == null || item.id() != idIgnorado)) {
                throw new CodigoDuplicadoException("Codigo ja cadastrado: " + codigo);
            }
        }
    }

    public static class CodigoDuplicadoException extends RuntimeException {
        private static final long serialVersionUID = 1L;

		public CodigoDuplicadoException(String mensagem) { super(mensagem); }
    }
}
