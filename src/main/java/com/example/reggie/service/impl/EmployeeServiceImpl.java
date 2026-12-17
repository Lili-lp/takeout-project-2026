package com.example.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.reggie.common.BusinessException;
import com.example.reggie.common.ResultCode;
import com.example.reggie.entity.Employee;
import com.example.reggie.mapper.EmployeeMapper;
import com.example.reggie.service.EmployeeService;
import com.example.reggie.utils.MD5Util;
import com.example.reggie.utils.PasswordPolicy;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    /**
     * 登录校验：
     *   1. 用户名为空 -> 参数错误 400；
     *   2. 按用户名查询，判断账号是否存在 -> 不存在按登录失败 4001 返回；
     *   3. 比对 MD5 密码（MD5 基于原始大小写计算，所以密码区分大小写）-> 不一致按 4001 返回；
     *   4. 判断账号是否禁用 -> 禁用也按 4001 返回。
     * 任一步不满足都抛出带 code 的 BusinessException，由全局异常处理器统一转成 Result。
     */
    @Override
    public Employee login(Employee employee) {
        // 1. 用户名为空校验：空用户名是参数问题，返回 400
        if (employee.getUsername() == null || employee.getUsername().trim().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请输入账号");
        }

        // 2. 按账号查询
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getUsername, employee.getUsername().trim());
        Employee emp = this.getOne(wrapper);

        // 账号不存在属于登录失败，返回 4001
        if (emp == null) {
            throw new BusinessException(ResultCode.LOGIN_FAILED, "账号不存在");
        }

        // 3. 密码比对：把明文密码做 MD5 后，与库中存的哈希比对；大小写不同的输入算出的哈希不同
        String inputPwd = MD5Util.md5(employee.getPassword());
        if (!inputPwd.equals(emp.getPassword())) {
            throw new BusinessException(ResultCode.LOGIN_FAILED, "密码错误");
        }

        // 状态：1 启用，0 禁用；账号禁用同样按登录失败 4001 返回
        if (emp.getStatus() == 0) {
            throw new BusinessException(ResultCode.LOGIN_FAILED, "账号已禁用");
        }

        return emp;
    }

    /**
     * 注册：密码强度校验 -> 账号查重 -> 密码 MD5 加密 -> 默认启用（1）后入库。
     */
    @Override
    public void register(Employee employee) {
        String pwdError = PasswordPolicy.validate(employee.getPassword());
        if (pwdError != null) {
            throw new BusinessException(pwdError);
        }

        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getUsername, employee.getUsername());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("该账号已存在，请更换");
        }

        employee.setPassword(MD5Util.md5(employee.getPassword()));
        employee.setStatus(1);
        this.save(employee);
    }

    @Override
    public Employee getCurrentEmployee(Long id) {
        if (id == null) {
            return null;
        }
        return this.getById(id);
    }

    @Override
    public Employee getEmployeeById(Long id) {
        if (id == null) {
            return null;
        }
        return this.getById(id);
    }

    /**
     * 条件列表查询：
     *   name   非空时做模糊匹配；status 非空时做等值匹配（status = 0 也是有效条件，只能判 null）；
     *   两个都不传 -> 返回全表（按 id 升序）；返回前统一把 password 抹掉。
     */
    @Override
    public List<Employee> listEmployees(String name, Integer status) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        String keyword = name == null ? null : name.trim();
        wrapper.like(keyword != null && !keyword.isEmpty(), Employee::getName, keyword);
        wrapper.eq(status != null, Employee::getStatus, status);
        wrapper.orderByAsc(Employee::getId);
        List<Employee> list = this.list(wrapper);
        list.forEach(e -> e.setPassword(null));
        return list;
    }

    /**
     * 批量停用：把传入 id 集合里的账号 status 统一置为 0（禁用）。
     *
     * 校验：
     *   1. 数组不能为 null、也不能为空，否则没有可操作的账号；
     *   2. 过滤掉 null 和非法编号，剩下为空时同样按参数错误处理。
     * 校验通过后用 update 条件批量更新，只动 status 字段，不去碰密码、姓名等其它字段。
     */
    @Override
    public void batchDisable(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择需要停用的账号");
        }

        List<Long> validIds = ids.stream()
                .filter(id -> id != null && id > 0)
                .toList();
        if (validIds.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "停用账号的编号不合法");
        }

        LambdaUpdateWrapper<Employee> update = new LambdaUpdateWrapper<>();
        update.in(Employee::getId, validIds)
                .set(Employee::getStatus, 0);
        this.update(update);
    }
}
