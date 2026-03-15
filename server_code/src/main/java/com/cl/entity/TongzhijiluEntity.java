package com.cl.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.beanutils.BeanUtils;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.enums.FieldFill;
import com.baomidou.mybatisplus.enums.IdType;


/**
 * 通知记录
 * 数据库通用操作实体类（普通增删改查）
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@TableName("tongzhijilu")
public class TongzhijiluEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;


	public TongzhijiluEntity() {
		
	}
	
	public TongzhijiluEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * 主键id
	 */
	@TableId(type = IdType.AUTO)
	private Long id;
	
	/**
	 * 预约编号
	 */
				
	private String yuyuebianhao;
	
	/**
	 * 医生账号
	 */
				
	private String yishengzhanghao;
	
	/**
	 * 用户账号
	 */
				
	private String zhanghao;
	
	/**
	 * 通知类型（1-预约成功通知 2-就诊前24小时提醒 3-就诊前1小时提醒 4-就诊时间变更通知）
	 */
				
	private Integer tongzhileixing;
	
	/**
	 * 通知内容
	 */
				
	private String tongzhineirong;
	
	/**
	 * 发送状态（0-待发送 1-发送中 2-发送成功 3-发送失败）
	 */
				
	private Integer fasongzhuangtai;
	
	/**
	 * 接收状态（0-未接收 1-已接收 2-已读）
	 */
				
	private Integer jieshouzhuangtai;
	
	/**
	 * 发送时间
	 */
				
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date fasongshijian;
	
	/**
	 * 接收时间
	 */
				
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date jieshoushijian;
	
	/**
	 * 重试次数
	 */
				
	private Integer retrycount;
	
	/**
	 * 失败原因
	 */
				
	private String shibaiyuanyin;
	
	/**
	 * 计划就诊时间
	 */
				
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date jihuajiuzhenshijian;
	
	/**
	 * 提醒时间（用于定时提醒类通知）
	 */
				
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date tixingshijian;
	
	/**
	 * 处理状态（0-未处理 1-已处理 2-已忽略）
	 */
				
	private Integer chulizhuangtai;
	
	/**
	 * 处理备注
	 */
				
	private String chulibeizhu;
	
	/**
	 * 处理时间
	 */
				
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date chulishijian;
	
	/**
	 * 处理人
	 */
				
	private String chuliren;
	

	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addtime;

	public Date getAddtime() {
		return addtime;
	}
	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	/**
	 * 设置：预约编号
	 */
	public void setYuyuebianhao(String yuyuebianhao) {
		this.yuyuebianhao = yuyuebianhao;
	}
	/**
	 * 获取：预约编号
	 */
	public String getYuyuebianhao() {
		return yuyuebianhao;
	}
	/**
	 * 设置：医生账号
	 */
	public void setYishengzhanghao(String yishengzhanghao) {
		this.yishengzhanghao = yishengzhanghao;
	}
	/**
	 * 获取：医生账号
	 */
	public String getYishengzhanghao() {
		return yishengzhanghao;
	}
	/**
	 * 设置：用户账号
	 */
	public void setZhanghao(String zhanghao) {
		this.zhanghao = zhanghao;
	}
	/**
	 * 获取：用户账号
	 */
	public String getZhanghao() {
		return zhanghao;
	}
	/**
	 * 设置：通知类型（1-预约成功通知 2-就诊前24小时提醒 3-就诊前1小时提醒 4-就诊时间变更通知）
	 */
	public void setTongzhileixing(Integer tongzhileixing) {
		this.tongzhileixing = tongzhileixing;
	}
	/**
	 * 获取：通知类型（1-预约成功通知 2-就诊前24小时提醒 3-就诊前1小时提醒 4-就诊时间变更通知）
	 */
	public Integer getTongzhileixing() {
		return tongzhileixing;
	}
	/**
	 * 设置：通知内容
	 */
	public void setTongzhineirong(String tongzhineirong) {
		this.tongzhineirong = tongzhineirong;
	}
	/**
	 * 获取：通知内容
	 */
	public String getTongzhineirong() {
		return tongzhineirong;
	}
	/**
	 * 设置：发送状态（0-待发送 1-发送中 2-发送成功 3-发送失败）
	 */
	public void setFasongzhuangtai(Integer fasongzhuangtai) {
		this.fasongzhuangtai = fasongzhuangtai;
	}
	/**
	 * 获取：发送状态（0-待发送 1-发送中 2-发送成功 3-发送失败）
	 */
	public Integer getFasongzhuangtai() {
		return fasongzhuangtai;
	}
	/**
	 * 设置：接收状态（0-未接收 1-已接收 2-已读）
	 */
	public void setJieshouzhuangtai(Integer jieshouzhuangtai) {
		this.jieshouzhuangtai = jieshouzhuangtai;
	}
	/**
	 * 获取：接收状态（0-未接收 1-已接收 2-已读）
	 */
	public Integer getJieshouzhuangtai() {
		return jieshouzhuangtai;
	}
	/**
	 * 设置：发送时间
	 */
	public void setFasongshijian(Date fasongshijian) {
		this.fasongshijian = fasongshijian;
	}
	/**
	 * 获取：发送时间
	 */
	public Date getFasongshijian() {
		return fasongshijian;
	}
	/**
	 * 设置：接收时间
	 */
	public void setJieshoushijian(Date jieshoushijian) {
		this.jieshoushijian = jieshoushijian;
	}
	/**
	 * 获取：接收时间
	 */
	public Date getJieshoushijian() {
		return jieshoushijian;
	}
	/**
	 * 设置：重试次数
	 */
	public void setRetrycount(Integer retrycount) {
		this.retrycount = retrycount;
	}
	/**
	 * 获取：重试次数
	 */
	public Integer getRetrycount() {
		return retrycount;
	}
	/**
	 * 设置：失败原因
	 */
	public void setShibaiyuanyin(String shibaiyuanyin) {
		this.shibaiyuanyin = shibaiyuanyin;
	}
	/**
	 * 获取：失败原因
	 */
	public String getShibaiyuanyin() {
		return shibaiyuanyin;
	}
	/**
	 * 设置：计划就诊时间
	 */
	public void setJihuajiuzhenshijian(Date jihuajiuzhenshijian) {
		this.jihuajiuzhenshijian = jihuajiuzhenshijian;
	}
	/**
	 * 获取：计划就诊时间
	 */
	public Date getJihuajiuzhenshijian() {
		return jihuajiuzhenshijian;
	}
	/**
	 * 设置：提醒时间（用于定时提醒类通知）
	 */
	public void setTixingshijian(Date tixingshijian) {
		this.tixingshijian = tixingshijian;
	}
	/**
	 * 获取：提醒时间（用于定时提醒类通知）
	 */
	public Date getTixingshijian() {
		return tixingshijian;
	}
	/**
	 * 设置：处理状态（0-未处理 1-已处理 2-已忽略）
	 */
	public void setChulizhuangtai(Integer chulizhuangtai) {
		this.chulizhuangtai = chulizhuangtai;
	}
	/**
	 * 获取：处理状态（0-未处理 1-已处理 2-已忽略）
	 */
	public Integer getChulizhuangtai() {
		return chulizhuangtai;
	}
	/**
	 * 设置：处理备注
	 */
	public void setChulibeizhu(String chulibeizhu) {
		this.chulibeizhu = chulibeizhu;
	}
	/**
	 * 获取：处理备注
	 */
	public String getChulibeizhu() {
		return chulibeizhu;
	}
	/**
	 * 设置：处理时间
	 */
	public void setChulishijian(Date chulishijian) {
		this.chulishijian = chulishijian;
	}
	/**
	 * 获取：处理时间
	 */
	public Date getChulishijian() {
		return chulishijian;
	}
	/**
	 * 设置：处理人
	 */
	public void setChuliren(String chuliren) {
		this.chuliren = chuliren;
	}
	/**
	 * 获取：处理人
	 */
	public String getChuliren() {
		return chuliren;
	}

}
