package com.example.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.reggie.entity.Employee;

import java.util.List;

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

    /**
     * 根据员工 id 查询员工账号：查不到时返回 null，密码由 Controller 置空后再返回。
     */
    Employee getEmployeeById(Long id);

    /**
     * 条件列表查询员工账号。
     *
     * name、status 都可以不传：
     *   name   有值 -> 按姓名模糊匹配（「王」能查到「王五」）
     *   status 有值 -> 按状态精确匹配（1 启用 / 0 禁用）
     * 两个都不传等价于查全部；返回值里的 password 已置空。
     */
    List<Employee> listEmployees(String name, Integer status);

    /**
     * 批量停用员工账号：把传入 id 集合里的账号 status 统一置为 0（禁用）。
     *
     * @param ids 待停用的员工 id 数组；为空或不合法时抛出 BusinessException
     */
    void batchDisable(List<Long> ids);
}
