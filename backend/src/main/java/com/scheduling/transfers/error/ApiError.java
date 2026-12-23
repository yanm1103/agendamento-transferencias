package com.scheduling.transfers.error;

import java.util.Map;

public class ApiError {

    // O front decide o que fazer pelo código, que é estável. A mensagem é só para exibir e pode mudar
    private final String code;
    private final String message;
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
