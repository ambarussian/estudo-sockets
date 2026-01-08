import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;

public class ChatReceiver {
    public static void main(String[] args) throws IOException {

        int porta = 5000;
        InetAddress grupo = InetAddress.getByName("230.0.0.1");

        MulticastSocket socket = new MulticastSocket(porta);
        socket.joinGroup(grupo);

        System.out.println("Escutando mensagens do grupo...");

        byte[] buf = new byte[1024];

        while (true) {
            DatagramPacket pacote = new DatagramPacket(buf, buf.length);
            socket.receive(pacote);

            String msg = new String(pacote.getData(), 0, pacote.getLength());
            System.out.println(">> " + msg);
        }
    }
}
