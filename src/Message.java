import java.time.LocalDateTime;

/**
 * Klasa reprezentująca wiadomość czatu.
 */
public class Message {
    private User sender;             // Nadawca wiadomości[cite: 1]
    private String content;          // Treść wiadomości[cite: 1]
    private LocalDateTime timestamp; // Data i czas wysłania[cite: 1]

    public Message(User sender, String content) {
        this.sender = sender;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Wypisuje sformatowaną wiadomość do konsoli serwera.
     */
    public void printMessage() {
        System.out.println(sender.getLogin() + ": " + content);
    }
}