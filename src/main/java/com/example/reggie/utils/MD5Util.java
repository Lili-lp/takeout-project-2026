package com.example.reggie.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * MD5 摘要工具。
 *
 * 注意：这里显式按 UTF-8 编码取字节，保证不同机器、不同默认字符集下
 * 同一个密码算出的哈希一致；同时因为按原始字符串计算，
 * 大小写不同的密码（Admin@123456 / admin@123456）哈希完全不同，即密码区分大小写。
 */
public class MD5Util {
    public static String md5(String password){
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for(byte b : bytes){
                int i = b & 0xff;
                String hex = Integer.toHexString(i);
                if(hex.length() == 1) sb.append("0");
                sb.append(hex);
            }
            return sb.toString();
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}