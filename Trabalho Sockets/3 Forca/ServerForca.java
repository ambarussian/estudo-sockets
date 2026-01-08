import java.io.*;
import java.net.*;
import java.util.*;

public class ServerForca {

    private static final String[][] BONECO = {
            {""},
            {" O"},
            {" O", " |"},
            {" O", "/|"},
            {" O", "/|\\"},
            {" O", "/|\\", "/"},
            {" O", "/|\\", "/ \\"}
    };

    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(12345);
        System.out.println("Servidor aguardando...");

        Socket s = ss.accept();
        System.out.println("Cliente conectado.");

        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String palavra = "ABACAXI";
        Set<Character> tentadas = new HashSet<>();
        int erros = 0;

        out.println(palavra.length());

        while (true) {

            String guess = in.readLine();
            if (guess == null) break;

            if (guess.length() != 1) {
                out.println("ERRO Digite apenas 1 letra");
                continue;
            }

            char c = Character.toUpperCase(guess.charAt(0));

            if (!Character.isLetter(c)) {
                out.println("ERRO Apenas letras");
                continue;
            }

            if (!tentadas.contains(c)) {
                tentadas.add(c);

                if (palavra.indexOf(c) < 0) {
                    erros++;
                }
            }

            String masked = mascara(palavra, tentadas);

            // GANHOU
            if (masked.equals(palavra)) {
                out.println("WIN " + masked);
                break;
            }

            // PERDEU
            if (erros >= 6) {
                out.println("LOSE " + palavra);
                break;
            }

            // 1️⃣ envia erros + palavra
            out.println("STATUS " + erros + " " + masked);

            // 2️⃣ envia qtd de linhas do boneco
            out.println(BONECO[erros].length);

            // 3️⃣ envia o boneco linha por linha
            for (String parte : BONECO[erros]) {
                out.println(parte);
            }
        }

        s.close();
        ss.close();
    }

    private static String mascara(String palavra, Set<Character> tentadas) {
        StringBuilder sb = new StringBuilder();
        for (char p : palavra.toCharArray()) {
            sb.append(tentadas.contains(p) ? p : "_");
        }
        return sb.toString();
    }
}
