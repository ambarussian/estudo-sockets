import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClientFortune {
    public static void main(String[] args) throws Exception {
        try (Socket sock = new Socket("127.0.0.1", 5000);
             BufferedReader in = new BufferedReader(new InputStreamReader(sock.getInputStream()));
             PrintWriter out = new PrintWriter(sock.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("Conectado ao servidor de fortunes.");
            System.out.println("Comandos válidos: GET-FORTUNE | LST-FORTUNE | ADD-FORTUNE <frase> | UPD-FORTUNE <pos> <frase> | QUIT");

            while (true) {
                System.out.print("> ");
                String line = sc.nextLine();
                if (line == null) break;
                line = line.trim();
                if (line.isEmpty()) continue;

                out.println(line);

                // comportamento de leitura depende do comando
                String cmd = line.split(" ", 2)[0].toUpperCase();

                if (cmd.equals("GET-FORTUNE")) {
                    String resp = in.readLine();
                    System.out.println("Servidor: " + resp);
                }
                else if (cmd.equals("LST-FORTUNE")) {
                    String l;
                    while ((l = in.readLine()) != null) {
                        if ("END".equals(l)) break;
                        System.out.println(l);
                    }
                }
                else if (cmd.equals("ADD-FORTUNE") || cmd.equals("UPD-FORTUNE")) {
                    // espera resposta única OK ou ERRO
                    System.out.println("Servidor: " + in.readLine());
                }
                else if (cmd.equals("QUIT") || cmd.equals("EXIT")) {
                    System.out.println("Servidor: " + in.readLine());
                    break;
                } else {
                    // server responde COMANDO INVALIDO ou similar
                    System.out.println("Servidor: " + in.readLine());
                }
            }
        }
    }
}
