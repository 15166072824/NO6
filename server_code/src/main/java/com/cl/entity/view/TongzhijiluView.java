package com.cl.entity.view;

import com.cl.entity.TongzhijiluEntity;

import java.io.Serializable;
import java.util.Date;


/**
 * 通知记录
 * 后端返回视图实体辅助类
 * （通常后端关联的表或者自定义的字段需要返回使用）
 */
public class TongzhijiluView extends TongzhijiluEntity implements Serializable {
    private static final long serialVersionUID = 1L;

	/**
	 * 通知类型的值
	 */
	private String tongzhileixingValue;

	/**
	 * 发送状态的值
	 */
	private String fasongzhuangtaiValue;

	/**
	 * 用户接收状态的值
	 */
	private String jieshouzhuangtaiValue;


	/**
	 * 设置：通知类型的值
	 */
	public void setTongzhileixingValue(String tongzhileixingValue) {
		this.tongzhileixingValue = tongzhileixingValue;
	}
	/**
	 * 获取：通知类型的值
	 */
	public String getTongzhileixingValue() {
		return tongzhileixingValue;
	}

	/**
	 * 设置：发送状态的值
	 */
	public void setFasongzhuangtaiValue(String fasongzhuangtaiValue) {
		this.fasongzhuangtaiValue = fasongzhuangtaiValue;
	}
	/**
	 * 获取：发送状态的值
	 */
	public String getFasongzhuangtaiValue() {
		return fasongzhuangtaiValue;
	}

	/**
	 * 设置：用户接收状态的值
	 */
	public void setJieshouzhuangtaiValue(String jieshouzhuangtaiValue) {
		this.jieshouzhuangtaiValue = jieshouzhuangtaiValue;
	}
	/**
	 * 获取：用户接收状态的值
	 */
	public String getJieshouzhuangtaiValue() {
		return jieshouzhuangtaiValue;
	}

}
