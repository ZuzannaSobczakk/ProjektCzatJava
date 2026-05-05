import java.io.*;
import java.net.Socket;

/**
 * Klasa realizująca obsługę połączonego klienta w osobnym wątku[cite: 1].
 */
public class ClientHandler extends Thread {
    private Socket socket;             // Sieciowe gniazdo komunikacyjne[cite: 1]
    private ChatServer chatServer;
    private UserService userService;
    private ChatService chatService;
    private User user;
    private BufferedReader in;         // Strumień do odbierania danych[cite: 1]
    private PrintWriter out;           // Strumień do wysyłania danych[cite: 1]

    public ClientHandler(Socket socket, ChatServer chatServer, UserService userService, ChatService chatService) {
        this.socket = socket;
        this.chatServer = chatServer;
        this.userService = userService;
        this.chatService = chatService;
    }

    /**
     * Metoda run() realizowana na osobnym wątku[cite: 1].
     */
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("\n*** Witaj w JavaChatServer ***");

            // Proces logowania klienta[cite: 1]
            while (user == null) {
                out.print("login: "); out.flush();
                String login = in.readLine();
                if (login == null) return;

                out.print("haslo: "); out.flush();
                String password = in.readLine();
                if (password == null) return;

                user = userService.loginUser(login, password);

                if (user != null) {
                    user.setOut(out);
                    out.println("\nLogowanie pomyslne!");
                    out.println("Dostępne komendy: /all /msg /userlist /quit");
                } else {
                    out.println("\n[!] Blad logowania lub BAN. Rozlaczanie.");
                    socket.close();
                    return;
                }
            }

            // Główna pętla obsługi komend od klienta[cite: 1]
            out.print("Wpisz komende: "); out.flush();
            String input;
            while (user.isOnline() && (input = in.readLine()) != null) {
                OperationResult res = chatService.processCommand(user, input);

                if (res.getCommandType().equals("QUIT")) break;

                out.println("\n>> " + res.getMessage());
                if (user.isOnline()) {
                    out.print("Wpisz komende: "); out.flush();
                }
            }
        } catch (Exception e) {
            System.out.println("Blad wątku klienta: " + e.getMessage());
        } finally {
            userService.logoutUser(user); // Automatyczne wylogowanie przy rozłączeniu[cite: 1]
            try { socket.close(); } catch (IOException e) {}
        }
    }
}