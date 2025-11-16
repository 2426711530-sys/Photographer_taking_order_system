package com.yhd.order_taking_system.utils;

/**
 * 数据脱敏工具类
 */
public class DesensitizationUtil {

    /**
     * 脱敏OpenID - 保留前3位和后4位，其余用*代替
     *
     * @param openid 原始OpenID
     * @return 脱敏后的OpenID
     */
    public static String maskOpenid(String openid) {
        if (openid == null || openid.length() <= 7) {
            return openid;
        }
        return openid.substring(0, 3) + "****" + openid.substring(openid.length() - 4);
    }

    /**
     * 脱敏UnionID - 保留前2位和后2位，其余用*代替
     *
     * @param unionid 原始UnionID
     * @return 脱敏后的UnionID
     */
    public static String maskUnionid(String unionid) {
        if (unionid == null || unionid.length() <= 4) {
            return unionid;
        }
        return unionid.substring(0, 2) + "****" + unionid.substring(unionid.length() - 2);
    }

    /**
     * 脱敏手机号 - 保留前3位和后4位，其余用*代替
     *
     * @param phone 原始手机号
     * @return 脱敏后的手机号
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 脱敏身份证号 - 保留前6位和后4位，其余用*代替
     *
     * @param idCard 原始身份证号
     * @return 脱敏后的身份证号
     */
    public static String maskIdCard(String idCard) {
        if (idCard == null) {
            return null;
        }
        if (idCard.length() == 15) {
            // 15位身份证号：保留前6位和后4位
            return idCard.substring(0, 6) + "****" + idCard.substring(11);
        } else if (idCard.length() == 18) {
            // 18位身份证号：保留前6位和后4位
            return idCard.substring(0, 6) + "********" + idCard.substring(14);
        } else {
            // 非标准长度身份证号不处理
            return idCard;
        }
    }

    /**
     * 脱敏真实姓名 - 保留姓氏，其余用*代替
     *
     * @param realName 原始真实姓名
     * @return 脱敏后的真实姓名
     */
    public static String maskRealName(String realName) {
        if (realName == null || realName.isEmpty()) {
            return realName;
        }
        if (realName.length() == 1) {
            return "*";
        } else if (realName.length() == 2) {
            return realName.charAt(0) + "*";
        } else {
            // 对于3个字及以上姓名，保留第一个字，其他用*代替
            StringBuilder maskedName = new StringBuilder();
            maskedName.append(realName.charAt(0));
            for (int i = 1; i < realName.length(); i++) {
                maskedName.append("*");
            }
            return maskedName.toString();
        }
    }
}
