package com.example.reggie.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 【本次改造新增】统一响应结果类。
 *
 * 字段沿用原来 R 的三件套，前端不用改字段名：
 *   code  状态码，取自 ResultCode（200 成功 / 400 参数错 / 4001 登录失败 / 500 服务器异常）
 *   msg   提示信息，失败时直接给用户看
 *   data  业务数据，登录成功时放员工 id
 *
 * 用法：
 *   return Result.success(emp.getId());                       // 200
 *   throw new BusinessException(ResultCode.LOGIN_FAILED, "密码错误");   // 4001
 *   throw new BusinessException(ResultCode.PARAM_ERROR, "请输入账号");  // 400
 *
 * 说明：只把登录接口改成返回 Result，其它接口仍用原来的 R，
 * 两边状态码取值已统一（R 内部也改用 ResultCode），所以不会出现两套码打架。
 */
@Data
public class Result<T> implements Serializable {

    /** 状态码，见 ResultCode */
    private Integer code;

    /** 提示信息 */
    private String msg;

    /** 业务数据 */
    private T data;

    public Result() {
    }

    public Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /** 成功，不带数据 */
    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), null);
    }

    /** 成功，携带业务数据 -> code 200 */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), data);
    }

    /** 成功，自定义提示语并携带数据 */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), msg, data);
    }

    /** 失败，使用枚举里的默认提示语 */
    public static <T> Result<T> error(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMsg(), null);
    }

    /** 失败，替换提示语（登录失败时用这个给具体原因：账号不存在 / 密码错误 / 账号已禁用） */
    public static <T> Result<T> error(ResultCode resultCode, String msg) {
        return new Result<>(resultCode.getCode(), msg, null);
    }

    /** 失败，完全自定义状态码和提示语 */
    public static <T> Result<T> error(Integer code, String msg) {
        return new Result<>(code, msg, null);
    }

    /** 判断是否成功，便于内部调用 */
    public boolean isSuccess() {
        return ResultCode.SUCCESS.getCode() == this.code;
    }
}
