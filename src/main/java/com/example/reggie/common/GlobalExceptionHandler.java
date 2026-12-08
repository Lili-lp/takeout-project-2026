package com.example.reggie.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理。
 *
 * 统一把后端异常翻译成统一响应对象返回给前端：
 *   1. BusinessException        业务规则不满足，按异常自带的 code 返回
 *                               （密码错误 -> 4001，用户名为空 -> 400）
 *   2. DuplicateKeyException    数据库唯一索引冲突（如账号名重复），按 400 参数错误返回
 *   3. Exception                兜底，其他未预料到的异常返回 500
 *
 * 【本次改造】返回值由 R 换成 Result：
 *   以前不管什么异常都返回 code=0，前端分不清"参数没填"还是"密码错了"；
 *   现在直接把 BusinessException 里的 code 透出去，前端只看 code 就能区分。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常：按异常自带的 code 和提示语返回。
     * 密码错误 -> 4001，用户名为空 / 参数问题 -> 400。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /** 唯一索引冲突：如用户名重复注册，属于参数问题，返回 400 */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicate(DuplicateKeyException e) {
        log.warn("唯一约束冲突: {}", e.getMessage());
        return Result.error(ResultCode.PARAM_ERROR, "该账号已存在，请更换");
    }

    /** 兜底：其他未预料到的异常，返回 500，避免把堆栈直接抛给前端 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        log.error("系统异常", e);
        return Result.error(ResultCode.SERVER_ERROR);
    }
}
