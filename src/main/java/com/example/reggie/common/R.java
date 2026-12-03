package com.example.reggie.common;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 通用返回结果，所有接口统一返回该对象。
 *
 * 前端只按 code 判断：
 *   code = 1  成功
 *   code = 0  业务失败，msg 里放给用户看的原因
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
        r.code = 1;
        r.data = data;
        return r;
    }

    /** 失败，返回原因 */
    public static <T> R<T> error(String msg) {
        R<T> r = new R<>();
        r.code = 0;
        r.msg = msg;
        return r;
    }

    /** 追加扩展字段 */
    public R<T> add(String key, Object value) {
        this.map.put(key, value);
        return this;
    }
}
