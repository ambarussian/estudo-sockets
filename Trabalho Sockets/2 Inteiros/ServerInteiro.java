import java.io.*;
import java.net.*;
import java.util.*;

public class ServerInteiro {

    public static final int PORT = 6000;

    public static void main(String[] args) {

        System.out.println("Servidor escutando na porta " + PORT + "...");

        try (ServerSocket server = new ServerSocket(PORT)) {

            while (true) {

                Socket socket = server.accept();
                System.out.println("Cliente conectado.");

                try (
                        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                        PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
                ) {

                    //LE UMA LINHA COM VARIOS NUMEROS
                    String linhaNumeros = in.readLine();

                    if (linhaNumeros == null || linhaNumeros.trim().isEmpty()) {
                        out.println("ERRO: Nenhum número recebido.");
                        continue;
                    }

                    String[] partes = linhaNumeros.trim().split("\\s+");
                    List<Integer> numeros = new ArrayList<>();

                    try {
                        for (String p : partes) {
                            numeros.add(Integer.parseInt(p));
                        }
                    } catch (NumberFormatException e) {
                        out.println("ERRO: Valores inválidos.");
                        continue;
                    }

                    //LE A OPERACAO
                    String operacao = in.readLine();

                    if (operacao == null) {
                        out.println("ERRO: Nenhuma operação enviada.");
                        continue;
                    }

                    operacao = operacao.trim().toLowerCase();

                    double resultado = 0;

                    switch (operacao) {
                        case "soma":
                            resultado = numeros.stream().mapToInt(i -> i).sum();
                            break;

                        case "subtracao":
                            resultado = numeros.get(0);
                            for (int i = 1; i < numeros.size(); i++) {
                                resultado -= numeros.get(i);
                            }
                            break;

                        case "media":
                            resultado = numeros.stream().mapToInt(i -> i).average().orElse(0);
                            break;

                        default:
                            out.println("ERRO: Operação inválida.");
                            continue;
                    }

                    //ENVIA RESULTADO
                    out.println("RESULTADO: " + resultado);
                    System.out.println("Resultado enviado: " + resultado);

                } catch (Exception e) {
                    System.out.println("Erro no cliente: " + e.getMessage());
                } finally {
                    socket.close();
                    System.out.println("Cliente desconectado.");
                }
            }

        } catch (IOException e) {
            System.out.println("Erro ao iniciar servidor: " + e.getMessage());
        }
    }
}
