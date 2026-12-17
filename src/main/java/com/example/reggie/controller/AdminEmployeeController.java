package com.example.reggie.controller;

import com.example.reggie.common.R;
import com.example.reggie.entity.Employee;
import com.example.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端员工的列表查询与批量停用接口。
 *
 * 单独放一个 Controller，是因为本地教学项目的接口路径是 /admin/employees，
 * 而本项目的 EmployeeController 挂在 /employee 下（/employee/login、/employee/{id} ……），
 * 在同一个类里没法再拼出 /admin/employees 这个前缀，所以按验收要求的路径单独开一个入口。
 *
 * 登录校验由 LoginCheckFilter 统一做：/admin/** 不在白名单里，
 * Session 中没有 employee 时会直接返回 {"code":0,"msg":"NOTLOGIN"}。
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminEmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /**
     * 条件列表查询员工账号。
     *
     * 两个查询参数都可以不传，也可以只传一个：
     *   name   —— 姓名模糊匹配，「王」能查到「王五」
     *   status —— 状态精确匹配，1 启用 / 0 禁用（传 0 也是有效条件）
     *
     * 示例：
     *   GET /admin/employees                  查全部
     *   GET /admin/employees?name=王          姓名里带「王」的
     *   GET /admin/employees?status=1         只看启用的
     *   GET /admin/employees?name=王&status=1 两个条件同时生效
     *
     * 返回 data 是员工数组，password 已置空，不会把哈希吐给前端。
     */
    @GetMapping("/employees")
    public R<List<Employee>> list(@RequestParam(required = false) String name,
                                  @RequestParam(required = false) Integer status) {
        log.info("条件查询员工列表：name = {}，status = {}", name, status);
        return R.success(employeeService.listEmployees(name, status));
    }

    /**
     * 批量停用员工账号。
     *
     * 请求体就是一个 id 数组，例如：[2, 4]，后端把这些账号的 status 统一置为 0（禁用）。
     * 需要登录（由 LoginCheckFilter 校验 Session）；id 为空或不合法时由 Service 抛业务异常。
     *
     * 路径示例：PUT /admin/employees/disable
     */
    @PutMapping("/employees/disable")
    public R<Void> disable(@RequestBody List<Long> ids) {
        log.info("批量停用员工账号：ids = {}", ids);
        employeeService.batchDisable(ids);
        return R.success(null).add("msg", "批量停用成功");
    }
}
