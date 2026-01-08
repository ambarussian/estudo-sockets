import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClientInteiro {

    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 6000)) {

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true
            );

            Scanner sc = new Scanner(System.in);

            System.out.println("Digite quantos números quiser separados por espaço. Exemplo: 5 10 15");
            System.out.print("Seus números: ");
            String numeros = sc.nextLine();
            out.println(numeros);

            System.out.println("Escolha a operação:");
            System.out.println("SOMA | SUBTRACAO | MEDIA");
            System.out.print("Operação: ");

            String operacao = sc.nextLine().trim().toLowerCase();
            out.println(operacao);

            // Recebe o resultado
            String resposta = in.readLine();
            System.out.println("\nResposta do servidor: " + resposta);

            //espera o fechamento da conexão para avisar
            if (in.readLine() == null) {
                System.out.println("\nVocê foi desconectado.");
            }

            sc.close();

        } catch (Exception e) {
            System.out.println("\nVocê foi desconectado.");
        }
    }
}
