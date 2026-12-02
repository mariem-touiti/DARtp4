package serverEtape2;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

// Étape 2 : chat unidirectionnel (le serveur reçoit et affiche seulement)
public class Server {

    public static void main(String[] args) {
        try {
            // Liaison du serveur sur le port 1234 avec InetSocketAddress
            DatagramSocket socket = new DatagramSocket(new InetSocketAddress(1234));
            System.out.println("Serveur UDP démarré sur le port 1234");
            System.out.println("En attente des messages...");

            byte[] buffer = new byte[1024];

            while (true) {
                // Réception d'un datagramme
                DatagramPacket paquet = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquet);

                String message = new String(paquet.getData(), 0, paquet.getLength(),
                        StandardCharsets.UTF_8);

                // Affichage de l'adresse (IP et port) de l'expéditeur et du message
                System.out.println("Message reçu de " + paquet.getAddress().getHostAddress()
                        + ":" + paquet.getPort() + " -> " + message);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}