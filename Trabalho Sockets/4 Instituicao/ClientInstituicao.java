import java.io.*;
import java.net.*;

public class ClientInstituicao {

    private static final int PORT = 6000;

    public static void main(String[] args) throws IOException {

        Socket socket = new Socket("localhost", PORT);

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        // Thread para receber mensagens do servidor
        new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    System.out.println(msg);
                }
            } catch (Exception e) {
                System.out.println("Conexão encerrada.");
            }
        }).start();

        // Enviar comandos para o servidor
        String linha;
        while ((linha = teclado.readLine()) != null) {
            out.println(linha);

            if (linha.equalsIgnoreCase("SAIR")) {
                break;
            }
        }

        socket.close();
    }
}
