package com.commheatmanage.util;

public class IdCardValidator {

    /**
     * 校验身份证号格式（只检查长度为18位，重复检查由数据库负责）
     */
    public static boolean isValid(String idCard) {
        if (idCard == null)
            return false;
        String s = idCard.trim();
        // 只检查长度是否为18位
        return s.length() == 18;
    }
}
