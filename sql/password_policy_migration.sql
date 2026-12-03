-- =============================================================
-- 密码强度策略上线后的演示数据调整
--
-- 背景：管理端员工密码统一策略要求「长度 ≥ 8 且必须包含特殊字符」，
--       旧的演示账号密码都是 123456（MD5 = e10adc3949ba59abbe56e057f20f883e），
--       按新策略登录会直接提示「密码长度至少 8 位」，因此统一改成 Admin@123456。
--
-- 执行方式：Navicat / IDEA Database 里打开本文件，全选执行即可。
--          （项目启动时不会自动执行这个脚本，需要手动跑一次）
--
-- 新密码：Admin@123456
-- 其 MD5：0f2797f2182804d0cc7f0b85d254c146
--
-- 回滚（想恢复成 123456 时执行）：
--   UPDATE employee
--      SET password = 'e10adc3949ba59abbe56e057f20f883e'
--    WHERE username IN ('admin', 'zhangsan', '123456');
-- =============================================================

USE reggie;

UPDATE employee
   SET password   = '0f2797f2182804d0cc7f0b85d254c146',
       update_time = NOW()
 WHERE username IN ('admin', 'zhangsan', '123456');

-- 核对结果：password 字段应全部变成 0f2797f2182804d0cc7f0b85d254c146
SELECT id, username, name, phone, status, password FROM employee;
