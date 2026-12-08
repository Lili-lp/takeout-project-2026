package com.example.reggie.common;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 通用返回结果，除登录接口外的其它接口仍返回该对象。
 *
 * 前端只按 code 判断：
 *   code = 200  成功（本次改造前是 1）
 *   code = 400  业务失败，msg 里放给用户看的原因（本次改造前是 0）
 *
 * 【本次改造】只把 code 取值改成和 ResultCode 一致，字段结构、方法签名一行没动：
 *   改造前成功是 1、失败是 0，跟新加的 Result（200/400/4001）是两套码，前端得记两份；
 *   统一成 200/400 之后，登录走 Result、其它接口走 R，前端只看 code 是否等于 200 就行。
 *
 * 字段含义：
 *   code  状态码
 *   msg   提示信息（失败时返回原因，成功时可空）
 *   data  返回给前端的数据（登录成功返回员工 id 等）
 *   map   预留的扩展字段（如前端需要额外键值对时使用）
 */
@Data
public class R<T> implements Serializable {

    private Integer code;

    private String msg;

    private T data;

    private Map<String, Object> map = new HashMap<>();

    /** 成功并携带数据 */
    public static <T> R<T> success(T data) {
        R<T> r = new R<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.data = data;
        return r;
    }

    /** 失败，返回原因 */
    public static <T> R<T> error(String msg) {
        R<T> r = new R<>();
        r.code = ResultCode.PARAM_ERROR.getCode();
        r.msg = msg;
        return r;
    }

    /** 追加扩展字段 */
    public R<T> add(String key, Object value) {
        this.map.put(key, value);
        return this;
    }
}
