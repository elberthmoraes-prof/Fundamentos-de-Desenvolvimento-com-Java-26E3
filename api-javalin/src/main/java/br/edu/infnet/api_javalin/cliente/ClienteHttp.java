package br.edu.infnet.api_javalin.cliente;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public class ClienteHttp {      

    public static RespostaHttp executarRequisicao(String metodo, String endereco, String json) {

        HttpURLConnection conexao = null;

        StringBuilder sb = new StringBuilder();
        int status = 0;
        String location = null;
        String allow = null;
        
        try {

            // 1 - Abertura da conexão.
            conexao = (HttpURLConnection)URI.create(endereco).toURL().openConnection();

            // 2 - Configuração da requisição.
            conexao.setRequestMethod(metodo);
            conexao.setConnectTimeout(5000);
            conexao.setReadTimeout(5000);

            conexao.setRequestProperty("Accept", "application/json");

            // 3 - Envio do JSON, quando necessário.
            if (json != null) {

                conexao.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

                conexao.setDoOutput(true);

                byte[] dados = json.getBytes(StandardCharsets.UTF_8);

                try (DataOutputStream escrita = new DataOutputStream(conexao.getOutputStream())) {

                    escrita.write(dados);
                }
            }

            // 4 - Recuperação do status HTTP.
            status = conexao.getResponseCode();

            System.out.println();
            System.out.println("==============================");

            System.out.println("MÉTODO: " + metodo);
            System.out.println("URL: " + endereco);
            System.out.println("STATUS HTTP: " + status);

            System.out.println("CONTENT TYPE: " + conexao.getContentType());

            location = conexao.getHeaderField("Location");
            System.out.println("LOCATION: " + location);

            allow = conexao.getHeaderField("Allow");
            System.out.println("ALLOW: " + allow);

            
            
            // 5 - Seleção do fluxo.
            InputStream fluxo = status >= 400
                    ? conexao.getErrorStream()
                    : conexao.getInputStream();

            // 6 - Leitura do conteúdo.
            if (fluxo != null) {

                try (BufferedReader leitura = new BufferedReader(new InputStreamReader(fluxo, StandardCharsets.UTF_8))) {

                    String linha = leitura.readLine();

                    while (linha != null) {

                        System.out.println(linha);
                        
                        sb.append(linha).append(System.lineSeparator());
                        
                        linha = leitura.readLine();
                    }
                }

            } else {

                System.out.println("Resposta sem conteúdo.");
            }

        } catch (IOException e) {

            System.out.println("Falha de comunicação: " + e.getMessage());

            e.printStackTrace();
            
            return null;

        } finally {

            if (conexao != null) {
                conexao.disconnect();
            }

            System.out.println("Processo encerrado!!!");
        }
        
        return new RespostaHttp(status, sb.toString(), location, allow);
    }
}