import java.net.ServerSocket;
import java.net.Socket;

/**
 * Główna klasa serwera zarządzająca połączeniami TCP.
 */
public class ChatServer {
    private int port = 12345;
    private ServerSocket serverSocket;
    private UserService userService;
    private ChatService chatService;

    public ChatServer() {
        this.userService = new UserService();
        this.chatService = new ChatService(userService);
    }

    public void start() throws Exception {
        serverSocket = new ServerSocket(port);
        System.out.println("Serwer nasłuchuje na porcie " + port);

        while (true) {
            Socket socket = serverSocket.accept();
            ClientHandler handler = new ClientHandler(socket, this, userService, chatService);
            handler.start();
        }
    }
}