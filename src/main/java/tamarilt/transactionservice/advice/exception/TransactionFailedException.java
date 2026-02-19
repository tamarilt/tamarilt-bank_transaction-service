package tamarilt.transactionservice.advice.exception;

/**
 * Исключение для случаев, когда транзакция завершилась ошибкой
 */
public class TransactionFailedException extends RuntimeException {
    public TransactionFailedException(String message) {
        super(message);
    }
}
