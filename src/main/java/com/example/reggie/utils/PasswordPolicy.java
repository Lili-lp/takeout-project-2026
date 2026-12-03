package com.example.reggie.utils;

/**
 * 管理端员工密码统一强度策略。
 *
 * 规则（登录、注册共用同一套）：
 *   1. 长度不少于 8 位；
 *   2. 必须包含特殊字符：既不是字母、也不是数字的字符（如 @ # $ % ! ?）；
 *   3. 区分大小写：校验按原始字符串进行，不做 trim、不忽略大小写，
 *      Admin@123456 与 admin@123456 是两个完全不同的密码。
 *
 * 提示文案统一放在这里，前端页面使用同一套文字，
 * 保证「页面提示」与「后端返回」一致，不会出现两套说法。
 */
public final class PasswordPolicy {

    /** 最小长度 */
    public static final int MIN_LENGTH = 8;

    /** 提示文案 */
    public static final String MSG_EMPTY = "请输入密码";
    public static final String MSG_TOO_SHORT = "密码长度至少 8 位";
    public static final String MSG_NO_SPECIAL = "密码必须包含特殊字符（如 @ # $ % ! ? 等）";
    public static final String MSG_HAS_BLANK = "密码不能包含空格";

    private PasswordPolicy() {
    }

    /**
     * 校验密码强度。
     *
     * @param password 用户输入的原始密码（区分大小写，不去空格）
     * @return 通过返回 null；不通过返回具体原因，可直接提示给用户
     */
    public static String validate(String password) {
        if (password == null || password.isEmpty()) {
            return MSG_EMPTY;
        }
        if (password.length() < MIN_LENGTH) {
            return MSG_TOO_SHORT;
        }
        if (containsBlank(password)) {
            return MSG_HAS_BLANK;
        }
        if (!containsSpecialChar(password)) {
            return MSG_NO_SPECIAL;
        }
        return null;
    }

    /**
     * 是否包含特殊字符。
     * 判定口径：不是字母、不是数字、也不是空白字符。
     */
    public static boolean containsSpecialChar(String password) {
        if (password == null) {
            return false;
        }
        for (char c : password.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)) {
                return true;
            }
        }
        return false;
    }

    /** 是否包含空白字符（空格、制表符等），密码里出现按不合规处理 */
    public static boolean containsBlank(String password) {
        if (password == null) {
            return false;
        }
        for (char c : password.toCharArray()) {
            if (Character.isWhitespace(c)) {
                return true;
            }
        }
        return false;
    }
}
