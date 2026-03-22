package com.cl.entity.view;

import com.cl.entity.TongzhijiluEntity;

import java.io.Serializable;


/**
 * 通知发送记录
 * 视图实体类
 *
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
public class TongzhijiluView extends TongzhijiluEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 通知类型名称
	 */
	private String tongzhileixingName;
	
	/**
	 * 发送状态名称
	 */
	private String fasongzhuangtaiName;

	public String getTongzhileixingName() {
		if (this.getTongzhileixing() == null) {
			return "";
		}
		switch (this.getTongzhileixing()) {
			case 1:
				return "预约成功通知";
			case 2:
				return "就诊前一天提醒";
			case 3:
				return "就诊当天提醒";
			default:
				return "未知类型";
		}
	}
	
	public String getFasongzhuangtaiName() {
		if (this.getFasongzhuangtai() == null) {
			return "";
		}
		switch (this.getFasongzhuangtai()) {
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
}
