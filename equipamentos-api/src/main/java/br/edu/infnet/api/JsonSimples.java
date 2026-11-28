package br.edu.infnet.api;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Le apenas objetos JSON planos com campos string, boolean, numero inteiro ou null.
 * E intencionalmente pequeno para a oficina; nao substitui Jackson/Gson em producao.
 */
public final class JsonSimples {
    private JsonSimples() {}

    public static Map<String, Object> lerObjeto(String json) {
        Leitor leitor = new Leitor(json);
        Map<String, Object> resultado = new LinkedHashMap<>();
        leitor.espacos();
        leitor.exigir('{');
        leitor.espacos();
        if (leitor.consumir('}')) {
            leitor.fim();
            return resultado;
        }
        do {
            leitor.espacos();
            String chave = leitor.string();
            leitor.espacos();
            leitor.exigir(':');
            leitor.espacos();
            if (resultado.containsKey(chave)) throw new IllegalArgumentException("Campo repetido: " + chave);
            resultado.put(chave, leitor.valor());
            leitor.espacos();
            if (leitor.consumir('}')) {
                leitor.fim();
                return resultado;
            }
            leitor.exigir(',');
        } while (true);
    }

    public static String texto(String valor) {
        if (valor == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 32) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }

    public static String equipamento(Equipamento e) {
        return "{\"id\":" + e.id() + ",\"nome\":" + texto(e.nome())
                + ",\"tipo\":" + texto(e.tipo())
                + ",\"disponivel\":" + e.disponivel() + ",\"codigo\":" + texto(e.codigo()) + "}";
    }

    public static String lista(Iterable<Equipamento> equipamentos) {
        StringBuilder sb = new StringBuilder("[");
        for (Equipamento e : equipamentos) {
            if (sb.length() > 1) sb.append(',');
            sb.append(equipamento(e));
        }
        return sb.append(']').toString();
    }

    private static final class Leitor {
        private final String entrada;
        private int i;
        Leitor(String entrada) { this.entrada = entrada == null ? "" : entrada; }
        void espacos() { while (i < entrada.length() && Character.isWhitespace(entrada.charAt(i))) i++; }
        boolean consumir(char c) {
            if (i < entrada.length() && entrada.charAt(i) == c) { i++; return true; }
            return false;
        }
        void exigir(char c) {
            if (!consumir(c)) throw new IllegalArgumentException("JSON invalido: esperado '" + c + "' na posicao " + i);
        }
        void fim() {
            espacos();
            if (i != entrada.length()) throw new IllegalArgumentException("JSON invalido: caracteres extras");
        }
        String string() {
            exigir('"');
            StringBuilder sb = new StringBuilder();
            while (i < entrada.length()) {
                char c = entrada.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (i == entrada.length()) throw new IllegalArgumentException("Escape JSON incompleto");
                    char e = entrada.charAt(i++);
                    switch (e) {
                        case '"', '\\', '/' -> sb.append(e);
                        case 'n' -> sb.append('\n');
                        case 't' -> sb.append('\t');
                        case 'r' -> sb.append('\r');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'u' -> {
                            if (i + 4 > entrada.length()) throw new IllegalArgumentException("Unicode JSON incompleto");
                            try { sb.append((char) Integer.parseInt(entrada.substring(i, i + 4), 16)); }
                            catch (NumberFormatException ex) { throw new IllegalArgumentException("Unicode JSON invalido"); }
                            i += 4;
                        }
                        default -> throw new IllegalArgumentException("Escape JSON invalido");
                    }
                } else {
                    if (c < 32) throw new IllegalArgumentException("Caractere de controle invalido");
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("String JSON nao terminada");
        }
        Object valor() {
            if (i >= entrada.length()) throw new IllegalArgumentException("Valor JSON ausente");
            if (entrada.charAt(i) == '"') return string();
            if (entrada.startsWith("true", i)) { i += 4; return true; }
            if (entrada.startsWith("false", i)) { i += 5; return false; }
            if (entrada.startsWith("null", i)) { i += 4; return null; }
            int inicio = i;
            if (consumir('-')) {}
            while (i < entrada.length() && Character.isDigit(entrada.charAt(i))) i++;
            if (inicio == i || (entrada.charAt(inicio) == '-' && i == inicio + 1))
                throw new IllegalArgumentException("Valor JSON nao suportado");
            try { return Integer.parseInt(entrada.substring(inicio, i)); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("Numero inteiro JSON invalido"); }
        }
    }
}
