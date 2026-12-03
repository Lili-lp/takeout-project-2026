package com.example.reggie.service;

import com.example.reggie.common.BusinessException;
import com.example.reggie.utils.VerifyCodeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 注册验证码服务（演示环境：不接短信网关）。
 *
 * 设计说明：
 *   1. 验证码按手机号缓存，4 位随机数字，5 分钟内有效；
 *   2. 同一手机号 60 秒内不允许重复获取，避免刷接口；
 *   3. 校验通过后立即从缓存移除，保证「一次性使用」；
 *   4. 演示环境直接把验证码返回给前端页面展示（真实项目里这里应调用短信 SDK，绝不回传）。
 */
@Slf4j
@Service
public class VerifyCodeService {

    /** 验证码有效期：5 分钟 */
    private static final long EXPIRE_MILLIS = 5 * 60 * 1000L;

    /** 同一手机号重发间隔：60 秒 */
    private static final long RESEND_MILLIS = 60 * 1000L;

    /** 手机号格式：1 开头、第二位 3~9、共 11 位 */
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";

    /** phone -> 验证码记录 */
    private final Map<String, CodeEntry> cache = new ConcurrentHashMap<>();

    /** 一条验证码记录 */
    private static class CodeEntry {
        String code;
        long expireAt;
        long sentAt;
    }

    /**
     * 生成并"发送"验证码。
     *
     * @param phone 手机号
     * @return 明文验证码（演示环境回传，页面直接显示在提示条里）
     */
    public String send(String phone) {
        String p = phone == null ? "" : phone.trim();
        if (!p.matches(PHONE_REGEX)) {
            throw new BusinessException("请输入正确的 11 位手机号");
        }

        long now = System.currentTimeMillis();
        CodeEntry old = cache.get(p);
        if (old != null && now - old.sentAt < RESEND_MILLIS) {
            long remain = (RESEND_MILLIS - (now - old.sentAt) + 999) / 1000;
            throw new BusinessException("请等待 " + remain + " 秒后再获取验证码");
        }

        String code = VerifyCodeUtil.randomCode();
        CodeEntry entry = new CodeEntry();
        entry.code = code;
        entry.expireAt = now + EXPIRE_MILLIS;
        entry.sentAt = now;
        cache.put(p, entry);

        // 演示环境：验证码打印到控制台，方便答辩/录屏时对照
        log.info("【演示环境】手机号 {} 的注册验证码为 {}，5 分钟内有效", p, code);
        return code;
    }

    /**
     * 校验验证码：校验通过后立刻失效，防止同一个码被重复使用。
     *
     * @param phone 手机号
     * @param code  用户输入的验证码
     */
    public void verify(String phone, String code) {
        String p = phone == null ? "" : phone.trim();
        String c = code == null ? "" : code.trim();

        if (c.isEmpty()) {
            throw new BusinessException("请输入验证码");
        }

        CodeEntry entry = cache.get(p);
        if (entry == null) {
            throw new BusinessException("请先获取验证码");
        }
        if (System.currentTimeMillis() > entry.expireAt) {
            cache.remove(p);
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!entry.code.equals(c)) {
            throw new BusinessException("验证码错误");
        }

        // 一次性使用：校验通过就删掉
        cache.remove(p);
    }
}
