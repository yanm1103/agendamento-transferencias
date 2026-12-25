package com.scheduling.transfers.error;

import java.util.Map;
import java.util.TreeMap;

import com.scheduling.transfers.fee.NoApplicableFeeException;
import com.scheduling.transfers.transfer.FeeChangedException;
import com.scheduling.transfers.transfer.IdempotencyKeyReusedException;
import com.scheduling.transfers.transfer.SameAccountException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidFields(MethodArgumentNotValidException exception) {
        Map<String, String> fields = new TreeMap<>();
        exception.getFieldErrors().forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return reject("INVALID_FIELDS", "Verifique os campos informados.", fields);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleUnreadableBody() {
        return reject("INVALID_BODY", "Não foi possível ler os dados enviados. Verifique o formato dos campos.");
    }

    // A chave de idempotência é o único parâmetro convertido fora do corpo da requisição
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidIdempotencyKey() {
        return reject("INVALID_IDEMPOTENCY_KEY", "O cabeçalho Idempotency-Key deve ser um UUID.");
    }

    @ExceptionHandler(IdempotencyKeyReusedException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiError handleIdempotencyKeyReused() {
        return reject("IDEMPOTENCY_KEY_REUSED", "Esta chave já foi usada em outra transferência.");
    }

    @ExceptionHandler(FeeChangedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleFeeChanged() {
        return reject("FEE_CHANGED", "A taxa mudou desde a simulação. Simule novamente antes de confirmar.");
    }

    @ExceptionHandler(NoApplicableFeeException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiError handleNoApplicableFee() {
        return reject("NO_APPLICABLE_FEE",
                "Não há taxa aplicável para a data informada, por isso a transferência não é permitida.");
    }

    @ExceptionHandler(SameAccountException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ApiError handleSameAccount() {
        return reject("SAME_ACCOUNT", "A conta de destino deve ser diferente da conta de origem.");
    }

    private static ApiError reject(String code, String message) {
        return reject(code, message, Map.of());
    }

    // Registrando só os nomes dos campos pois os valores podem conter dados do cliente. Usando INFO invés de ERROR pois
    // uma recusa é a regra funcionando, e não uma falha do sistema
    private static ApiError reject(String code, String message, Map<String, String> fields) {
        log.info("Request rejected: code={} fields={}", code, fields.keySet());
        return new ApiError(code, message, fields);
    }
}
