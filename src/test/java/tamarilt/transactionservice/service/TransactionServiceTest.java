package tamarilt.transactionservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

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
import tamarilt.transactionservice.service.Impl.TransactionServiceImpl;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionMapper transactionMapper;

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private EventProducer eventProducer;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private UUID transactionId;
    private UUID fromAccountId;
    private UUID toAccountId;
    private UUID nonExistentId;

    @BeforeEach
    void setUp() {
        transactionId = UUID.randomUUID();
        fromAccountId = UUID.randomUUID();
        toAccountId = UUID.randomUUID();
        nonExistentId = UUID.randomUUID();
    }

    @Test
    void testTransferSuccess() {
        CreateTransferRequestDto request = new CreateTransferRequestDto(fromAccountId, toAccountId, new BigDecimal("1000.00"), "Тестовый перевод");

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setFromAccountId(fromAccountId);
        transaction.setToAccountId(toAccountId);
        transaction.setAmount(new BigDecimal("1000.00"));
        transaction.setCurrency(Currency.RUB);
        transaction.setStatus(TransactionStatus.PENDING);

        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(restTemplate.postForEntity(anyString(), any(), eq(String.class)))
            .thenReturn(ResponseEntity.ok("OK"));
        when(transactionMapper.toResponseDto(any(Transaction.class))).thenReturn(new TransactionResponseDto());

        TransactionResponseDto response = transactionService.transfer(request);

        assertNotNull(response);
        verify(transactionRepository, atLeast(1)).save(any(Transaction.class));
    }

    @Test
    void testTransferSameAccount() {
        CreateTransferRequestDto request = new CreateTransferRequestDto(fromAccountId, fromAccountId, new BigDecimal("1000.00"), "Тест");

        assertThrows(SameAccountTransferException.class, () -> transactionService.transfer(request));
    }

    @Test
    void testTransferFailedDebit() {
        CreateTransferRequestDto request = new CreateTransferRequestDto(fromAccountId, toAccountId, new BigDecimal("1000.00"), "Тест");

        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setStatus(TransactionStatus.PENDING);

        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(restTemplate.postForEntity(anyString(), any(), eq(String.class)))
            .thenThrow(new RuntimeException("Недостаточно средств"));

        assertThrows(TransactionFailedException.class, () -> transactionService.transfer(request));
    }

    @Test
    void testGetTransactionByIdSuccess() {
        Transaction transaction = new Transaction();
        transaction.setId(transactionId);

        when(transactionRepository.findById(transactionId)).thenReturn(Optional.of(transaction));
        when(transactionMapper.toResponseDto(transaction)).thenReturn(new TransactionResponseDto());

        TransactionResponseDto response = transactionService.getTransactionById(transactionId);

        assertNotNull(response);
    }

    @Test
    void testGetTransactionByIdNotFound() {
        when(transactionRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> transactionService.getTransactionById(nonExistentId));
    }

    @Test
    void testGetTransactionsByAccountIdSuccess() {
        Transaction transaction1 = new Transaction();
        transaction1.setId(transactionId);
        Transaction transaction2 = new Transaction();
        transaction2.setId(UUID.randomUUID());
        List<Transaction> transactions = List.of(transaction1, transaction2);
        Page<Transaction> page = new PageImpl<>(transactions);

        when(transactionRepository.findByFromAccountIdOrToAccountId(eq(fromAccountId), eq(fromAccountId), any(Pageable.class)))
            .thenReturn(page);
        when(transactionMapper.toResponseDtoList(transactions))
            .thenReturn(List.of(new TransactionResponseDto(), new TransactionResponseDto()));

        TransactionHistoryResponseDto response = transactionService.getTransactionsByAccountId(fromAccountId, 0, 20);

        assertNotNull(response);
        assertEquals(2, response.getTransactions().size());
        assertEquals(1, response.getTotalPages());
        assertEquals(2, response.getTotalElements());
    }

    @Test
    void testGetTransactionsByAccountIdEmpty() {
        Page<Transaction> emptyPage = new PageImpl<>(List.of());

        when(transactionRepository.findByFromAccountIdOrToAccountId(eq(nonExistentId), eq(nonExistentId), any(Pageable.class)))
            .thenReturn(emptyPage);
        when(transactionMapper.toResponseDtoList(List.of()))
            .thenReturn(List.of());

        TransactionHistoryResponseDto response = transactionService.getTransactionsByAccountId(nonExistentId, 0, 20);

        assertNotNull(response);
        assertEquals(0, response.getTransactions().size());
        assertEquals(1, response.getTotalPages());
        assertEquals(0, response.getTotalElements());
    }
}
