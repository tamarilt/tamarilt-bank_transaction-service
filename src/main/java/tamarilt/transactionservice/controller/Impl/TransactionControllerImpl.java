package tamarilt.transactionservice.controller.Impl;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tamarilt.transactionservice.controller.TransactionController;
import tamarilt.transactionservice.dto.request.CreateTransferRequestDto;
import tamarilt.transactionservice.dto.response.TransactionHistoryResponseDto;
import tamarilt.transactionservice.dto.response.TransactionResponseDto;
import tamarilt.transactionservice.service.TransactionService;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionControllerImpl implements TransactionController {

    private final TransactionService transactionService;

    @Override
    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponseDto> transfer(@Valid @RequestBody CreateTransferRequestDto request) {
        TransactionResponseDto response = transactionService.transfer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponseDto> getTransactionById(@PathVariable UUID id) {
        TransactionResponseDto response = transactionService.getTransactionById(id);
        return ResponseEntity.ok(response);
    }

    @Override
    @GetMapping("/account/{accountId}")
    public ResponseEntity<TransactionHistoryResponseDto> getTransactionsByAccountId(
            @PathVariable UUID accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        TransactionHistoryResponseDto response = transactionService.getTransactionsByAccountId(accountId, page, size);
        return ResponseEntity.ok(response);
    }
}
