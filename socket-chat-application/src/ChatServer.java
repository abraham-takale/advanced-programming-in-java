import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    private static final int PORT = 5000;
    // Connected users: name -> output stream
    private static final ConcurrentHashMap<String, PrintWriter> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);
            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(() -> handleClient(socket)).start(); // one thread per client
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {
        String name = null;
        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            out.println("Enter your name:");
            while (true) {
                String input = in.readLine();
                if (input == null) return;
                input = input.trim();
                if (!input.isEmpty() && clients.putIfAbsent(input, out) == null) {
                    name = input;
                    break;
                }
                out.println("Name is empty or taken. Try another:");
            }

            out.println("Welcome " + name + "! Type /quit to leave.");
            broadcast("*** " + name + " joined the chat ***");

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("/quit")) break;
                broadcast(name + ": " + message);
            }
        } catch (IOException e) {
            System.out.println("Connection lost: " + (name != null ? name : "unknown user"));
        } finally {
            // Runs on normal exit and on unexpected disconnection
            if (name != null) {
                clients.remove(name);
                broadcast("*** " + name + " left the chat ***");
            }
        }
    }

    private static void broadcast(String message) {
        System.out.println(message);
        for (PrintWriter client : clients.values()) {
            client.println(message);
        }
    }
}