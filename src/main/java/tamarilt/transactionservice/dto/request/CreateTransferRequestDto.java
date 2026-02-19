package tamarilt.transactionservice.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateTransferRequestDto {

    @NotNull(message = "ID счёта отправителя не может быть пустым")
    private UUID fromAccountId;

    @NotNull(message = "ID счёта получателя не может быть пустым")
    private UUID toAccountId;

    @NotNull(message = "Сумма не может быть пустой")
    @Positive(message = "Сумма должна быть положительной")
    private BigDecimal amount;

    private String description;
}
