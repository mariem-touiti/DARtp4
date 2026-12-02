package clientEtape2;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

// Étape 2 : le client envoie des messages au serveur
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

            System.out.println("Tapez vos messages (quit pour quitter) :");

            while (true) {
                String texte = clavier.nextLine();

                if (texte.equalsIgnoreCase("quit")) {
                    break;
                }

                // Message préfixé par le nom d'utilisateur
                String message = "[" + nom + "] : " + texte;
                byte[] donnees = message.getBytes(StandardCharsets.UTF_8);

                // Envoi du datagramme au serveur
                DatagramPacket paquet = new DatagramPacket(donnees, donnees.length, adresseServeur);
                socket.send(paquet);
            }

            socket.close();
            clavier.close();
            System.out.println("Client arrêté.");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}