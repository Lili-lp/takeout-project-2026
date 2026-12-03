package com.example.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.reggie.common.BusinessException;
import com.example.reggie.entity.Employee;
import com.example.reggie.mapper.EmployeeMapper;
import com.example.reggie.service.EmployeeService;
import com.example.reggie.utils.MD5Util;
import com.example.reggie.utils.PasswordPolicy;
import org.springframework.stereotype.Service;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    /**
     * 登录校验：
     *   1. 先按统一强度策略校验密码格式（长度 ≥ 8、必须含特殊字符、区分大小写）；
     *   2. 按用户名查询，判断账号是否存在；
     *   3. 比对 MD5 密码（MD5 基于原始大小写计算，所以密码区分大小写）；
     *   4. 判断账号是否禁用。
     * 任一步不满足都抛出 BusinessException，由全局异常处理器统一返回提示。
     */
    @Override
    public Employee login(Employee employee) {
        // 1. 强度策略：格式不合规直接给出与页面一致的提示，不再查库
        String pwdError = PasswordPolicy.validate(employee.getPassword());
        if (pwdError != null) {
            throw new BusinessException(pwdError);
        }

        // 2. 按账号查询
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getUsername, employee.getUsername());
        Employee emp = this.getOne(wrapper);

        // 账号不存在
        if (emp == null) {
            throw new BusinessException("账号不存在");
        }

        // 3. 密码比对：把明文密码做 MD5 后，与库中存的哈希比对；
        //    大小写不同的输入算出的哈希不同，因此天然区分大小写
        String inputPwd = MD5Util.md5(employee.getPassword());
        if (!inputPwd.equals(emp.getPassword())) {
            throw new BusinessException("密码错误");
        }

        // 状态：1 启用，0 禁用
        if (emp.getStatus() == 0) {
            throw new BusinessException("账号已禁用");
        }

        return emp;
    }

    /**
     * 注册：密码强度校验 -> 账号查重 -> 密码 MD5 加密 -> 默认启用（1）后入库。
     * 手机号验证码的校验放在 Controller（验证码按手机号缓存），到这里说明验证码已通过。
     */
    @Override
    public void register(Employee employee) {
        // 密码强度：长度 ≥ 8、必须含特殊字符、区分大小写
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
}
