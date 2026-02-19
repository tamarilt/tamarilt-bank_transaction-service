package tamarilt.transactionservice.service.Impl;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.transaction.Transactional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import tamarilt.transactionservice.advice.exception.SameAccountTransferException;
import tamarilt.transactionservice.advice.exception.TransactionFailedException;
import tamarilt.transactionservice.advice.exception.TransactionNotFoundException;
import tamarilt.transactionservice.dto.request.CreateTransferRequestDto;
import tamarilt.transactionservice.dto.response.TransactionHistoryResponseDto;
import tamarilt.transactionservice.dto.response.TransactionResponseDto;
import tamarilt.transactionservice.entity.Transaction;
import tamarilt.transactionservice.enums.Currency;
import tamarilt.transactionservice.enums.TransactionStatus;
import tamarilt.transactionservice.mapper.TransactionMapper;
import tamarilt.transactionservice.repository.TransactionRepository;
import tamarilt.transactionservice.service.EventProducer;
import tamarilt.transactionservice.service.TransactionService;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final RestTemplate restTemplate;
    private final EventProducer eventProducer;

    private static final String ACCOUNT_SERVICE_URL = "http://localhost:8082/api/v1/accounts";

    @Override
    @Transactional
    public TransactionResponseDto transfer(CreateTransferRequestDto request) {
        if (request.getFromAccountId().equals(request.getToAccountId())) {
            eventProducer.sendError("TRANSFER_MONEY", Map.of(
                    "error", "Перевод на тот же счёт",
                    "accountId", request.getFromAccountId().toString()
            ));
            throw new SameAccountTransferException("Нельзя выполнить перевод на тот же счёт");
        }

        Transaction transaction = new Transaction();
        transaction.setFromAccountId(request.getFromAccountId());
        transaction.setToAccountId(request.getToAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(Currency.RUB);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setDescription(request.getDescription());

        Transaction savedTransaction = transactionRepository.save(transaction);

        try {
            String debitUrl = ACCOUNT_SERVICE_URL + "/internal/" + request.getFromAccountId() + "/debit";
            restTemplate.postForEntity(debitUrl, new MoneyOperationRequest(request.getAmount()), String.class);

            String creditUrl = ACCOUNT_SERVICE_URL + "/internal/" + request.getToAccountId() + "/credit";
            restTemplate.postForEntity(creditUrl, new MoneyOperationRequest(request.getAmount()), String.class);

            savedTransaction.setStatus(TransactionStatus.COMPLETED);
            savedTransaction.setCompletedAt(LocalDateTime.now());
        } catch (Exception e) {
            savedTransaction.setStatus(TransactionStatus.FAILED);
            savedTransaction.setErrorMessage(e.getMessage());
            savedTransaction.setCompletedAt(LocalDateTime.now());
            transactionRepository.save(savedTransaction);

            eventProducer.sendError("TRANSFER_MONEY", Map.of(
                    "transactionId", savedTransaction.getId().toString(),
                    "fromAccount", request.getFromAccountId().toString(),
                    "toAccount", request.getToAccountId().toString(),
                    "error", e.getMessage()
            ));

            throw new TransactionFailedException("Ошибка при выполнении перевода: " + e.getMessage());
        }

        Transaction completedTransaction = transactionRepository.save(savedTransaction);

        eventProducer.sendSuccess("TRANSFER_MONEY", Map.of(
                "transactionId", completedTransaction.getId().toString(),
                "fromAccount", request.getFromAccountId().toString(),
                "toAccount", request.getToAccountId().toString(),
                "amount", request.getAmount().toString()
        ));

        return transactionMapper.toResponseDto(completedTransaction);
    }

    @Override
    public TransactionResponseDto getTransactionById(@NonNull UUID id) {
        Transaction transaction = transactionRepository.findById(id)
        .orElseThrow(() -> new TransactionNotFoundException("Транзакция не найдена"));

        return transactionMapper.toResponseDto(transaction);
    }

    @Override
    public TransactionHistoryResponseDto getTransactionsByAccountId(@NonNull UUID accountId, int page, int size) {
        Page<Transaction> transactionPage = transactionRepository.findByFromAccountIdOrToAccountId(
            accountId, accountId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));

        return TransactionHistoryResponseDto.builder()
            .transactions(transactionMapper.toResponseDtoList(transactionPage.getContent()))
            .totalPages(transactionPage.getTotalPages())
            .totalElements(transactionPage.getTotalElements())
            .build();
    }

    private record MoneyOperationRequest(java.math.BigDecimal amount) {}
}
