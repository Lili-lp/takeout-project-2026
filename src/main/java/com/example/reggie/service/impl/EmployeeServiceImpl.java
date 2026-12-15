package com.example.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
     *
     * 【本次改造】三处调整：
     *   1. 去掉了这里的密码强度校验。强度策略（≥8 位、含特殊字符）属于注册环节，
     *      放在登录里会把"密码填错了"误判成"参数不合法 400"，和验收要求的 4001 冲突；
     *   2. 账号不存在 / 密码错误 / 账号禁用统一用 LOGIN_FAILED(4001)，前端按一个码处理；
     *   3. 用户名为空显式抛 PARAM_ERROR(400)，避免被当成"账号不存在"返回 4001。
     */
    @Override
    public Employee login(Employee employee) {
        // 1. 【本次改造】用户名空校验：空用户名是参数问题，返回 400
        if (employee.getUsername() == null || employee.getUsername().trim().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请输入账号");
        }

        // 2. 按账号查询
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getUsername, employee.getUsername().trim());
        Employee emp = this.getOne(wrapper);

        // 【本次改造】账号不存在属于登录失败，返回 4001
        if (emp == null) {
            throw new BusinessException(ResultCode.LOGIN_FAILED, "账号不存在");
        }

        // 3. 密码比对：把明文密码做 MD5 后，与库中存的哈希比对；
        //    大小写不同的输入算出的哈希不同，因此天然区分大小写
        //    【本次改造】密码不一致返回 4001（改造前是不带码的通用失败）
        String inputPwd = MD5Util.md5(employee.getPassword());
        if (!inputPwd.equals(emp.getPassword())) {
            throw new BusinessException(ResultCode.LOGIN_FAILED, "密码错误");
        }

        // 状态：1 启用，0 禁用
        // 【本次改造】账号禁用同样按登录失败 4001 返回
        if (emp.getStatus() == 0) {
            throw new BusinessException(ResultCode.LOGIN_FAILED, "账号已禁用");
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

    @Override
    public Employee getEmployeeById(Long id) {
        if (id == null) {
            return null;
        }
        return this.getById(id);
    }

    /**
     * 条件列表查询：
     *   name   非空时做模糊匹配，wrapper 里的 like 会自动拼成 %name%；
     *   status 非空时做等值匹配，注意 status = 0（禁用）也是有效条件，所以只能判 null，不能判真假；
     *   两个都不传 -> 不带任何 where 条件，返回全表（按 id 升序）。
     * 返回前统一把 password 抹掉，避免列表接口把整表哈希吐给前端。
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
}
