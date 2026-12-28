package com.campustext.service;

/** 业务规则不满足时抛出，Servlet 捕获后转成页面提示，不打印堆栈。 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
