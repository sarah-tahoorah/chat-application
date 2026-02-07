import java.io.*;
import java.net.*;
import java.util.*;

/**
 * ChatServer - Handles multiple client connections and broadcasts messages
 * Run this first before starting any clients
 */
public class ChatServer {
    private static final int PORT = 8888;
    private static Set<ClientHandler> clientHandlers = Collections.synchronizedSet(new HashSet<>());
    
    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("Chat Server Starting...");
        System.out.println("Port: " + PORT);
        System.out.println("=================================");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server is running and waiting for clients...\n");
            
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socket);
                clientHandlers.add(clientHandler);
                Thread thread = new Thread(clientHandler);
                thread.start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Broadcast message to all connected clients except the sender
     */
    public static void broadcast(String message, ClientHandler sender) {
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }
    
    /**
     * Broadcast message to all clients including sender
     */
    public static void broadcastAll(String message) {
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                client.sendMessage(message);
            }
        }
    }
    
    /**
     * Remove disconnected client
     */
    public static void removeClient(ClientHandler client) {
        clientHandlers.remove(client);
        System.out.println("Active clients: " + clientHandlers.size());
    }
}

/**
 * ClientHandler - Handles individual client communication in a separate thread
 */
class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }
    
    @Override
    public void run() {
        try {
            // Setup input/output streams
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            
            // Get username from client
            username = in.readLine();
            
            if (username == null || username.trim().isEmpty()) {
                username = "Anonymous";
            }
            
            System.out.println("✓ " + username + " connected from " + socket.getInetAddress());
            
            // Notify all clients about new user
            ChatServer.broadcastAll(">> " + username + " joined the chat");
            
            // Listen for messages from this client
            String message;
            while ((message = in.readLine()) != null) {
                if (message.trim().isEmpty()) {
                    continue;
                }
                
                System.out.println("[" + username + "]: " + message);
                
                // Broadcast to all other clients
                ChatServer.broadcast(username + ": " + message, this);
            }
            
        } catch (IOException e) {
            System.out.println("✗ " + username + " disconnected unexpectedly");
        } finally {
            cleanup();
        }
    }
    
    /**
     * Send message to this client
     */
    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }
    
    /**
     * Cleanup resources when client disconnects
     */
    private void cleanup() {
        try {
            if (username != null) {
                System.out.println("✗ " + username + " left the chat");
                ChatServer.broadcastAll(">> " + username + " left the chat");
            }
            ChatServer.removeClient(this);
            
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
