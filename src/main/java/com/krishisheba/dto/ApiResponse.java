package com.krishisheba.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Standardized API response wrapper for all REST endpoints.
 * 
 * @param <T> The type of data being returned
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    @JsonIgnore
    private boolean success;
    private String message;
    private T data;
    private String error;
    private LocalDateTime timestamp;
    private String path;

    // Constructors
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ApiResponse(boolean success, String message) {
        this();
        this.success = success;
        this.message = message;
    }

    public ApiResponse(boolean success, String message, T data) {
        this(success, message);
        this.data = data;
    }

    public ApiResponse(boolean success, String message, T data, String error) {
        this(success, message, data);
        this.error = error;
    }

    // Static factory methods for success responses
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Success", data);
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null);
    }

    // Static factory methods for error responses
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, message);
    }

    public static <T> ApiResponse<T> error(String message, String error) {
        return new ApiResponse<>(false, message, null, error);
    }

    public static <T> ApiResponse<T> error(String message, T data, String error) {
        return new ApiResponse<>(false, message, data, error);
    }

    // Static factory methods for validation errors
    public static <T> ApiResponse<T> validationError(String message) {
        return new ApiResponse<>(false, "Validation failed: " + message, null, message);
    }

    public static <T> ApiResponse<T> validationError(String message, T data) {
        return new ApiResponse<>(false, "Validation failed: " + message, data, message);
    }

    // Static factory methods for not found responses
    public static <T> ApiResponse<T> notFound(String resource) {
        return new ApiResponse<>(false, resource + " not found", null, "Resource not found");
    }

    // Static factory methods for unauthorized responses
    public static <T> ApiResponse<T> unauthorized() {
        return new ApiResponse<>(false, "Unauthorized access", null, "Authentication required");
    }

    public static <T> ApiResponse<T> unauthorized(String message) {
        return new ApiResponse<>(false, message, null, "Unauthorized");
    }

    // Static factory methods for forbidden responses
    public static <T> ApiResponse<T> forbidden() {
        return new ApiResponse<>(false, "Access forbidden", null, "Insufficient permissions");
    }

    public static <T> ApiResponse<T> forbidden(String message) {
        return new ApiResponse<>(false, message, null, "Forbidden");
    }

    // Static factory methods for conflict responses
    public static <T> ApiResponse<T> conflict(String message) {
        return new ApiResponse<>(false, message, null, "Conflict");
    }

    // Static factory methods for internal server error responses
    public static <T> ApiResponse<T> internalError() {
        return new ApiResponse<>(false, "Internal server error", null, "An unexpected error occurred");
    }

    public static <T> ApiResponse<T> internalError(String message) {
        return new ApiResponse<>(false, "Internal server error: " + message, null, message);
    }

    // Builder pattern support
    public ApiResponse<T> withPath(String path) {
        this.path = path;
        return this;
    }

    public ApiResponse<T> withTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    // Getters and Setters
    @JsonIgnore
    public boolean isSuccess() {
        return success;
    }

    @JsonProperty("status")
    public String getStatus() {
        return success ? "success" : "error";
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String toString() {
        return "ApiResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", error='" + error + '\'' +
                ", timestamp=" + timestamp +
                ", path='" + path + '\'' +
                '}';
    }
}

