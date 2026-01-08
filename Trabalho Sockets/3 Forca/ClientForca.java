import java.io.*;
import java.net.*;

public class ClientForca {
    public static void main(String[] args) throws Exception {

        Socket s = new Socket("localhost", 12345);

        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        int tamanho = Integer.parseInt(in.readLine());
        System.out.println("Palavra tem " + tamanho + " letras");

        while (true) {

            System.out.print("Digite letra: ");
            String g = teclado.readLine();
            out.println(g);

            String resp = in.readLine();

            if (resp.startsWith("ACERTOU!") || resp.startsWith("ERROU!")) {
                System.out.println(resp);
                break;
            }

            if (resp.startsWith("ERRO")) {
                System.out.println(resp);
                continue;
            }

            // STATUS erros palavra
            System.out.println(resp);

            // lê quantidade de linhas do boneco
            int linhas = Integer.parseInt(in.readLine());

            // desenha o boneco
            for (int i = 0; i < linhas; i++) {
                System.out.println(in.readLine());
            }

            System.out.println(); // linha em branco
        }

        s.close();
    }
}
