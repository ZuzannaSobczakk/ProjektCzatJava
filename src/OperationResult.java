/**
 * Klasa reprezentująca rezultat operacji wykonanej przez serwer.
 */
public class OperationResult {
    private boolean success;      // Czy operacja się powiodła
    private String message;      // Komunikat zwrotny dla użytkownika
    private String commandType;  // Kod wykonanego polecenia (np. ALL, MSG)

    public OperationResult(boolean success, String message, String commandType) {
        this.success = success;
        this.message = message;
        this.commandType = commandType;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getCommandType() { return commandType; }
}