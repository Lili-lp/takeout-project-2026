package com.example.reggie.common;

/**
 * 【本次改造】统一响应状态码枚举。
 *
 * 改造前：返回码只有 1（成功）和 0（失败），前端只能靠 msg 猜是哪类错误。
 * 改造后：用明确的数字码区分结果，登录接口按下面三条验收：
 *   1. 账号密码正确        -> 200
 *   2. 密码错误（登录失败） -> 4001
 *   3. 用户名为空（参数错） -> 400
 *
 * 另外补充了 500 作为兜底，对应 GlobalExceptionHandler 里没预料到的异常，
 * 这样前端拿到任何响应都能按 code 判断，不用再解析 HTTP 状态码。
 */
public enum ResultCode {

    /** 成功 */
    SUCCESS(200, "操作成功"),

    /** 参数校验不通过，如用户名为空 */
    PARAM_ERROR(400, "参数错误"),

    /** 登录失败，如密码错误、账号不存在、账号被禁用 */
    LOGIN_FAILED(4001, "用户名或密码错误"),

    /** 服务器内部异常，兜底使用 */
    SERVER_ERROR(500, "服务器内部错误");

    /** 响应码 */
    private final int code;

    /** 默认提示语 */
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
