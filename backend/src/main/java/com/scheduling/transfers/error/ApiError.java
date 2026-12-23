package com.scheduling.transfers.error;

import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

public class ApiError {

    // O front decide o que fazer pelo código, que é estável. A mensagem é só para exibir e pode mudar
    @Schema(example = "INVALID_FIELDS")
    private final String code;

    @Schema(example = "Verifique os campos informados.")
    private final String message;

    // Escrevendo o exemplo aqui pois o Swagger não tem como saber as chaves de um Map, e mostraria nomes
    // inventados. Por exemplo, "additionalProp1"
    @Schema(
            description = "Mensagem de cada campo inválido. Vem vazio quando o erro não é de um campo específico",
            example = "{\"sourceAccount\": \"A conta de origem deve ter 10 dígitos\"}")
    private final Map<String, String> fields;

    public ApiError(String code, String message) {
        this(code, message, Map.of());
    }

    public ApiError(String code, String message, Map<String, String> fields) {
        this.code = code;
        this.message = message;
        this.fields = fields;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getFields() {
        return fields;
    }
}
