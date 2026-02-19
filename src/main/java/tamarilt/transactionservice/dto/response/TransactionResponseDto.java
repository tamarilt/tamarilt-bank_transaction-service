package tamarilt.transactionservice.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tamarilt.transactionservice.enums.Currency;
import tamarilt.transactionservice.enums.TransactionStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO с полной информацией о транзакции")
public class TransactionResponseDto {

    @Schema(description = "Уникальный идентификатор транзакции", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "ID счёта отправителя", example = "123e4567-e89b-12d3-a456-426614174001")
    private UUID fromAccountId;

    @Schema(description = "ID счёта получателя", example = "123e4567-e89b-12d3-a456-426614174002")
    private UUID toAccountId;

    @Schema(description = "Сумма перевода", example = "1000.00")
    private BigDecimal amount;

    @Schema(description = "Валюта перевода", example = "RUB")
    private Currency currency;

    @Schema(description = "Статус транзакции", example = "COMPLETED")
    private TransactionStatus status;

    @Schema(description = "Описание перевода", example = "Оплата за услуги")
    private String description;

    @Schema(description = "Сообщение об ошибке", example = "null")
    private String errorMessage;

    @Schema(description = "Дата и время создания транзакции", example = "2026-02-15T12:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Дата и время завершения транзакции", example = "2026-02-15T12:30:01")
    private LocalDateTime completedAt;
}
