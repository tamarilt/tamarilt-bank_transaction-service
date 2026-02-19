package tamarilt.transactionservice.dto.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO с историей транзакций (с пагинацией)")
public class TransactionHistoryResponseDto {

    @Schema(description = "Список транзакций")
    private List<TransactionResponseDto> transactions;

    @Schema(description = "Общее количество страниц", example = "5")
    private int totalPages;

    @Schema(description = "Общее количество элементов", example = "48")
    private long totalElements;
}
