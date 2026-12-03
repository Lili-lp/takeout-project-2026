package com.example.reggie.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理。
 *
 * 统一把后端异常翻译成 R 对象返回给前端：
 *   1. BusinessException        业务规则不满足（密码错、账号禁用等）
 *   2. DuplicateKeyException    数据库唯一索引冲突（如账号名重复）
 *   3. Exception                兜底，其他未预料到的异常
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常：直接把消息返回给前端 */
    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusiness(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return R.error(e.getMessage());
    }

    /** 唯一索引冲突：如用户名重复注册 */
    @ExceptionHandler(DuplicateKeyException.class)
    public R<Void> handleDuplicate(DuplicateKeyException e) {
        log.warn("唯一约束冲突: {}", e.getMessage());
        return R.error("该账号已存在，请更换");
    }

    /** 兜底：其他未预料到的异常 */
    @ExceptionHandler(Exception.class)
    public R<Void> handleOther(Exception e) {
        log.error("系统异常", e);
        return R.error("服务器开小差了：" + e.getMessage());
    }
}
