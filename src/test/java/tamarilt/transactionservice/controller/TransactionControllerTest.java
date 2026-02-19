package tamarilt.transactionservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import tamarilt.transactionservice.advice.exception.SameAccountTransferException;
import tamarilt.transactionservice.advice.exception.TransactionFailedException;
import tamarilt.transactionservice.advice.exception.TransactionNotFoundException;
import tamarilt.transactionservice.controller.Impl.TransactionControllerImpl;
import tamarilt.transactionservice.dto.request.CreateTransferRequestDto;
import tamarilt.transactionservice.dto.response.TransactionHistoryResponseDto;
import tamarilt.transactionservice.dto.response.TransactionResponseDto;
import tamarilt.transactionservice.enums.Currency;
import tamarilt.transactionservice.enums.TransactionStatus;
import tamarilt.transactionservice.service.TransactionService;

@WebMvcTest(TransactionController.class)
@Import(TransactionControllerImpl.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    private ObjectMapper objectMapper = new ObjectMapper();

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
    public void testTransferSuccess() throws Exception {
        CreateTransferRequestDto request = new CreateTransferRequestDto(fromAccountId, toAccountId, new BigDecimal("1000.00"), "Тестовый перевод");

        TransactionResponseDto mockResponse = TransactionResponseDto.builder()
            .id(transactionId)
            .fromAccountId(fromAccountId)
            .toAccountId(toAccountId)
            .amount(new BigDecimal("1000.00"))
            .currency(Currency.RUB)
            .status(TransactionStatus.COMPLETED)
            .description("Тестовый перевод")
            .createdAt(LocalDateTime.now())
            .completedAt(LocalDateTime.now())
            .build();

        when(transactionService.transfer(any(CreateTransferRequestDto.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.fromAccountId").value(fromAccountId.toString()))
        .andExpect(jsonPath("$.toAccountId").value(toAccountId.toString()))
        .andExpect(jsonPath("$.amount").value(1000.00))
        .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    public void testTransferBadRequestMissingFromAccountId() throws Exception {
        String json = "{\"toAccountId\": \"" + toAccountId + "\", \"amount\": 1000.00}";

        mockMvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testTransferBadRequestMissingToAccountId() throws Exception {
        String json = "{\"fromAccountId\": \"" + fromAccountId + "\", \"amount\": 1000.00}";

        mockMvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testTransferBadRequestMissingAmount() throws Exception {
        String json = "{\"fromAccountId\": \"" + fromAccountId + "\", \"toAccountId\": \"" + toAccountId + "\"}";

        mockMvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testTransferBadRequestNegativeAmount() throws Exception {
        String json = "{\"fromAccountId\": \"" + fromAccountId + "\", \"toAccountId\": \"" + toAccountId + "\", \"amount\": -100}";

        mockMvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testTransferBadRequestInvalidJson() throws Exception {
        mockMvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testTransferSameAccount() throws Exception {
        CreateTransferRequestDto request = new CreateTransferRequestDto(fromAccountId, fromAccountId, new BigDecimal("1000.00"), "Тест");

        when(transactionService.transfer(any(CreateTransferRequestDto.class)))
            .thenThrow(new SameAccountTransferException("Нельзя выполнить перевод на тот же счёт"));

        mockMvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Нельзя выполнить перевод на тот же счёт"));
    }

    @Test
    public void testTransferFailed() throws Exception {
        CreateTransferRequestDto request = new CreateTransferRequestDto(fromAccountId, toAccountId, new BigDecimal("1000.00"), "Тест");

        when(transactionService.transfer(any(CreateTransferRequestDto.class)))
            .thenThrow(new TransactionFailedException("Ошибка при выполнении перевода"));

        mockMvc.perform(post("/api/v1/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.message").value("Ошибка при выполнении перевода"));
    }

    @Test
    public void testGetTransactionByIdSuccess() throws Exception {
        TransactionResponseDto mockResponse = TransactionResponseDto.builder()
            .id(transactionId)
            .fromAccountId(fromAccountId)
            .toAccountId(toAccountId)
            .amount(new BigDecimal("1000.00"))
            .currency(Currency.RUB)
            .status(TransactionStatus.COMPLETED)
            .build();

        when(transactionService.getTransactionById(transactionId)).thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1/transactions/" + transactionId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(transactionId.toString()))
        .andExpect(jsonPath("$.amount").value(1000.00))
        .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    public void testGetTransactionByIdNotFound() throws Exception {
        when(transactionService.getTransactionById(nonExistentId)).thenThrow(new TransactionNotFoundException("Транзакция не найдена"));

        mockMvc.perform(get("/api/v1/transactions/" + nonExistentId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Транзакция не найдена"));
    }

    @Test
    public void testGetTransactionsByAccountIdSuccess() throws Exception {
        TransactionResponseDto tx1 = TransactionResponseDto.builder()
            .id(transactionId)
            .fromAccountId(fromAccountId)
            .toAccountId(toAccountId)
            .amount(new BigDecimal("1000.00"))
            .currency(Currency.RUB)
            .status(TransactionStatus.COMPLETED)
            .build();
        TransactionResponseDto tx2 = TransactionResponseDto.builder()
            .id(UUID.randomUUID())
            .fromAccountId(toAccountId)
            .toAccountId(fromAccountId)
            .amount(new BigDecimal("500.00"))
            .currency(Currency.RUB)
            .status(TransactionStatus.COMPLETED)
            .build();

        TransactionHistoryResponseDto mockResponse = TransactionHistoryResponseDto.builder()
            .transactions(List.of(tx1, tx2))
            .totalPages(1)
            .totalElements(2)
            .build();

        when(transactionService.getTransactionsByAccountId(eq(fromAccountId), eq(0), eq(20))).thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1/transactions/account/" + fromAccountId)
                .param("page", "0")
                .param("size", "20"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.transactions.length()").value(2))
        .andExpect(jsonPath("$.totalPages").value(1))
        .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    public void testGetTransactionsByAccountIdEmpty() throws Exception {
        TransactionHistoryResponseDto mockResponse = TransactionHistoryResponseDto.builder()
            .transactions(List.of())
            .totalPages(0)
            .totalElements(0)
            .build();

        when(transactionService.getTransactionsByAccountId(eq(nonExistentId), eq(0), eq(20))).thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1/transactions/account/" + nonExistentId)
                .param("page", "0")
                .param("size", "20"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.transactions.length()").value(0))
        .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    public void testGetTransactionsByAccountIdDefaultPagination() throws Exception {
        TransactionHistoryResponseDto mockResponse = TransactionHistoryResponseDto.builder()
            .transactions(List.of())
            .totalPages(0)
            .totalElements(0)
            .build();

        when(transactionService.getTransactionsByAccountId(eq(fromAccountId), eq(0), eq(20))).thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1/transactions/account/" + fromAccountId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.transactions").isArray());
    }
}
