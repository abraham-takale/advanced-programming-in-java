import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ChatClient {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";

        try (Socket socket = new Socket(host, 5000);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in))) {

            // Thread 2: receive messages from the server
            Thread listener = new Thread(() -> {
                try {
                    String message;
                    while ((message = in.readLine()) != null) {
                        System.out.println(message);
                    }
                } catch (IOException e) {
                    System.out.println("Connection error: " + e.getMessage());
                }
                System.out.println("Disconnected from server.");
                System.exit(0);
            });
            listener.start();

            // Main thread: send what the user types
            String text;
            while ((text = keyboard.readLine()) != null) {
                out.println(text);
                if (text.equalsIgnoreCase("/quit")) break;
            }
            socket.shutdownOutput();
            listener.join(); // wait for the last messages

        } catch (IOException | InterruptedException e) {
            System.out.println("Cannot connect: " + e.getMessage());
        }
    }
}
