# TP4 – Sockets en mode non-connecté UDP : Service de chat C/S



## Objectif

Développer une application de **chat** entre un serveur et un ou plusieurs clients en utilisant les sockets **UDP** (mode non-connecté) en Java :
- échanger des **datagrammes** (`DatagramPacket`) avec `DatagramSocket` ;
- envoyer et recevoir des messages de chat de manière **asynchrone**, en temps quasi réel.

## Structure du projet

```
src
 ├── serverEtape2/Server.java   // Étape 2 : serveur qui reçoit et affiche
 ├── clientEtape2/Client.java   // Étape 2 : client qui envoie
 ├── serverEtape3/Server.java   // Étape 3 : serveur qui diffuse à tous les clients
 └── clientEtape3/Client.java   // Étape 3 : client qui envoie et reçoit (threads)
```

## Rappel : UDP vs TCP

| TCP (TP1 à TP3) | UDP (TP4) |
|---|---|
| Mode connecté : `ServerSocket`, `accept()` | Mode non-connecté : pas de connexion |
| Flux (`InputStream` / `OutputStream`) | Datagrammes (`DatagramPacket`) |
| Le serveur connaît le client grâce à la socket | L'adresse de l'expéditeur est dans chaque paquet |

## Étape 2 : Chat unidirectionnel (un seul client)

### Serveur
- Écoute sur le port `1234` avec `InetSocketAddress`.
- Reçoit chaque datagramme avec `receive()` et affiche l'**adresse IP**, le **port** de l'expéditeur et le **message**.

```java
DatagramSocket socket = new DatagramSocket(new InetSocketAddress(1234));
DatagramPacket paquet = new DatagramPacket(buffer, buffer.length);
socket.receive(paquet);
```

### Client
- Demande un **nom d'utilisateur**.
- Lit les messages au clavier et les envoie au serveur, **préfixés par le nom** : `[Ali] : Bonjour`.
- `quit` arrête le client.

```java
byte[] donnees = ("[" + nom + "] : " + texte).getBytes(StandardCharsets.UTF_8);
socket.send(new DatagramPacket(donnees, donnees.length, adresseServeur));
```

### Exécution
1. Lancer `serverEtape2.Server`.
2. Lancer `clientEtape2.Client`, entrer un nom puis des messages.

![Étape 2 - Serveur](captures/etape2_serveur.png)

![Étape 2 - Client](captures/etape2_client.png)

Le serveur reçoit chaque message du client et affiche l'adresse IP et le port de l'expéditeur.

## Étape 3 : Chat bidirectionnel et diffusion à plusieurs clients

### Serveur
- Garde une **liste des adresses** (`SocketAddress`) des clients qui ont envoyé un message.
- À chaque message reçu :
  1. il enregistre l'adresse de l'expéditeur si elle n'est pas déjà dans la liste ;
  2. il **transmet le message à tous les autres clients**, sauf l'expéditeur.
- Quand un client quitte le chat, son adresse est retirée de la liste.

```java
if (!clients.contains(expediteur)) {
    clients.add(expediteur);
}
for (SocketAddress client : clients) {
    if (!client.equals(expediteur)) {
        socket.send(new DatagramPacket(donnees, donnees.length, client));
    }
}
```

### Client
Le client utilise **deux threads** pour envoyer et recevoir en même temps :
- **thread de réception** : attend les messages du serveur avec `receive()` et les affiche en temps réel ;
- **thread principal** : lit les messages au clavier et les envoie.

Dès le démarrage, le client envoie `*** Nom a rejoint le chat ***` pour s'enregistrer auprès du serveur.

### Exécution
1. Lancer `serverEtape3.Server`.
2. Lancer **plusieurs instances** de `clientEtape3.Client`.

> Dans IntelliJ : `Run` → `Edit Configurations…` → configuration du client → `Modify options` → cocher **Allow multiple instances**.


Le message envoyé par un client est diffusé en temps réel à tous les autres clients, mais pas à l'expéditeur.

### Test en réseau local
Dans `Client.java`, remplacer `"localhost"` par l'adresse IP de la machine serveur :

```java
InetAddress ipServeur = InetAddress.getByName("10.175.127.246");
```

## Synthèse

Avec UDP, il n'y a pas de connexion entre le client et le serveur : les messages sont envoyés sous forme de **datagrammes** indépendants, et l'adresse de l'expéditeur se trouve dans chaque `DatagramPacket`.
À l'étape 2, le serveur reçoit simplement les messages et affiche l'adresse de l'expéditeur.
À l'étape 3, le serveur **simule la connexion** en gardant la liste des adresses des clients, et il **diffuse** chaque message à tous les autres clients. Côté client, l'utilisation de **deux threads** (envoi et réception) permet de recevoir les messages en temps réel pendant que l'utilisateur écrit.
Un seul serveur UDP suffit pour gérer plusieurs clients, sans créer un thread par client comme en TCP.
