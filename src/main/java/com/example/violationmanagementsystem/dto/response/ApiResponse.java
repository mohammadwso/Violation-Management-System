package com.example.violationmanagementsystem.dto.response;

import com.example.violationmanagementsystem.enums.ResponseStatusCode;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.Serializable;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> implements Serializable {

    private Integer status;
    private String statusMessage;
    private T data;
    private MessageResponse message;

    // NO DATA RETURN
    public static <T> ResponseEntity<ApiResponse<T>> successMessage(MessageResponse message) {
        return getResponse(ResponseStatusCode.SUCCESS, null, HttpStatus.OK, message);
    }

    //DATA ONLY
    public static <T> ResponseEntity<ApiResponse<T>> successData(T data) {
        return getResponse(ResponseStatusCode.SUCCESS, data, HttpStatus.OK, null);
    }

    public static <T> ResponseEntity<ApiResponse<T>> successDataAndStatus(T data, HttpStatus status) {
        return getResponse(ResponseStatusCode.SUCCESS, data, status, null);
    }

    public static <T> ResponseEntity<ApiResponse<T>> successDataAndMessage(T data, MessageResponse message) {
        return getResponse(ResponseStatusCode.SUCCESS, data, HttpStatus.OK, message);
    }

    public static <T> ResponseEntity<ApiResponse<T>> successDataAndStatusAndMessage(T data, HttpStatus status, MessageResponse message) {
        return getResponse(ResponseStatusCode.SUCCESS, data, status, message);
    }

    private static <T> ResponseEntity<ApiResponse<T>> getResponse(
            ResponseStatusCode statusCode,
            T data,

            HttpStatus httpStatus,
            MessageResponse message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setStatus(statusCode.getId());
        response.setStatusMessage(statusCode.getMessage());
        response.setData(data);
        response.setMessage(message);

        return new ResponseEntity<>(response, httpStatus);
    }
}
