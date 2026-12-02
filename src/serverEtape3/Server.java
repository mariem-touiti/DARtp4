package serverEtape3;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// Étape 3 : chat bidirectionnel avec diffusion à plusieurs clients
public class Server {

    public static void main(String[] args) {
        // Liste des adresses des clients qui ont envoyé un message
        List<SocketAddress> clients = new ArrayList<>();

        try {
            DatagramSocket socket = new DatagramSocket(new InetSocketAddress(1234));
            System.out.println("Serveur de chat UDP démarré sur le port 1234");
            System.out.println("En attente des messages...");

            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket paquet = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquet);

                String message = new String(paquet.getData(), 0, paquet.getLength(),
                        StandardCharsets.UTF_8);
                SocketAddress expediteur = paquet.getSocketAddress();

                System.out.println("Message reçu de " + expediteur + " -> " + message);

                // Enregistrer l'expéditeur s'il n'est pas déjà dans la liste
                if (!clients.contains(expediteur)) {
                    clients.add(expediteur);
                    System.out.println("Nouveau client enregistré : " + expediteur
                            + " (total : " + clients.size() + " clients)");
                }

                // Diffuser le message à tous les autres clients
                byte[] donnees = message.getBytes(StandardCharsets.UTF_8);
                for (SocketAddress client : clients) {
                    if (!client.equals(expediteur)) {
                        DatagramPacket envoi = new DatagramPacket(donnees, donnees.length, client);
                        socket.send(envoi);
                    }
                }

                // Si le client quitte le chat, on le retire de la liste
                if (message.endsWith("a quitté le chat ***")) {
                    clients.remove(expediteur);
                    System.out.println("Client retiré : " + expediteur
                            + " (total : " + clients.size() + " clients)");
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}