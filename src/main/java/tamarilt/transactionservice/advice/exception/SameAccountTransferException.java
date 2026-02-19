package tamarilt.transactionservice.advice.exception;

/**
 * Исключение для случаев, когда перевод выполняется на тот же счёт
 */
public class SameAccountTransferException extends RuntimeException {
    public SameAccountTransferException(String message) {
        super(message);
    }
}
