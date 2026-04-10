package com.cl.enums;

public enum NotificationTypeEnum {
    BOOKING_SUCCESS(1, "预约成功提醒"),
    ONE_DAY_BEFORE(2, "就诊前1天提醒"),
    ONE_HOUR_BEFORE(3, "就诊前1小时提醒");

    private Integer code;
    private String desc;

    NotificationTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static String getDescByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (NotificationTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type.getDesc();
            }
        }
        return null;
    }
}
