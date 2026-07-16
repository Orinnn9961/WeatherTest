package com.example.consoledemo.exception;

/**
 * API 调用异常 — 外部接口调用失败
 */
public class ApiCallException extends RuntimeException {

    public ApiCallException(String message) {
        super(message);
    }

    public ApiCallException(String message, Throwable cause) {
        super(message, cause);
    }
}
