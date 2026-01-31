package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

public class ErrorResponse {
    @SerializedName("message")
    private String message;

    @SerializedName("errors")
    private Map<String, List<String>> errors;

    public String getMessage() {
        return message;
    }

    public Map<String, List<String>> getErrors() {
        return errors;
    }

    public String getFirstError() {
        if (errors != null && !errors.isEmpty()) {
            for (Map.Entry<String, List<String>> entry : errors.entrySet()) {
                if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                    return entry.getValue().get(0);
                }
            }
        }
        return message;
    }
}
