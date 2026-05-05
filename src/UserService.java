import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Klasa zarządzająca użytkownikami, ich stanem online oraz logowaniem zdarzeń. //[cite: 1]
 */
public class UserService {
    private HashMap<String, User> users = new HashMap<>(); // Baza wszystkich zarejestrowanych użytkowników //[cite: 1]
    private ArrayList<User> loggedUsers = new ArrayList<>(); // Lista aktualnie zalogowanych osób //[cite: 1]
    private Set<String> bannedLogins = new HashSet<>(); // Zbiór loginów zablokowanych w bieżącej sesji //[cite: 1]

    public UserService() {
        loadUsersFromFile();
    }

    /**
     * Wczytuje użytkowników z pliku resources/users/users.txt //[cite: 1]
     */
    private void loadUsersFromFile() {
        try {
            File file = new File("resources/users/users.txt"); //[cite: 1]
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(" ");
                if (parts.length >= 3) {
                    // Jeśli trzecia kolumna to "admin", twórz obiekt AdminUser //[cite: 1]
                    if (parts[2].equalsIgnoreCase("admin")) {
                        users.put(parts[0], new AdminUser(parts[0], parts[1])); //[cite: 1]
                    } else {
                        users.put(parts[0], new User(parts[0], parts[1])); //[cite: 1]
                    }
                }
            }
            scanner.close();
            System.out.println("System: Pomyslnie wczytano baze uzytkownikow."); //[cite: 1]
        } catch (Exception e) {
            System.out.println("Blad: Nie mozna wczytac pliku users.txt: " + e.getMessage()); //[cite: 1]
        }
    }

    /**
     * Loguje użytkownika, sprawdzając hasło i ewentualne bany //[cite: 1]
     */
    public synchronized User loginUser(String login, String password) {
        if (bannedLogins.contains(login)) return null; // Odmowa, jeśli użytkownik jest zbanowany //[cite: 1]

        User user = users.get(login);
        if (user != null && user.getPassword().equals(password)) {
            if (!loggedUsers.contains(user)) {
                user.markAsOnline(); //[cite: 1]
                loggedUsers.add(user);
                logEvent("LOGIN: " + login); // Zapis do resources/log.txt //[cite: 1]
                return user;
            }
        }
        return null;
    }

    /**
     * Wylogowuje użytkownika i rejestruje zdarzenie //[cite: 1]
     */
    public synchronized void logoutUser(User user) {
        if (user != null && loggedUsers.contains(user)) {
            logEvent("LOGOUT: " + user.getLogin()); //[cite: 1]
            user.markAsOffline(); //[cite: 1]
            loggedUsers.remove(user);
        }
    }

    /**
     * Dodaje użytkownika do listy zbanowanych //[cite: 1]
     */
    public void banUser(String login) {
        bannedLogins.add(login); //[cite: 1]
        logEvent("BAN: " + login); //[cite: 1]
    }

    /**
     * Zapisuje historię zdarzeń do pliku resources/log.txt //[cite: 1]
     */
    private void logEvent(String message) {
        try (PrintWriter logOut = new PrintWriter(new FileWriter("resources/log.txt", true))) { //[cite: 1]
            logOut.println(LocalDateTime.now() + " | " + message); //[cite: 1]
        } catch (IOException e) {
            System.err.println("Blad zapisu logu: " + e.getMessage()); //[cite: 1]
        }
    }

    public ArrayList<User> getLoggedUsers() {
        return loggedUsers; //[cite: 1]
    }

    /**
     * Zwraca listę zalogowanych. Jeśli jest tylko jedna osoba, wyświetla spersonalizowany komunikat //[cite: 1]
     */
    public String getOnlineUsersString(User currentUser) {
        if (loggedUsers.size() <= 1) {
            return "Jestes obecnie jedyna osoba online (" + currentUser.getLogin() + ")."; //[cite: 1]
        }

        StringBuilder sb = new StringBuilder("Uzytkownicy online: "); //[cite: 1]
        for (User u : loggedUsers) {
            sb.append(u.getLogin()).append(" "); //[cite: 1]
        }
        return sb.toString().trim();
    }
}