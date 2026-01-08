import java.io.*;
import java.net.*;
import java.util.*;

public class ServerFortune {

    // Lista sincronizada
    private static final List<String> fortunes = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        // frases iniciais
        fortunes.add("A vida eh bela igual um pao com mussarela.");
        fortunes.add("Voce pode mais do que imagina (ou menos tambem nunca se sabe).");
        fortunes.add("Olhe para os dois lados para atravessar a rua.");
        fortunes.add("Você deveria adotar um animal de estimacao.");
        fortunes.add("A vida eh  curta demais para nao aproveitar o hoje!");

        ServerSocket server = new ServerSocket(5000);
        System.out.println("Servidor rodando na porta 5000...");

        while (true) {
            Socket sock = server.accept();
            System.out.println("Cliente conectado: " + sock.getRemoteSocketAddress());
            new Thread(new ClientHandler(sock)).start();
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;

        ClientHandler(Socket socket) { this.socket = socket; }

        @Override
        public void run() {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
            ) {
                String linha;
                while ((linha = in.readLine()) != null) {
                    linha = linha.trim();
                    if (linha.isEmpty()) continue;

                    System.out.println("Recebido: " + linha);

                    if (linha.equalsIgnoreCase("GET-FORTUNE")) {
                        // Retorna apenas UMA frase aleatória
                        String chosen;
                        synchronized (fortunes) {
                            if (fortunes.isEmpty()) {
                                chosen = "SEM_FORTUNES";
                            } else {
                                Random r = new Random();
                                chosen = fortunes.get(r.nextInt(fortunes.size()));
                            }
                        }
                        out.println(chosen);
                    }

                    else if (linha.equalsIgnoreCase("LST-FORTUNE")) {
                        // Lista todas com índice; encerra com END
                        synchronized (fortunes) {
                            for (int i = 0; i < fortunes.size(); i++) {
                                out.println(i + ": " + fortunes.get(i));
                            }
                        }
                        out.println("END");
                    }

                    else if (linha.regionMatches(true, 0, "ADD-FORTUNE", 0, "ADD-FORTUNE".length())) {
                        // pega tudo depois do primeiro espaço após o token
                        String frase = linha.length() > "ADD-FORTUNE".length()
                                ? linha.substring("ADD-FORTUNE".length()).trim()
                                : "";

                        if (frase.isEmpty()) {
                            out.println("ERRO: frase vazia");
                        } else {
                            synchronized (fortunes) {
                                fortunes.add(frase);
                            }
                            out.println("OK");
                        }
                    }

                    else if (linha.regionMatches(true, 0, "UPD-FORTUNE", 0, "UPD-FORTUNE".length())) {
                        // formato: UPD-FORTUNE <pos> <nova frase>
                        // split com limite para não quebrar a frase
                        String[] partes = linha.split(" ", 3);
                        if (partes.length < 3) {
                            out.println("ERRO: formato correto: UPD-FORTUNE <pos> <nova frase>");
                        } else {
                            try {
                                int pos = Integer.parseInt(partes[1]);
                                String nova = partes[2].trim();
                                synchronized (fortunes) {
                                    if (pos < 0 || pos >= fortunes.size()) {
                                        out.println("ERRO: posição inválida");
                                    } else if (nova.isEmpty()) {
                                        out.println("ERRO: frase vazia");
                                    } else {
                                        fortunes.set(pos, nova);
                                        out.println("OK");
                                    }
                                }
                            } catch (NumberFormatException ex) {
                                out.println("ERRO: posição deve ser número");
                            }
                        }
                    }

                    else if (linha.equalsIgnoreCase("QUIT") || linha.equalsIgnoreCase("EXIT")) {
                        out.println("BYE");
                        break;
                    }

                    else {
                        out.println("COMANDO INVALIDO");
                    }
                }
            } catch (IOException e) {
                System.out.println("Erro com cliente: " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("Cliente desconectado.");
            }
        }
    }
}
