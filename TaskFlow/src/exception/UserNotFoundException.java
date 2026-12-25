package exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String username) {
        super("کاربر با نام '" + username + "' یافت نشد");
    }
    
    public UserNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}