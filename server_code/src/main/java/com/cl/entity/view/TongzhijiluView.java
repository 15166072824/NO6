package com.cl.entity.view;

import com.cl.entity.TongzhijiluEntity;

import java.io.Serializable;

/**
 * 通知记录
 * 后端返回视图实体辅助类
 * （通常后端关联的表或者自定义的字段需要返回使用）
 */
public class TongzhijiluView extends TongzhijiluEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 通知类型名称
     */
    public String getTongzhileixingmingcheng() {
        Integer type = getTongzhileixing();
        if (type == null) return "";
        switch (type) {
            case 1: return "预约成功通知";
            case 2: return "就诊前一天提醒";
            case 3: return "就诊前一小时提醒";
            default: return "未知类型";
        }
    }

    /**
     * 发送状态名称
     */
    public String getFasongzhuangtaimingcheng() {
        Integer status = getFasongzhuangtai();
        if (status == null) return "";
        switch (status) {
            case 0: return "待发送";
            case 1: return "发送成功";
            case 2: return "发送失败";
            default: return "未知状态";
        }
    }

    /**
     * 接收状态名称
     */
    public String getJieshouzhuangtaimingcheng() {
        Integer status = getJieshouzhuangtai();
        if (status == null) return "";
        switch (status) {
            case 0: return "未确认";
            case 1: return "已接收";
            case 2: return "接收失败";
            default: return "未知状态";
        }
    }

    /**
     * 处理状态名称
     */
    public String getChulizhuangtaimingcheng() {
        Integer status = getChulizhuangtai();
        if (status == null) return "";
        switch (status) {
            case 0: return "未处理";
            case 1: return "已处理";
            default: return "未知状态";
        }
    }
}
