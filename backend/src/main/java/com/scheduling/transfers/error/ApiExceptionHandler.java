package com.scheduling.transfers.error;

import java.util.Map;
import java.util.TreeMap;

import com.scheduling.transfers.fee.NoApplicableFeeException;
import com.scheduling.transfers.transfer.FeeChangedException;
import com.scheduling.transfers.transfer.IdempotencyKeyReusedException;
import com.scheduling.transfers.transfer.SameAccountException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidFields(MethodArgumentNotValidException exception) {
        Map<String, String> fields = new TreeMap<>();
        exception.getFieldErrors().forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return new ApiError("INVALID_FIELDS", "Verifique os campos informados.", fields);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleUnreadableBody() {
        return new ApiError("INVALID_BODY", "Não foi possível ler os dados enviados. Verifique o formato dos campos.");
    }

    // A chave de idempotência é o único parâmetro convertido fora do corpo da requisição
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidIdempotencyKey() {
        return new ApiError("INVALID_IDEMPOTENCY_KEY", "O cabeçalho Idempotency-Key deve ser um UUID.");
    }

    @ExceptionHandler(IdempotencyKeyReusedException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiError handleIdempotencyKeyReused() {
        return new ApiError("IDEMPOTENCY_KEY_REUSED", "Esta chave já foi usada em outra transferência.");
    }

    @ExceptionHandler(FeeChangedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleFeeChanged() {
        return new ApiError("FEE_CHANGED", "A taxa mudou desde a simulação. Simule novamente antes de confirmar.");
    }

    @ExceptionHandler(NoApplicableFeeException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiError handleNoApplicableFee() {
        return new ApiError("NO_APPLICABLE_FEE",
                "Não há taxa aplicável para a data informada, por isso a transferência não é permitida.");
    }

    @ExceptionHandler(SameAccountException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiError handleSameAccount() {
        return new ApiError("SAME_ACCOUNT", "A conta de destino deve ser diferente da conta de origem.");
    }
}
