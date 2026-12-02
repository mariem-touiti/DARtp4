package clientEtape3;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

// Étape 3 : le client envoie ET reçoit les messages en temps réel
public class Client {

    public static void main(String[] args) {
        try {
            // "localhost" en local, ou l'adresse IP du serveur en réseau
            InetAddress ipServeur = InetAddress.getByName("localhost");
            InetSocketAddress adresseServeur = new InetSocketAddress(ipServeur, 1234);

            DatagramSocket socket = new DatagramSocket();
            Scanner clavier = new Scanner(System.in);

            System.out.print("Nom d'utilisateur : ");
            String nom = clavier.nextLine().trim();

            // Thread de réception : affiche les messages des autres clients
            Thread reception = new Thread(() -> {
                byte[] buffer = new byte[1024];
                try {
                    while (true) {
                        DatagramPacket paquet = new DatagramPacket(buffer, buffer.length);
                        socket.receive(paquet);
                        String message = new String(paquet.getData(), 0, paquet.getLength(),
                                StandardCharsets.UTF_8);
                        System.out.println(message);
                    }
                } catch (IOException e) {
                    // la socket est fermée : fin du thread
                }
            });
            reception.setDaemon(true);
            reception.start();

            // Premier message pour s'enregistrer auprès du serveur
            envoyer(socket, adresseServeur, "*** " + nom + " a rejoint le chat ***");

            System.out.println("Tapez vos messages (quit pour quitter) :");

            // Thread principal : envoi des messages
            while (true) {
                String texte = clavier.nextLine();

                if (texte.equalsIgnoreCase("quit")) {
                    envoyer(socket, adresseServeur, "*** " + nom + " a quitté le chat ***");
                    break;
                }

                envoyer(socket, adresseServeur, "[" + nom + "] : " + texte);
            }

            socket.close();
            clavier.close();
            System.out.println("Client arrêté.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Envoi d'un message au serveur sous forme de datagramme
    private static void envoyer(DatagramSocket socket, InetSocketAddress serveur, String message)
            throws IOException {
        byte[] donnees = message.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(donnees, donnees.length, serveur));
    }
}