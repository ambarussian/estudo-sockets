import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class ChatSender {
    public static void main(String[] args) throws Exception {

        int porta = 5000;
        InetAddress grupo = InetAddress.getByName("230.0.0.1");

        DatagramSocket socket = new DatagramSocket();
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Digite mensagens para enviar ao grupo:");

        while (true) {
            String msg = teclado.readLine();
            byte[] data = msg.getBytes();

            DatagramPacket pacote = new DatagramPacket(data, data.length, grupo, porta);
            socket.send(pacote);
        }
    }
}
