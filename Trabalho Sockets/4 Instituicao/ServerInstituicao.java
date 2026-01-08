import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class ServerInstituicao {

    private static final int PORT = 6000;
    private static Map<Integer, Conta> contas = new ConcurrentHashMap<>();

    //CONTA
    static class Conta {
        private double saldo;
        private final ReentrantLock lock = new ReentrantLock();
        private final List<PrintWriter> observadores = new ArrayList<>();

        public Conta(double saldoInicial) {
            this.saldo = saldoInicial;
        }

        public void adicionarObservador(PrintWriter out) {
            synchronized (observadores) {
                if (!observadores.contains(out)) {
                    observadores.add(out);
                }
            }
        }

        public void removerObservador(PrintWriter out) {
            synchronized (observadores) {
                observadores.remove(out);
            }
        }

        private void notificar() {
            synchronized (observadores) {
                for (PrintWriter out : observadores) {
                    out.println(">>> Saldo atualizado: " + saldo);
                }
            }
        }

        public void depositar(double valor) {
            lock.lock();
            try {
                saldo += valor;
                notificar();
            } finally {
                lock.unlock();
            }
        }

        public boolean sacar(double valor) {
            lock.lock();
            try {
                if (valor <= saldo) {
                    saldo -= valor;
                    notificar();
                    return true;
                }
                return false;
            } finally {
                lock.unlock();
            }
        }

        public double getSaldo() {
            lock.lock();
            try {
                return saldo;
            } finally {
                lock.unlock();
            }
        }
    }

    //MAIN
    public static void main(String[] args) throws IOException {

        contas.put(1, new Conta(1000));
        contas.put(2, new Conta(500));

        ServerSocket servidor = new ServerSocket(PORT);
        System.out.println("Servidor da Instituição iniciado na porta " + PORT + "...");

        while (true) {
            Socket cliente = servidor.accept();
            System.out.println("Novo cliente conectado.");

            new Thread(() -> handleClient(cliente)).start();
        }
    }

    //CLIENTE
    private static void handleClient(Socket cliente) {

        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
                PrintWriter out = new PrintWriter(cliente.getOutputStream(), true)
        ) {
            out.println("Bem-vindo!");
            out.println("Informe o número da conta (1 ou 2) ou SAIR:");

            Conta conta = null;

            while (conta == null) {

                String entrada = in.readLine();

                if (entrada == null || entrada.equalsIgnoreCase("SAIR")) {
                    out.println("Conexão encerrada.");
                    return;
                }

                try {
                    int num = Integer.parseInt(entrada);
                    conta = contas.get(num);

                    if (conta == null) {
                        out.println("Conta inválida. Tente novamente:");
                    }

                } catch (NumberFormatException e) {
                    out.println("Digite um número válido ou SAIR:");
                }
            }

            conta.adicionarObservador(out);

            out.println("Conta acessada com sucesso!");
            out.println("Comandos disponíveis:");
            out.println("DEPOSITO <valor>");
            out.println("SAQUE <valor>");
            out.println("SALDO");
            out.println("SAIR");

            String linha;

            while ((linha = in.readLine()) != null) {

                String[] p = linha.split(" ");
                String comando = p[0].toUpperCase();

                switch (comando) {

                    case "DEPOSITO":
                        if (p.length < 2) {
                            out.println("Formato inválido. Use: DEPOSITO <valor>");
                            break;
                        }
                        try {
                            double valor = Double.parseDouble(p[1]);

                            if (valor <= 0) {
                                out.println("O valor deve ser maior que zero.");
                                break;
                            }

                            conta.depositar(valor);
                            out.println("Depósito realizado com sucesso.");

                        } catch (NumberFormatException e) {
                            out.println("Valor inválido.");
                        }
                        break;

                    case "SAQUE":
                        if (p.length < 2) {
                            out.println("Formato inválido. Use: SAQUE <valor>");
                            break;
                        }
                        try {
                            double valor = Double.parseDouble(p[1]);

                            if (valor <= 0) {
                                out.println("O valor deve ser maior que zero.");
                                break;
                            }

                            boolean sucesso = conta.sacar(valor);

                            if (sucesso)
                                out.println("Saque realizado com sucesso.");
                            else
                                out.println("Saldo insuficiente.");

                        } catch (NumberFormatException e) {
                            out.println("Valor inválido.");
                        }
                        break;

                    case "SALDO":
                        out.println("💰 Saldo atual: " + conta.getSaldo());
                        break;

                    case "SAIR":
                        out.println("Encerrando conexão...");
                        conta.removerObservador(out);
                        return;

                    default:
                        out.println("Comando inválido.");
                }
            }

        } catch (Exception e) {
            System.out.println("Erro com cliente: " + e.getMessage());
        } finally {
            try {
                cliente.close();
            } catch (IOException ignored) {}
            System.out.println("Cliente desconectado.");
        }
    }
}
