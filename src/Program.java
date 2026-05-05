/**
 * Klasa startowa projektu.
 */
public class Program {
  public static void main(String[] args) {
    ChatServer chatServer = new ChatServer();
    try {
      chatServer.start();
    } catch (Exception ex) {
      System.out.println("Błąd krytyczny: " + ex.getMessage());
    }
  }
}