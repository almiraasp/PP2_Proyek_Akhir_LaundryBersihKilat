package laundry.util.exception;

public class BusinessRuleException extends AppException {
    public BusinessRuleException(String message) { super(message); }
    public BusinessRuleException(String message, Throwable cause) { super(message, cause); }
}
