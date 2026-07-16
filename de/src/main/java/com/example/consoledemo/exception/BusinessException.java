package com.example.consoledemo.exception;

/**
 * 业务异常 — 用户输入错误等预期内异常
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
