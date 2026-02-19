package tamarilt.transactionservice.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import tamarilt.transactionservice.dto.response.TransactionResponseDto;
import tamarilt.transactionservice.entity.Transaction;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    TransactionResponseDto toResponseDto(Transaction transaction);

    List<TransactionResponseDto> toResponseDtoList(List<Transaction> transactions);
}
