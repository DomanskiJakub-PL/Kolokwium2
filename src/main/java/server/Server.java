package server;

import game.Duel;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    private List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private Database database = new Database();

    public void listen() {
        try (ServerSocket serverSocket = new ServerSocket(8081)) { // Zmieniony port na 8081
            System.out.println("Serwer uruchomiony. Oczekuje na graczy na porcie 8081...");
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket, this);
                clients.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace(); // Jeśli port jest zajęty, tym razem zobaczymy błąd!
        }
    }

    public void removeClient(ClientHandler handler) {
        clients.remove(handler);
    }

    public Database getDatabase() {
        return database;
    }

    public void challengeToDuel(ClientHandler challenger, String challengeeLogin) {
        if (challenger.getLogin().equals(challengeeLogin)) {
            challenger.sendMessage("Nie mozesz wyzwac samego siebie.");
            return;
        }
        if (challenger.isDuelling()) {
            challenger.sendMessage("Juz bierzesz udzial w pojedynku.");
            return;
        }

        ClientHandler challengee = null;
        for (ClientHandler c : clients) {
            if (c.getLogin().equals(challengeeLogin)) {
                challengee = c;
                break;
            }
        }

        if (challengee == null) {
            challenger.sendMessage("Gracz o podanym loginie nie zostal znaleziony.");
            return;
        }
        if (challengee.isDuelling()) {
            challenger.sendMessage("Gracz juz bierze udzial w pojedynku.");
            return;
        }

        startDuel(challenger, challengee);
    }

    private void startDuel(ClientHandler challenger, ClientHandler challengee) {
        Duel duel = new Duel(challenger, challengee);
        challenger.sendMessage("Rozpoczal sie pojedynek z " + challengee.getLogin());
        challengee.sendMessage("Rozpoczal sie pojedynek z " + challenger.getLogin());

        duel.setOnEnd(() -> {
            Duel.Result result = duel.evaluate();
            if (result == null) {
                challenger.sendMessage("Remis ojoj");
                challengee.sendMessage("Remis słaby jesteś.");
            } else {
                ClientHandler winner = (ClientHandler) result.winner();
                ClientHandler loser = (ClientHandler) result.loser();
                winner.sendMessage("Wygrales za jaką cenę?");
                loser.sendMessage("Przegrales oj niestety");
                database.updateLeaderboard(winner.getLogin(), loser.getLogin());
            }
            displayLeaderboard();
        });
    }

    private void displayLeaderboard() {
        System.out.println("--- Ranking ---");
        Map<String, Integer> leaderboard = database.getLeaderboard();
        for (Map.Entry<String, Integer> entry : leaderboard.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }

    public static void main(String[] args) {
        new Server().listen();
    }
}