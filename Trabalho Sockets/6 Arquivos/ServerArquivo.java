import java.io.*;
import java.net.*;
import java.util.*;

public class ServerArquivo {
    private static final int PORT = 5001;
    private static Map<String, String> usuarios = new HashMap<>();
    private static final String BASE_DIR = "dados";

    public static void main(String[] args) throws IOException {
        usuarios.put("teste", "teste");
        usuarios.put("aluno", "aluno");

        ServerSocket servidor = new ServerSocket(PORT);
        System.out.println("Servidor de arquivos iniciado na porta " + PORT);

        File baseDir = new File(BASE_DIR);
        if (!baseDir.exists()) baseDir.mkdirs();

        while (true) {
            Socket cliente = servidor.accept();
            new Thread(() -> handleClient(cliente)).start();
        }
    }

    private static void handleClient(Socket cliente) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            PrintWriter out = new PrintWriter(cliente.getOutputStream(), true);
            DataOutputStream dos = new DataOutputStream(cliente.getOutputStream());
            DataInputStream dis = new DataInputStream(cliente.getInputStream());
        ) {
            // LOGIN
            out.println("LOGIN USUÁRIO:");
            String username = in.readLine();

            out.println("LOGIN SENHA:");
            String password = in.readLine();

            if (!usuarios.containsKey(username) || !usuarios.get(username).equals(password)) {
                out.println("LOGIN FALHOU");
                cliente.close();
                return;
            }

            out.println("LOGIN FEITO COM SUCESSO");
            System.out.println("Usuário conectado: " + username);

            //cria pasta do usuario
            File userDir = new File(BASE_DIR + "/" + username);
            if (!userDir.exists()) userDir.mkdirs();

            String comando;

            while ((comando = in.readLine()) != null) {
                String[] partes = comando.split(" ", 2);
                String cmd = partes[0].toUpperCase();

                switch (cmd) {

                    case "UPLOAD":
                        if (partes.length < 2) {
                            out.println("USO: UPLOAD nome_arquivo");
                            break;
                        }

                        receberArquivo(dis, userDir, partes[1]);
                        out.println("UPLOAD CONCLUIDO: " + partes[1]);
                        break;

                    case "DOWNLOAD":
                        if (partes.length < 2) {
                            out.println("USO: DOWNLOAD nome_arquivo");
                            break;
                        }

                        enviarArquivo(dos, userDir, partes[1]);
                        break;

                    case "LIST":
                        String[] arquivos = userDir.list();

                        if (arquivos != null && arquivos.length > 0) {
                            for (String f : arquivos) {
                                out.println(f);
                            }
                        }
                        out.println("FIM_LISTA");
                        break;

                    case "SAIR":
                        out.println("Saindo...");
                        cliente.close();
                        return;

                    default:
                        out.println("COMANDO INVALIDO");
                }
            }

        } catch (Exception e) {
            System.out.println("Cliente desconectado: " + cliente.getInetAddress());
        }
    }

    // RECEBER DO CLIENTE (UPLOAD)
    private static void receberArquivo(DataInputStream dis, File userDir, String nomeArquivo) throws IOException {
        long tamanho = dis.readLong();

        if (tamanho <= 0) {
            return;
        }

        File file = new File(userDir, nomeArquivo);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] buffer = new byte[4096];
            long total = 0;

            while (total < tamanho) {
                int lidos = dis.read(buffer, 0, (int)Math.min(buffer.length, tamanho - total));
                if (lidos == -1) break;

                fos.write(buffer, 0, lidos);
                total += lidos;
            }
        }
    }

    // ENVIAR PARA O CLIENTE (DOWNLOAD)
    private static void enviarArquivo(DataOutputStream dos, File userDir, String nomeArquivo) throws IOException {
        File file = new File(userDir, nomeArquivo);

        if (!file.exists()) {
            dos.writeLong(0);
            return;
        }

        dos.writeLong(file.length());

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[4096];
            int enviados;

            while ((enviados = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, enviados);
            }
        }
    }
}
