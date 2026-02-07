import java.io.*;
import java.net.*;


public class ChatClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private ChatGUI gui;
    private String serverAddress;
    private int port;
    private boolean connected = false;
    
    public ChatClient(String serverAddress, int port) {
        this.serverAddress = serverAddress;
        this.port = port;
    }
    
  
    public boolean connect(String username) {
        try {
            socket = new Socket(serverAddress, port);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            
   
            out.println(username);
            
            connected = true;
            
           
            Thread listenerThread = new Thread(new IncomingMessagesHandler());
            listenerThread.setDaemon(true);
            listenerThread.start();
            
            return true;
            
        } catch (IOException e) {
            if (gui != null) {
                gui.showError("Connection Failed: " + e.getMessage());
            }
            return false;
        }
    }
    

    public void sendMessage(String message) {
        if (out != null && connected) {
            out.println(message);
        }
    }
    

    public void disconnect() {
        try {
            connected = false;
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    

    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }
    

    public void setGUI(ChatGUI gui) {
        this.gui = gui;
    }

    private class IncomingMessagesHandler implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while (connected && (message = in.readLine()) != null) {
                    // Update GUI with received message
                    if (gui != null) {
                        final String msg = message;
                        gui.displayMessage(msg);
                    }
                }
            } catch (IOException e) {
                if (connected) {
                    if (gui != null) {
                        gui.showError("Connection lost to server");
                    }
                    connected = false;
                }
            }
        }
    }
}
