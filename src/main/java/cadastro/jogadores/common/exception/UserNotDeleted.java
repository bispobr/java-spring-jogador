package cadastro.jogadores.common.exception;

public class UserNotDeleted extends RuntimeException {
    public UserNotDeleted(String message) {
        super(message);
    }
}
