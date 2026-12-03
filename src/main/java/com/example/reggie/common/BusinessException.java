package com.example.reggie.common;

/**
 * 业务异常。
 *
 * Service 层发现业务规则不满足时直接抛出，例如：账号不存在、密码错误、账号已禁用。
 * 不需要在业务代码里写 try-catch，由 GlobalExceptionHandler 统一捕获并转成 R.error(msg)。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
