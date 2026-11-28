package br.edu.infnet.api;

/** O codigo e um identificador didatico, independente do ID numerico. */
public record Equipamento(int id, String nome, String tipo, boolean disponivel, String codigo) {
    // Mantem compatibilidade com o construtor da versao anterior.
    public Equipamento(int id, String nome, String tipo, boolean disponivel) {
        this(id, nome, tipo, disponivel, null);
    }
}
