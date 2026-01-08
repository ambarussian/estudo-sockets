import java.io.*;
import java.net.*;
import java.util.*;

class ResumoFilial {
    int vendas = 0;
    int compras = 0;
    int totalOcorrencias = 0;
    double totalValorVendas = 0.0;
    double totalValorCompras = 0.0;
}

public class ServerLoja {

    private static final int PORT = 5000;
    private static final int OCORRENCIAS_DIA = 1500;
    private static final int TOTAL_FILIAIS = 5;

    private static final Map<String, ResumoFilial> resumo = new HashMap<>();
    private static final Set<String> filiaisConcluidas = new HashSet<>();

    private static boolean servidorEncerrado = false;

    public static void main(String[] args) {

        System.out.println("=== SERVIDOR INICIADO (1 DIA) ===");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (!servidorEncerrado) {
                Socket socket = serverSocket.accept();
                new Thread(new ClientHandler(socket)).start();
            }

        } catch (Exception e) {
            System.out.println("Servidor finalizado.");
        }
    }

    private static synchronized void registrarInicio(String filial) {
        if (!resumo.containsKey(filial)) {
            resumo.put(filial, new ResumoFilial());
            System.out.println("Filial " + filial + " conectada.");
        }
    }

    private static synchronized void registrarOcorrencia(String filial, String linha) {

        try {
            String[] partes = linha.split(" - ");
            if (partes.length != 2) return;

            String operacao = partes[0].trim();
            String valorStr = partes[1].trim().replace(",", ".");
            double valor = Double.parseDouble(valorStr);

            ResumoFilial r = resumo.get(filial);

            r.totalOcorrencias++;

            if (operacao.equalsIgnoreCase("VENDA")) {
                r.vendas++;
                r.totalValorVendas += valor;
            } else if (operacao.equalsIgnoreCase("COMPRA")) {
                r.compras++;
                r.totalValorCompras += valor;
            }

            if (r.totalOcorrencias == OCORRENCIAS_DIA) {
                registrarFinalizacao(filial);
            }

        } catch (Exception e) {
            System.out.println("Erro ao processar linha da filial " + filial + ": " + linha);
        }
    }

    private static synchronized void registrarFinalizacao(String filial) {
        filiaisConcluidas.add(filial);

        if (filiaisConcluidas.size() == TOTAL_FILIAIS) {
            imprimirResumoFinal();
            encerrarServidor();
        }
    }

    private static void imprimirResumoFinal() {
        System.out.println("\n=== TODAS AS FILIAIS CONCLUÍRAM O DIA ===\n");

        for (String filial : resumo.keySet()) {
            ResumoFilial r = resumo.get(filial);

            System.out.println("FILIAL " + filial + " FEZ " +
                    r.vendas + " VENDAS E " +
                    r.compras + " COMPRAS TOTALIZANDO " +
                    r.totalOcorrencias + " OCORRÊNCIAS NO DIA");
        }

        System.out.println("\n=== FIM DO RELATÓRIO DO DIA ===\n");
    }

    private static void encerrarServidor() {
        servidorEncerrado = true;
        System.out.println("Encerrando servidor...");
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {}
        System.exit(0);
    }

    private static class ClientHandler implements Runnable {

        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            ) {

                String filial = in.readLine();
                registrarInicio(filial);

                String linha;
                while ((linha = in.readLine()) != null && !servidorEncerrado) {
                    registrarOcorrencia(filial, linha);
                }

            } catch (Exception ignored) {}
        }
    }
}
