package com.example.reggie.common;

/**
 * 业务异常。
 *
 * Service 层发现业务规则不满足时直接抛出，例如：账号不存在、密码错误、账号已禁用。
 * 不需要在业务代码里写 try-catch，由 GlobalExceptionHandler 统一捕获并转成 Result 返回。
 *
 * 【本次改造】新增 code 字段：
 *   以前异常只能带一句话，全局处理器一律返回 code=0；
 *   现在异常可以指明自己属于哪类错误，处理器按 code 原样返回，
 *   于是密码错误会返回 4001、用户名为空会返回 400，前端可以直接按 code 判断。
 *   只传 message 的老写法（new BusinessException("xx")）默认按参数错误 400 处理，之前的代码不用改。
 */
public class BusinessException extends RuntimeException {

    /** 业务状态码，取自 ResultCode */
    private final int code;

    /** 老写法：只带提示语，默认按 400 参数错误处理 */
    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.PARAM_ERROR.getCode();
    }

    /** 带枚举：使用枚举自带的码和提示语 */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.code = resultCode.getCode();
    }

    /** 带枚举 + 自定义提示语：码用枚举的，话按具体场景说 */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public int getCode() {
        return code;
    }
}
