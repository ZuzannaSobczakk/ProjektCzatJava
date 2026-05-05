import java.io.PrintWriter;
import java.time.LocalDateTime;

/**
 * Klasa reprezentująca podstawowego użytkownika systemu.
 */
public class User implements Comparable<User> {
    protected String login;
    protected String password;
    protected boolean isOnline;
    protected LocalDateTime loginTime;
    protected PrintWriter out;

    public User(String l, String p) {
        if (l == null || p == null || l.isBlank() || p.isBlank()) {
            throw new IllegalArgumentException("Użytkownik musi mieć login i hasło.");
        }
        this.login = l;
        this.password = p;
        this.isOnline = false;
    }

    public void markAsOnline() {
        this.isOnline = true;
        this.loginTime = LocalDateTime.now();
    }

    public void markAsOffline() {
        this.isOnline = false;
        this.loginTime = null;
    }

    public String getLogin() { return login; }
    public String getPassword() { return password; }
    public boolean isOnline() { return isOnline; }
    public void setOut(PrintWriter out) { this.out = out; }
    public PrintWriter getOut() { return out; }

    @Override
    public int compareTo(User other) {
        return this.login.compareTo(other.login);
    }
}