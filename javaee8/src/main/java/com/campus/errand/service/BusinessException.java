package com.campus.errand.service;

/** 业务规则不满足时抛出，由 Servlet 转成页面提示。 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
