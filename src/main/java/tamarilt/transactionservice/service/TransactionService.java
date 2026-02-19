package tamarilt.transactionservice.service;

import java.util.UUID;

import lombok.NonNull;
import tamarilt.transactionservice.advice.exception.SameAccountTransferException;
import tamarilt.transactionservice.advice.exception.TransactionFailedException;
import tamarilt.transactionservice.advice.exception.TransactionNotFoundException;
import tamarilt.transactionservice.dto.request.CreateTransferRequestDto;
import tamarilt.transactionservice.dto.response.TransactionHistoryResponseDto;
import tamarilt.transactionservice.dto.response.TransactionResponseDto;

public interface TransactionService {

    /**
     * Выполняет перевод средств между счетами
     *
     * @param request DTO с данными для перевода (fromAccountId, toAccountId, amount, description)
     * @return DTO с полной информацией о транзакции
     * @throws SameAccountTransferException если счёт отправителя совпадает со счётом получателя
     * @throws TransactionFailedException если транзакция завершилась ошибкой
     */
    TransactionResponseDto transfer(CreateTransferRequestDto request);

    /**
     * Получает информацию о транзакции по её ID
     *
     * @param id идентификатор транзакции
     * @return DTO с полной информацией о транзакции
     * @throws TransactionNotFoundException если транзакция с указанным ID не найдена
     */
    TransactionResponseDto getTransactionById(@NonNull UUID id);

    /**
     * Получает историю транзакций по счёту с пагинацией
     *
     * @param accountId идентификатор счёта
     * @param page номер страницы (с 0)
     * @param size размер страницы
     * @return DTO с историей транзакций и информацией о пагинации
     */
    TransactionHistoryResponseDto getTransactionsByAccountId(@NonNull UUID accountId, int page, int size);
}
