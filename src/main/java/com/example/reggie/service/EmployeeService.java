package com.example.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.reggie.entity.Employee;

public interface EmployeeService extends IService<Employee> {

    /**
     * 员工登录校验：密码统一强度策略 -> 账号存在 -> MD5 比对（区分大小写）-> 账号状态。
     *
     * @param employee 前端传入的账号、密码
     * @return 校验通过的员工对象；校验不通过时抛出 BusinessException
     */
    Employee login(Employee employee);

    /**
     * 员工注册：密码统一强度策略 -> 账号查重 -> 密码 MD5 -> 默认启用入库。
     * 手机号验证码由 Controller 先校验通过后才会走到这里。
     *
     * @param employee 前端传入的账号、姓名、手机号、密码
     */
    void register(Employee employee);

    /**
     * 根据员工 id 查询员工信息（登录后回显姓名用）。
     */
    Employee getCurrentEmployee(Long id);
}
