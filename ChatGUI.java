import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ChatGUI - Swing-based graphical user interface for the chat application
 * Provides message display, input field, and connection management
 */
public class ChatGUI extends JFrame {
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JButton connectButton;
    private JLabel statusLabel;
    private ChatClient client;
    private String username;
    
    // Colors
    private static final Color PRIMARY_COLOR = new Color(37, 99, 235);
    private static final Color BACKGROUND_COLOR = new Color(249, 250, 251);
    private static final Color CHAT_BACKGROUND = Color.WHITE;
    
    public ChatGUI() {
        setupUI();
        showLoginDialog();
    }
    
    /**
     * Setup the main user interface
     */
    private void setupUI() {
        setTitle("Chat Application");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(CHAT_BACKGROUND);
        chatArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(scrollPane, BorderLayout.CENTER);
        
        // Input panel
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.SOUTH);
        
        // Window listener for cleanup
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (client != null) {
                    client.disconnect();
                }
            }
        });
        
        setLocationRelativeTo(null); // Center on screen
    }
    
    /**
     * Create header panel with status
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("💬 Chat Room");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        
        statusLabel = new JLabel("Not Connected");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(200, 220, 255));
        
        connectButton = new JButton("Connect");
        connectButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        connectButton.setFocusPainted(false);
        connectButton.setBackground(Color.WHITE);
        connectButton.setForeground(PRIMARY_COLOR);
        connectButton.addActionListener(e -> reconnect());
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(connectButton, BorderLayout.EAST);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(statusLabel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Create input panel with message field and send button
     */
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));
        panel.setBackground(BACKGROUND_COLOR);
        
        messageField = new JTextField();
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        messageField.addActionListener(new SendMessageListener());
        
        sendButton = new JButton("Send");
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendButton.setBackground(PRIMARY_COLOR);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        sendButton.addActionListener(new SendMessageListener());
        sendButton.setEnabled(false);
        
        panel.add(messageField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Show login dialog to get username and server details
     */
    private void showLoginDialog() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField usernameField = new JTextField("User" + (int)(Math.random() * 1000));
        JTextField serverField = new JTextField("localhost");
        JTextField portField = new JTextField("8888");
        
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Server:"));
        panel.add(serverField);
        panel.add(new JLabel("Port:"));
        panel.add(portField);
        
        int result = JOptionPane.showConfirmDialog(
            this, 
            panel, 
            "Connect to Chat Server", 
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (result == JOptionPane.OK_OPTION) {
            username = usernameField.getText().trim();
            if (username.isEmpty()) {
                username = "Anonymous";
            }
            
            String server = serverField.getText().trim();
            int port;
            
            try {
                port = Integer.parseInt(portField.getText().trim());
            } catch (NumberFormatException e) {
                port = 8888;
            }
            
            connectToServer(server, port, username);
        } else {
            System.exit(0);
        }
    }
    
    /**
     * Connect to the chat server
     */
    private void connectToServer(String server, int port, String username) {
        client = new ChatClient(server, port);
        client.setGUI(this);
        
        if (client.connect(username)) {
            statusLabel.setText("Connected as: " + username);
            connectButton.setText("Disconnect");
            sendButton.setEnabled(true);
            messageField.setEnabled(true);
            messageField.requestFocus();
            displaySystemMessage("Connected to server successfully!");
        } else {
            statusLabel.setText("Connection Failed");
            sendButton.setEnabled(false);
        }
    }
    
    /**
     * Reconnect to server
     */
    private void reconnect() {
        if (client != null && client.isConnected()) {
            client.disconnect();
            statusLabel.setText("Disconnected");
            connectButton.setText("Connect");
            sendButton.setEnabled(false);
            displaySystemMessage("Disconnected from server");
        } else {
            showLoginDialog();
        }
    }
    
    /**
     * Display received message in chat area
     */
    public void displayMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
            chatArea.append("[" + timestamp + "] " + message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
    
    /**
     * Display system message
     */
    private void displaySystemMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append("*** " + message + " ***\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
    
    /**
     * Show error dialog
     */
    public void showError(String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                this, 
                message, 
                "Error", 
                JOptionPane.ERROR_MESSAGE
            );
        });
    }
    
    /**
     * Listener for send button and Enter key
     */
    private class SendMessageListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String message = messageField.getText().trim();
            
            if (!message.isEmpty() && client != null && client.isConnected()) {
                client.sendMessage(message);
                displayMessage("You: " + message);
                messageField.setText("");
                messageField.requestFocus();
            }
        }
    }
    
    /**
     * Main method to launch the application
     */
    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            ChatGUI gui = new ChatGUI();
            gui.setVisible(true);
        });
    }
}
