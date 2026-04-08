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
     * 通知类型的字符串表示
     */
    private String tongzhileixingStr;

    /**
     * 发送状态的字符串表示
     */
    private String fasongzhuangtaiStr;

    /**
     * 接收状态的字符串表示
     */
    private String jieshouzhuangtaiStr;

    /**
     * 处理状态的字符串表示
     */
    private String chulizhuangtaiStr;

    public String getTongzhileixingStr() {
        if (tongzhileixingStr == null && getTongzhileixing() != null) {
            switch (getTongzhileixing()) {
                case 1:
                    return "预约成功通知";
                case 2:
                    return "就诊前24小时提醒";
                case 3:
                    return "就诊前1小时提醒";
                case 4:
                    return "就诊前15分钟提醒";
                default:
                    return "未知类型";
            }
        }
        return tongzhileixingStr;
    }

    public void setTongzhileixingStr(String tongzhileixingStr) {
        this.tongzhileixingStr = tongzhileixingStr;
    }

    public String getFasongzhuangtaiStr() {
        if (fasongzhuangtaiStr == null && getFasongzhuangtai() != null) {
            switch (getFasongzhuangtai()) {
                case 0:
                    return "待发送";
                case 1:
                    return "发送成功";
                case 2:
                    return "发送失败";
                default:
                    return "未知状态";
            }
        }
        return fasongzhuangtaiStr;
    }

    public void setFasongzhuangtaiStr(String fasongzhuangtaiStr) {
        this.fasongzhuangtaiStr = fasongzhuangtaiStr;
    }

    public String getJieshouzhuangtaiStr() {
        if (jieshouzhuangtaiStr == null && getJieshouzhuangtai() != null) {
            switch (getJieshouzhuangtai()) {
                case 0:
                    return "未接收";
                case 1:
                    return "已接收";
                case 2:
                    return "已读";
                default:
                    return "未知状态";
            }
        }
        return jieshouzhuangtaiStr;
    }

    public void setJieshouzhuangtaiStr(String jieshouzhuangtaiStr) {
        this.jieshouzhuangtaiStr = jieshouzhuangtaiStr;
    }

    public String getChulizhuangtaiStr() {
        if (chulizhuangtaiStr == null && getChulizhuangtai() != null) {
            switch (getChulizhuangtai()) {
                case 0:
                    return "未处理";
                case 1:
                    return "处理中";
                case 2:
                    return "已处理";
                default:
                    return "未知状态";
            }
        }
        return chulizhuangtaiStr;
    }

    public void setChulizhuangtaiStr(String chulizhuangtaiStr) {
        this.chulizhuangtaiStr = chulizhuangtaiStr;
    }
}
