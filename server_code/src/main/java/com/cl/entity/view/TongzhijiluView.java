package com.cl.entity.view;

import com.baomidou.mybatisplus.annotations.TableName;
import com.cl.entity.TongzhijiluEntity;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 通知记录视图实体类
 */
@TableName("tongzhijilu")
public class TongzhijiluView extends TongzhijiluEntity<TongzhijiluView> implements Serializable {
	private static final long serialVersionUID = 1L;

	public TongzhijiluView() {
	}

	public TongzhijiluView(TongzhijiluEntity<?> tongzhijiluEntity) {
		try {
			org.apache.commons.beanutils.BeanUtils.copyProperties(this, tongzhijiluEntity);
		} catch (IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
			e.printStackTrace();
		}
	}

	/**
	 * 通知类型名称
	 */
	private String tongzhileixingmingcheng;

	/**
	 * 发送状态名称
	 */
	private String fasongzhuangtaimingcheng;

	public String getTongzhileixingmingcheng() {
		if (this.getTongzhileixing() != null) {
			switch (this.getTongzhileixing()) {
				case 1:
					return "预约成功通知";
				case 2:
					return "就诊前一天提醒";
				case 3:
					return "就诊当天提醒";
				case 4:
					return "就诊前一小时提醒";
				default:
					return "未知类型";
			}
		}
		return "";
	}

	public void setTongzhileixingmingcheng(String tongzhileixingmingcheng) {
		this.tongzhileixingmingcheng = tongzhileixingmingcheng;
	}

	public String getFasongzhuangtaimingcheng() {
		if (this.getFasongzhuangtai() != null) {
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
		return "";
	}

	public void setFasongzhuangtaimingcheng(String fasongzhuangtaimingcheng) {
		this.fasongzhuangtaimingcheng = fasongzhuangtaimingcheng;
	}
}
