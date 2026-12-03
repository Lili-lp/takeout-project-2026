package com.example.reggie.utils;

import java.security.SecureRandom;

/**
 * 随机验证码生成工具。
 *
 * 用 SecureRandom 而不是 Random：种子不可预测，生成的 4 位数字码更接近真实短信验证码。
 */
public final class VerifyCodeUtil {

    /** 验证码位数：4 位数字（0000 ~ 9999） */
    public static final int CODE_LENGTH = 4;

    private static final SecureRandom RANDOM = new SecureRandom();

    private VerifyCodeUtil() {
    }

    /** 生成一个 4 位纯数字验证码，允许前导 0（如 0356） */
    public static String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
