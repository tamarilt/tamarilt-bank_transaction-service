package tamarilt.transactionservice.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import tamarilt.transactionservice.advice.dto.ErrorResponseDto;
import tamarilt.transactionservice.dto.request.CreateTransferRequestDto;
import tamarilt.transactionservice.dto.response.TransactionHistoryResponseDto;
import tamarilt.transactionservice.dto.response.TransactionResponseDto;

public interface TransactionController {

    @Operation(summary = "Создать перевод", description = "Перевод средств между двумя банковскими счетами")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Перевод успешно выполнен",
            content = @Content(schema = @Schema(implementation = TransactionResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалидные данные запроса или перевод на тот же счёт",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Ошибка выполнения перевода",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        )
    })
    ResponseEntity<TransactionResponseDto> transfer(CreateTransferRequestDto request);

    @Operation(summary = "Получить транзакцию по ID", description = "Получение полной информации о транзакции по её идентификатору")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Информация о транзакции",
            content = @Content(schema = @Schema(implementation = TransactionResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Транзакция не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        )
    })
    ResponseEntity<TransactionResponseDto> getTransactionById(UUID id);

    @Operation(summary = "Получить историю транзакций счёта", description = "Получение истории всех транзакций для указанного счёта с пагинацией")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "История транзакций счёта",
            content = @Content(schema = @Schema(implementation = TransactionHistoryResponseDto.class))
        )
    })
    ResponseEntity<TransactionHistoryResponseDto> getTransactionsByAccountId(UUID accountId, int page, int size);
}
