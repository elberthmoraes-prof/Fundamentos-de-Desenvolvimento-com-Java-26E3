package br.edu.infnet.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** API local de apoio as aulas: 19/11, 26/11 e 27/11. */
public class Servidor {
    private static final String ROTA = "/api/equipamentos";
    private static final String ROTA_CODIGO = "/api/codigos/novo";

    public static void main(String[] args) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 8081), 0);
        RepositorioEquipamentos repositorio = new RepositorioEquipamentos();
        servidor.createContext(ROTA, new EquipamentosHandler(repositorio));
        servidor.createContext(ROTA_CODIGO, new CodigoHandler(repositorio));
        servidor.start();
        System.out.println("Servidor iniciado (apenas neste computador):");
        System.out.println("http://localhost:8081" + ROTA);
        System.out.println("http://localhost:8081" + ROTA_CODIGO);
        System.out.println("Use Stop/Terminate do Eclipse para encerrar ou reiniciar os dados.");
    }

    private static final class CodigoHandler implements HttpHandler {
        private final RepositorioEquipamentos repositorio;
        CodigoHandler(RepositorioEquipamentos repositorio) { this.repositorio = repositorio; }
        @Override public void handle(HttpExchange troca) throws IOException {
            try {
                if (!troca.getRequestURI().getPath().equals(ROTA_CODIGO)) {
                    EquipamentosHandler.responderErro(troca, 404, "Rota inexistente"); return;
                }
                troca.getResponseHeaders().set("Allow", "GET, OPTIONS");
                String metodo = troca.getRequestMethod();
                System.out.println(metodo + " " + troca.getRequestURI());
                if (metodo.equals("OPTIONS")) { troca.sendResponseHeaders(204, -1); return; }
                if (!metodo.equals("GET")) { EquipamentosHandler.responderErro(troca, 405, "Metodo nao permitido"); return; }
                String codigo = repositorio.gerarCodigo();
                EquipamentosHandler.responder(troca, 200, "{\"codigo\":" + JsonSimples.texto(codigo) + "}");
            } finally { troca.close(); }
        }
    }

    private static final class EquipamentosHandler implements HttpHandler {
        private final RepositorioEquipamentos repositorio;
        EquipamentosHandler(RepositorioEquipamentos repositorio) { this.repositorio = repositorio; }

        @Override public void handle(HttpExchange troca) throws IOException {
            try {
                processar(troca);
            } catch (RepositorioEquipamentos.CodigoDuplicadoException e) {
                responderErro(troca, 409, e.getMessage());
            } catch (IllegalArgumentException e) {
                responderErro(troca, 400, e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
                responderErro(troca, 500, "Falha interna do servidor");
            } finally { troca.close(); }
        }

        private void processar(HttpExchange troca) throws IOException {
            String caminho = troca.getRequestURI().getPath();
            String sufixo = caminho.substring(ROTA.length());
            if (!sufixo.isEmpty() && !sufixo.startsWith("/")) {
                responderErro(troca, 404, "Rota inexistente"); return;
            }
            boolean colecao = sufixo.isEmpty() || sufixo.equals("/");
            Integer id = null;
            if (!colecao) {
                String parte = sufixo.substring(1);
                if (parte.isEmpty() || parte.contains("/") || !parte.matches("[0-9]+")) {
                    responderErro(troca, 404, "Rota inexistente"); return;
                }
                try { id = Integer.parseInt(parte); }
                catch (NumberFormatException e) { responderErro(troca, 404, "ID inexistente"); return; }
            }
            String metodo = troca.getRequestMethod();
            String permitidos = colecao ? "GET, POST, OPTIONS" : "GET, POST, PUT, DELETE, OPTIONS";
            troca.getResponseHeaders().set("Allow", permitidos);
            System.out.println(metodo + " " + troca.getRequestURI());
            if (metodo.equals("OPTIONS")) { troca.sendResponseHeaders(204, -1); return; }
            if (colecao) {
                switch (metodo) {
                    case "GET" -> listar(troca);
                    case "POST" -> criar(troca);
                    default -> responderErro(troca, 405, "Metodo nao permitido nesta rota");
                }
            } else {
                switch (metodo) {
                    case "GET" -> buscar(troca, id);
                    case "POST" -> atualizarPost(troca, id);
                    case "PUT" -> atualizar(troca, id);
                    case "DELETE" -> excluir(troca, id);
                    default -> responderErro(troca, 405, "Metodo nao permitido nesta rota");
                }
            }
        }

        private void listar(HttpExchange troca) throws IOException {
            Map<String, String> parametros = parametros(troca.getRequestURI().getRawQuery());
            String tipo = parametros.get("tipo");
            Integer limite = null;
            if (parametros.containsKey("limite")) {
                try { limite = Integer.parseInt(parametros.get("limite")); }
                catch (NumberFormatException e) { throw new IllegalArgumentException("limite deve ser um numero inteiro"); }
                if (limite <= 0) throw new IllegalArgumentException("limite deve ser positivo");
            }
            responder(troca, 200, JsonSimples.lista(repositorio.listar(tipo, limite)));
        }

        private void buscar(HttpExchange troca, int id) throws IOException {
            Equipamento e = repositorio.buscar(id);
            if (e == null) { responderErro(troca, 404, "Equipamento nao encontrado"); return; }
            responder(troca, 200, JsonSimples.equipamento(e));
        }

        private void criar(HttpExchange troca) throws IOException {
            Campos campos = lerCampos(troca);
            Equipamento novo = repositorio.criar(campos.nome, campos.tipo, campos.disponivel, campos.codigo);
            troca.getResponseHeaders().set("Location", ROTA + "/" + novo.id());
            responder(troca, 201, JsonSimples.equipamento(novo));
        }

        private void atualizar(HttpExchange troca, int id) throws IOException {
            if (repositorio.buscar(id) == null) { responderErro(troca, 404, "Equipamento nao encontrado"); return; }
            Campos campos = lerCampos(troca);
            Equipamento e = repositorio.atualizar(id, campos.nome, campos.tipo, campos.disponivel, campos.codigo);
            responder(troca, 200, JsonSimples.equipamento(e));
        }

        private void atualizarPost(HttpExchange troca, int id) throws IOException {
            if (repositorio.buscar(id) == null) { responderErro(troca, 404, "Equipamento nao encontrado"); return; }
            Campos campos = lerCampos(troca);
            Equipamento e = repositorio.atualizarViaPost(id, campos.nome, campos.tipo, campos.disponivel, campos.codigo);
            responder(troca, 200, JsonSimples.equipamento(e));
        }

        private void excluir(HttpExchange troca, int id) throws IOException {
            if (id == 2) { responderErro(troca, 403, "Equipamento protegido: exclusao proibida"); return; }
            if (!repositorio.excluir(id)) { responderErro(troca, 404, "Equipamento nao encontrado"); return; }
            troca.sendResponseHeaders(204, -1);
        }

        private static Campos lerCampos(HttpExchange troca) throws IOException {
            String contentType = troca.getRequestHeaders().getFirst("Content-Type");
            if (contentType == null || !contentType.toLowerCase().startsWith("application/json"))
                throw new IllegalArgumentException("Content-Type deve ser application/json");
            byte[] bytes = troca.getRequestBody().readNBytes(16385);
            if (bytes.length > 16384) throw new IllegalArgumentException("JSON acima do limite de 16 KB");
            Map<String, Object> dados = JsonSimples.lerObjeto(new String(bytes, StandardCharsets.UTF_8));
            if (!(dados.size() == 3 || dados.size() == 4)
                    || !dados.containsKey("nome") || !dados.containsKey("tipo") || !dados.containsKey("disponivel")
                    || (dados.size() == 4 && !dados.containsKey("codigo")))
                throw new IllegalArgumentException("Informe nome, tipo, disponivel e, opcionalmente, codigo");
            Object nome = dados.get("nome"), tipo = dados.get("tipo"), disponivel = dados.get("disponivel");
            if (!(nome instanceof String n) || n.isBlank() || n.length() > 100)
                throw new IllegalArgumentException("nome deve conter de 1 a 100 caracteres");
            if (!(tipo instanceof String t) || t.isBlank() || t.length() > 40)
                throw new IllegalArgumentException("tipo deve conter de 1 a 40 caracteres");
            if (!(disponivel instanceof Boolean d))
                throw new IllegalArgumentException("disponivel deve ser true ou false");
            String codigo = null;
            if (dados.containsKey("codigo")) {
                Object valor = dados.get("codigo");
                if (!(valor instanceof String c) || !c.matches("LAB-[0-9]{4,}"))
                    throw new IllegalArgumentException("codigo deve seguir o formato LAB-1001");
                codigo = c;
            }
            return new Campos(n.trim(), t.trim(), d, codigo);
        }

        private static Map<String, String> parametros(String consulta) {
            Map<String, String> resultado = new HashMap<>();
            if (consulta == null || consulta.isBlank()) return resultado;
            for (String parte : consulta.split("&")) {
                String[] dupla = parte.split("=", 2);
                String chave = URLDecoder.decode(dupla[0], StandardCharsets.UTF_8);
                String valor = dupla.length == 2 ? URLDecoder.decode(dupla[1], StandardCharsets.UTF_8) : "";
                resultado.put(chave, valor);
            }
            return resultado;
        }

        private static void responderErro(HttpExchange troca, int codigo, String mensagem) throws IOException {
            responder(troca, codigo, "{\"erro\":" + JsonSimples.texto(mensagem) + "}");
        }

        private static void responder(HttpExchange troca, int codigo, String json) throws IOException {
            byte[] corpo = json.getBytes(StandardCharsets.UTF_8);
            troca.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            troca.sendResponseHeaders(codigo, corpo.length);
            try (var saida = troca.getResponseBody()) { saida.write(corpo); }
        }

        private record Campos(String nome, String tipo, boolean disponivel, String codigo) {}
    }
}
