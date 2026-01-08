import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClientArquivo {
    private static final String HOST = "localhost";
    private static final int PORT = 5001;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try (Socket socket = new Socket(HOST, PORT)) {

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            System.out.println(in.readLine()); //LOGIN USUARIO:
            out.println(scanner.nextLine().trim());

            System.out.println(in.readLine()); //LOGIN SENHA:
            out.println(scanner.nextLine().trim());

            String resposta = in.readLine();
            System.out.println(resposta);

            if (!"LOGIN FEITO COM SUCESSO".equals(resposta)) {
                socket.close();
                return;
            }

            // MENU
            System.out.println("\n=== COMANDOS DISPONÍVEIS ===");
            System.out.println("UPLOAD  -> enviar arquivo para o servidor");
            System.out.println("DOWNLOAD -> baixar arquivo do servidor");
            System.out.println("LIST     -> listar arquivos");
            System.out.println("SAIR -> encerra sua sessão");
            System.out.println("============================\n");

            while (true) {
                System.out.print("Digite um comando:");
                String entrada = scanner.nextLine().trim();

                if (entrada.isEmpty()) {
                    continue; // volta ao menu
                }

                String cmd = entrada.split(" ")[0].toUpperCase();

                // Caso 1: o usuário digitou um caminho/arquivo existente diretamente -> interpretamos como UPLOAD
                File arquivoDireto = new File(entrada);
                if (arquivoDireto.exists() && arquivoDireto.isFile()) {
                    // envia comando ao servidor com o nome do arquivo (somente o nome, sem caminho)
                    String nomeRemoto = arquivoDireto.getName();
                    out.println("UPLOAD " + nomeRemoto);
                    enviarArquivo(dos, arquivoDireto);
                    // lê resposta textual do servidor (ex.: UPLOAD CONCLUIDO: nome)
                    try {
                        String respUpload = in.readLine();
                        if (respUpload != null) System.out.println(respUpload);
                    } catch (IOException e) {
                        System.out.println("Erro ao ler resposta do servidor após upload.");
                    }
                    continue;
                }

                // Caso 2: comandos verbosos
                switch (cmd) {
                    case "UPLOAD":
                        System.out.print("Digite o nome ou caminho do arquivo para upload: ");
                        String nomeUpload = scanner.nextLine().trim();
                        if (nomeUpload.isEmpty()) {
                            System.out.println("Nome de arquivo inválido!");
                            break;
                        }
                        File fup = new File(nomeUpload);
                        if (!fup.exists() || !fup.isFile()) {
                            System.out.println("Arquivo não encontrado! Tente novamente.");
                            break;
                        }
                        String nomeRemoto2 = fup.getName();
                        out.println("UPLOAD " + nomeRemoto2);
                        enviarArquivo(dos, fup);
                        // resposta do servidor
                        try {
                            String resp = in.readLine();
                            if (resp != null) System.out.println(resp);
                        } catch (IOException e) {
                            System.out.println("Erro ao ler resposta do servidor após upload.");
                        }
                        break;

                    case "DOWNLOAD":
                        System.out.print("Digite o nome do arquivo para download (nome no servidor): ");
                        String nomeDownload = scanner.nextLine().trim();
                        if (nomeDownload.isEmpty()) {
                            System.out.println("Nome de arquivo inválido!");
                            break;
                        }
                        out.println("DOWNLOAD " + nomeDownload);
                        receberArquivo(dis, nomeDownload);
                        break;

                    case "LIST":
                        out.println("LIST");
                        try {
                            String linha;
                            while ((linha = in.readLine()) != null) {
                                if ("FIM_LISTA".equals(linha)) break;
                                System.out.println(linha);
                            }
                        } catch (IOException e) {
                            System.out.println("Erro ao ler a lista do servidor.");
                        }
                        break;

                    case "SAIR":
                        out.println("SAIR");
                        try {
                            String s = in.readLine();
                            if (s != null) System.out.println(s);
                        } catch (IOException e) {
                            // ignore
                        }
                        socket.close();
                        System.out.println("Conexão encerrada.");
                        return;

                    default:
                        System.out.println("Comando inválido! Dica:");
                        System.out.println(" - Para enviar um arquivo local, digite o caminho completo ou use o comando UPLOAD.");
                        System.out.println(" - Para baixar, digite DOWNLOAD e depois o nome do arquivo.");
                        System.out.println(" - Para ver arquivos do servidor, digite LIST.");
                        break;
                }
            }

        } catch (ConnectException ce) {
            System.out.println("Não foi possível conectar ao servidor: " + ce.getMessage());
        } catch (IOException e) {
            System.out.println("Erro de I/O: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    // envia arquivo a partir de um File (versão segura)
    private static void enviarArquivo(DataOutputStream dos, File file) throws IOException {
        if (file == null || !file.exists() || !file.isFile()) {
            // informa zero (protocolo do seu servidor/cliente atual)
            dos.writeLong(0);
            return;
        }

        dos.writeLong(file.length());
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[4096];
            int r;
            while ((r = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, r);
            }
        }
    }

    private static void receberArquivo(DataInputStream dis, String nomeArquivo) throws IOException {
        long tamanho = dis.readLong();
        if (tamanho <= 0) {
            System.out.println("Arquivo não encontrado no servidor.");
            return;
        }

        File outFile = new File(nomeArquivo);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            byte[] buffer = new byte[4096];
            long lidos = 0;
            while (lidos < tamanho) {
                int r = dis.read(buffer, 0, (int) Math.min(buffer.length, tamanho - lidos));
                if (r == -1) break;
                fos.write(buffer, 0, r);
                lidos += r;
            }
        }
        System.out.println("Arquivo recebido: " + nomeArquivo);
    }
}
