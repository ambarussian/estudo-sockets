import java.io.PrintWriter;
import java.net.Socket;
import java.util.Random;

public class ClientLoja implements Runnable {

    private final String filialNome;
    private static final int OCORRENCIAS = 1500;
    private static final Random random = new Random();

    public ClientLoja(String nome) {
        this.filialNome = nome;
    }

    @Override
    public void run() {

        try (Socket socket = new Socket("localhost", 5000);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            // PRIMEIRA LINHA — identifica a filial para o servidor
            out.println(filialNome);

            for (int i = 1; i <= OCORRENCIAS; i++) {

                String ocorrencia = gerarOcorrencia();
                out.println(ocorrencia);

                // print local (apenas cliente)
                if (i % 500 == 0) {
                    System.out.println(filialNome + " enviou " + i + " ocorrências");
                }

                Thread.sleep(5 + random.nextInt(10));
            }

        } catch (Exception e) {
            System.out.println(filialNome + " encontrou um erro: " + e.getMessage());
        }
    }

    private String gerarOcorrencia() {
        String tipo = random.nextBoolean() ? "VENDA" : "COMPRA";
        double valor = 10 + random.nextDouble() * 490;
        String valorStr = String.format("%.2f", valor).replace(".", ",");

        return tipo + " - " + valorStr;
    }

    public static void main(String[] args) {

        for (int i = 1; i <= 5; i++) {
            new Thread(new ClientLoja("Filial " + i)).start();
        }

    }
}
