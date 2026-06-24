package server;

import game.Gesture;
import game.Player;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler extends Player implements Runnable {
    private Socket socket;
    private Server server;
    private PrintWriter out;
    private BufferedReader in;
    private String login;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
    }

    public String getLogin() {
        return login;
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            sendMessage("Podaj login do konta:");
            String inputLogin = in.readLine();
            sendMessage("Podaj haslo do konta:");
            String inputPassword = in.readLine();

            if (!server.getDatabase().authenticate(inputLogin, inputPassword)) {
                socket.close();
                return;
            }

            this.login = inputLogin;
            sendMessage("Zalogowano pomyslnie graczu.");

            String line;
            while ((line = in.readLine()) != null) {
                if (isDuelling()) {
                    if (line.equals("p") || line.equals("r") || line.equals("s")) {
                        makeGesture(Gesture.fromString(line));
                    }
                } else {
                    server.challengeToDuel(this, line);
                }
            }
        } catch (IOException ignored) {
        } finally {
            server.removeClient(this);
        }
    }
}