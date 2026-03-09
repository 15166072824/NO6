package com.cl.entity.view;

import com.cl.entity.TongzhijiluEntity;
import com.baomidou.mybatisplus.annotations.TableName;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;


/**
 * 通知记录
 * 后端返回视图实体辅助类
 * （通常后端关联的表或者自定义的字段需要返回使用）
 */
@TableName("tongzhijilu")
public class TongzhijiluView extends TongzhijiluEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 医生预约 - 医生账号
	 */
	private String yuyueYishengzhanghao;
	
	/**
	 * 医生预约 - 用户账号
	 */
	private String yuyueZhanghao;
	
	/**
	 * 医生预约 - 电话
	 */
	private String yuyueDianhua;
	
	/**
	 * 医生预约 - 手机
	 */
	private String yuyueShouji;
	
	/**
	 * 医生预约 - 预约时间
	 */
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date yuyueYuyueshijian;
	
	/**
	 * 医生预约 - 预约备注
	 */
	private String yuyueYuyuebeizhu;
	
	/**
	 * 医生预约 - 是否审核
	 */
	private String yuyueSfsh;
	
	/**
	 * 医生预约 - 回复内容
	 */
	private String yuyueShhf;

	public String getYuyueYishengzhanghao() {
		return yuyueYishengzhanghao;
	}

	public void setYuyueYishengzhanghao(String yuyueYishengzhanghao) {
		this.yuyueYishengzhanghao = yuyueYishengzhanghao;
	}

	public String getYuyueZhanghao() {
		return yuyueZhanghao;
	}

	public void setYuyueZhanghao(String yuyueZhanghao) {
		this.yuyueZhanghao = yuyueZhanghao;
	}

	public String getYuyueDianhua() {
		return yuyueDianhua;
	}

	public void setYuyueDianhua(String yuyueDianhua) {
		this.yuyueDianhua = yuyueDianhua;
	}

	public String getYuyueShouji() {
		return yuyueShouji;
	}

	public void setYuyueShouji(String yuyueShouji) {
		this.yuyueShouji = yuyueShouji;
	}

	public Date getYuyueYuyueshijian() {
		return yuyueYuyueshijian;
	}

	public void setYuyueYuyueshijian(Date yuyueYuyueshijian) {
		this.yuyueYuyueshijian = yuyueYuyueshijian;
	}

	public String getYuyueYuyuebeizhu() {
		return yuyueYuyuebeizhu;
	}

	public void setYuyueYuyuebeizhu(String yuyueYuyuebeizhu) {
		this.yuyueYuyuebeizhu = yuyueYuyuebeizhu;
	}

	public String getYuyueSfsh() {
		return yuyueSfsh;
	}

	public void setYuyueSfsh(String yuyueSfsh) {
		this.yuyueSfsh = yuyueSfsh;
	}

	public String getYuyueShhf() {
		return yuyueShhf;
	}

	public void setYuyueShhf(String yuyueShhf) {
		this.yuyueShhf = yuyueShhf;
	}

}
