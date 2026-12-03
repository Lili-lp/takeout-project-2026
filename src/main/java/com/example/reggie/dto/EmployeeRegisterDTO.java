package com.example.reggie.dto;

import lombok.Data;

/**
 * 员工注册请求参数。
 *
 * 比 Employee 多一个 code 字段（手机号验证码），
 * 这样前端提交注册时可以把账号信息和验证码放在同一个 JSON 里。
 */
@Data
public class EmployeeRegisterDTO {

    /** 登录账号 */
    private String username;

    /** 姓名 */
    private String name;

    /** 手机号（接收注册验证码） */
    private String phone;

    /** 明文密码（后端按统一强度策略校验后再 MD5 入库） */
    private String password;

    /** 手机号验证码 */
    private String code;
}
