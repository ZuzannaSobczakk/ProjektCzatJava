/**
 * Klasa dostarczająca warstwę logiki komunikacji między użytkownikami //[cite: 1]
 */
public class ChatService {
    private UserService userService;

    public ChatService(UserService userService) {
        this.userService = userService; //[cite: 1]
    }

    /**
     * Przetwarza tekst otrzymany od klienta na konkretne operacje serwera //[cite: 1]
     */
    public OperationResult processCommand(User sender, String input) {
        // Użycie trim() rozwiązuje problem spacji na końcu komend w Telnecie //[cite: 1]
        String cleanInput = input.trim();

        // Komenda wysłania wiadomości do wszystkich //[cite: 1]
        if (cleanInput.startsWith("/all ")) {
            return broadcast(sender, cleanInput.substring(5));
        }
        // Komenda wiadomości prywatnej //[cite: 1]
        else if (cleanInput.startsWith("/msg ")) {
            String[] parts = cleanInput.split(" ", 3);
            if (parts.length == 3) return sendPrivate(sender, parts[1], parts[2]);
        }
        // Komenda listy użytkowników z poprawioną logiką "tylko ja" //[cite: 1]
        else if (cleanInput.equals("/userlist")) {
            return new OperationResult(true, userService.getOnlineUsersString(sender), "USERLIST"); //[cite: 1]
        }
        // Komenda rozłączenia //[cite: 1]
        else if (cleanInput.equals("/quit")) {
            return new OperationResult(true, "Rozlaczanie... Do widzenia!", "QUIT"); //[cite: 1]
        }

        // Komendy dostępne wyłącznie dla obiektów klasy AdminUser //[cite: 1]
        if (sender instanceof AdminUser) { //[cite: 1]
            if (cleanInput.startsWith("/kickout ")) {
                return handleKick(cleanInput.substring(9));
            } else if (cleanInput.startsWith("/ban ")) {
                String target = cleanInput.substring(5);
                userService.banUser(target); // Dodanie do listy banów //[cite: 1]
                handleKick(target); // Natychmiastowe wyrzucenie po zbanowaniu //[cite: 1]
                return new OperationResult(true, "Uzytkownik " + target + " zostal zablokowany i wyrzucony.", "BAN"); //[cite: 1]
            }
        }

        return new OperationResult(false, "Nieznana komenda lub brak uprawnień administratora.", "UNKNOWN"); //[cite: 1]
    }

    private OperationResult broadcast(User sender, String message) {
        for (User u : userService.getLoggedUsers()) {
            if (u.getOut() != null) {
                u.getOut().println("\n[ALL] " + sender.getLogin() + ": " + message); //[cite: 1]
            }
        }
        return new OperationResult(true, "Wiadomosc wysłana do wszystkich.", "ALL"); //[cite: 1]
    }

    private OperationResult sendPrivate(User sender, String recipient, String message) {
        for (User u : userService.getLoggedUsers()) {
            if (u.getLogin().equals(recipient)) {
                u.getOut().println("\n[PV] " + sender.getLogin() + ": " + message); //[cite: 1]
                return new OperationResult(true, "Prywatna wiadomosc wysłana do " + recipient, "MSG");
            }
        }
        return new OperationResult(false, "Uzytkownik " + recipient + " jest offline lub nie istnieje.", "MSG"); //[cite: 1]
    }

    /**
     * Wymusza wylogowanie wybranego użytkownika //[cite: 1]
     */
    private OperationResult handleKick(String login) {
        for (User u : userService.getLoggedUsers()) {
            if (u.getLogin().equals(login)) {
                u.getOut().println("\n[!] Zostales wyrzucony z serwera przez administratora."); //[cite: 1]
                userService.logoutUser(u); //[cite: 1]
                return new OperationResult(true, "Uzytkownik " + login + " zostal wyrzucony.", "KICKOUT"); //[cite: 1]
            }
        }
        return new OperationResult(false, "Nie mozna wyrzucic: Uzytkownik " + login + " nie jest online.", "KICKOUT"); //[cite: 1]
    }
}