package com.example.library.common;

/**
 * 业务异常：用于向页面传递可直接展示的提示信息。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
