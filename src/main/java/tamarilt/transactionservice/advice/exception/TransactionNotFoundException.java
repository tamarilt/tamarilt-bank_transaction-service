package tamarilt.transactionservice.advice.exception;

/**
 * Исключение для случаев, когда транзакция не найдена в системе
 */
public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(String message) {
        super(message);
    }
}
