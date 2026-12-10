package com.example.reggie.controller;

import com.example.reggie.common.BusinessException;
import com.example.reggie.common.R;
import com.example.reggie.common.Result;
import com.example.reggie.common.ResultCode;
import com.example.reggie.dto.EmployeeRegisterDTO;
import com.example.reggie.entity.Employee;
import com.example.reggie.service.EmployeeService;
import com.example.reggie.service.VerifyCodeService;
import com.example.reggie.utils.PasswordPolicy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private VerifyCodeService verifyCodeService;

    /**
     * 获取注册验证码。
     *
     * 演示环境不接短信网关：验证码同时打印到控制台、并直接返回给前端页面显示；
     * 正式项目里这里只返回"发送成功"，验证码由短信通道下发。
     *
     * @param phone 接收验证码的手机号
     */
    @PostMapping("/code")
    public R<String> sendRegisterCode(@RequestParam String phone) {
        log.info("获取注册验证码：phone = {}", phone);
        String code = verifyCodeService.send(phone);
        return R.success(code);
    }

    /**
     * 员工登录。
     * 业务校验交给 Service 层；成功后把员工 id 存入 Session，供登录拦截过滤器判断登录态。
     *
     * 【本次改造】登录接口改成返回统一响应体 Result，三条验收对应关系：
     *   账号密码正确        -> code 200，data 里返回员工 id
     *   密码错误            -> code 4001（Service 抛 LOGIN_FAILED，全局处理器转成 Result）
     *   用户名为空 / 空白串 -> code 400 （这里直接拦下，抛 PARAM_ERROR）
     */
    @PostMapping("/login")
    public Result<Long> login(HttpServletRequest request, @RequestBody Employee employee) {
        log.info("员工登录：username = {}", employee.getUsername());

        // 【本次改造】先判断用户名是否为空：空用户名属于参数错误，返回 400，
        // 不能让它继续走到"账号不存在"，否则会被当成 4001 登录失败，和验收要求对不上
        if (trim(employee.getUsername()).isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请输入账号");
        }

        Employee emp = employeeService.login(employee);

        // 登录成功，把员工 id 写入 Session，键名与过滤器保持一致：employee
        request.getSession().setAttribute("employee", emp.getId());

        // 【本次改造】返回码由 R 的 1 改成 Result 的 200
        return Result.success(emp.getId());
    }

    /**
     * 员工注册：账号、姓名、手机号、密码 + 手机号验证码，注册成功后可直接登录。
     *
     * 校验顺序：
     *   1. 必填项是否为空；
     *   2. 手机号验证码是否正确、是否过期（校验通过即作废，防止重复使用）；
     *   3. 密码强度策略、账号是否重复（在 Service 层统一处理）。
     */
    @PostMapping("/register")
    public R<String> register(@RequestBody EmployeeRegisterDTO dto) {
        log.info("员工注册：username = {}, name = {}, phone = {}",
                dto.getUsername(), dto.getName(), dto.getPhone());

        String username = trim(dto.getUsername());
        String name = trim(dto.getName());
        String phone = trim(dto.getPhone());

        if (username.isEmpty() || name.isEmpty() || phone.isEmpty()) {
            throw new BusinessException("请填写完整信息");
        }

        // 密码强度先校验：不合规直接返回，避免白白消耗掉一次验证码
        String pwdError = PasswordPolicy.validate(dto.getPassword());
        if (pwdError != null) {
            throw new BusinessException(pwdError);
        }

        // 再校验验证码，通过后该验证码立即失效
        verifyCodeService.verify(phone, dto.getCode());

        Employee employee = new Employee();
        employee.setUsername(username);
        employee.setName(name);
        employee.setPhone(phone);
        employee.setPassword(dto.getPassword());

        employeeService.register(employee);
        return R.success("注册成功");
    }

    /**
     * 获取当前登录人信息：从 Session 取员工 id，查询后返回姓名等信息供首页回显。
     */
    @GetMapping("/info")
    public R<Employee> info(HttpServletRequest request) {
        Object empId = request.getSession().getAttribute("employee");
        if (empId == null) {
            return R.error("未登录");
        }
        Employee emp = employeeService.getCurrentEmployee(((Number) empId).longValue());
        // 不把密码哈希返回给前端
        if (emp != null) {
            emp.setPassword(null);
        }
        return R.success(emp);
    }

    /**
     * 按编号查询员工账号。
     * 路径参数 id 为 employee 表主键；该接口需登录（由 LoginCheckFilter 校验 Session）。
     * 查到后把密码置空，不返回哈希；查不到抛 BusinessException，由全局异常处理器返回 400。
     */
    @GetMapping("/{id}")
    public R<Employee> getById(@PathVariable Long id) {
        Employee emp = employeeService.getEmployeeById(id);
        if (emp == null) {
            throw new BusinessException("账号不存在");
        }
        emp.setPassword(null);
        return R.success(emp);
    }

    /**
     * 员工退出：清除 Session 中的登录态，返回成功。
     */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        log.info("员工退出");
        request.getSession().removeAttribute("employee");
        return R.success("退出成功");
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
