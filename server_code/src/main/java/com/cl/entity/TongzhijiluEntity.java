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
 * 用于跟踪通知发送状态、重试次数和错误信息
 * @author 
 * @email 
 * @date 2025-03-08
 */
@TableName("tongzhijilu")
public class TongzhijiluEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;


	/**
	 * 默认构造函数
	 */
	public TongzhijiluEntity() {
		
	}
	
	/**
	 * 通过泛型对象构造通知记录实体
	 * @param t 泛型对象，将其属性复制到当前实体
	 */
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
	 * 记录编号
	 */					
	private String jilubianhao;
					
	/**
	 * 医生账号
	 */					
	private String yishengzhanghao;
					
	/**
	 * 电话
	 */					
	private String dianhua;
				
	/**
	 * 就诊时间
	 */				
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date jiuzhenshijian;
					
	/**
	 * 账号
	 */					
	private String zhanghao;
					
	/**
	 * 手机
	 */					
	private String shouji;
					
	/**
	 * 通知内容
	 */					
	private String tongzhineirong;
					
	/**
	 * 发送状态
	 */					
	private String songzhuangtai;
					
	/**
	 * 发送次数
	 */					
	private Integer songcishu;
					
	/**
	 * 最后发送时间
	 */					
	private Date zuohoushijian;
					
	/**
	 * 错误信息
	 */					
	private String cuowuxinxi;

	/**
	 * 创建时间
	 */
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addtime;

	/**
	 * 获取创建时间
	 * @return 创建时间
	 */
	public Date getAddtime() {
		return addtime;
	}

	/**
	 * 设置创建时间
	 * @param addtime 创建时间
	 */
	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}

	/**
	 * 获取主键id
	 * @return 主键id
	 */
	public Long getId() {
		return id;
	}

	/**
	 * 设置主键id
	 * @param id 主键id
	 */
	public void setId(Long id) {
		this.id = id;
	}

	/**
	 * 设置：记录编号
	 * @param jilubianhao 记录编号
	 */
	public void setJilubianhao(String jilubianhao) {
		this.jilubianhao = jilubianhao;
	}

	/**
	 * 获取：记录编号
	 * @return 记录编号
	 */
	public String getJilubianhao() {
		return jilubianhao;
	}

	/**
	 * 设置：医生账号
	 * @param yishengzhanghao 医生账号
	 */
	public void setYishengzhanghao(String yishengzhanghao) {
		this.yishengzhanghao = yishengzhanghao;
	}

	/**
	 * 获取：医生账号
	 * @return 医生账号
	 */
	public String getYishengzhanghao() {
		return yishengzhanghao;
	}

	/**
	 * 设置：电话
	 * @param dianhua 电话
	 */
	public void setDianhua(String dianhua) {
		this.dianhua = dianhua;
	}

	/**
	 * 获取：电话
	 * @return 电话
	 */
	public String getDianhua() {
		return dianhua;
	}

	/**
	 * 设置：就诊时间
	 * @param jiuzhenshijian 就诊时间
	 */
	public void setJiuzhenshijian(Date jiuzhenshijian) {
		this.jiuzhenshijian = jiuzhenshijian;
	}

	/**
	 * 获取：就诊时间
	 * @return 就诊时间
	 */
	public Date getJiuzhenshijian() {
		return jiuzhenshijian;
	}

	/**
	 * 设置：账号
	 * @param zhanghao 账号
	 */
	public void setZhanghao(String zhanghao) {
		this.zhanghao = zhanghao;
	}

	/**
	 * 获取：账号
	 * @return 账号
	 */
	public String getZhanghao() {
		return zhanghao;
	}

	/**
	 * 设置：手机
	 * @param shouji 手机
	 */
	public void setShouji(String shouji) {
		this.shouji = shouji;
	}

	/**
	 * 获取：手机
	 * @return 手机
	 */
	public String getShouji() {
		return shouji;
	}

	/**
	 * 设置：通知内容
	 * @param tongzhineirong 通知内容
	 */
	public void setTongzhineirong(String tongzhineirong) {
		this.tongzhineirong = tongzhineirong;
	}

	/**
	 * 获取：通知内容
	 * @return 通知内容
	 */
	public String getTongzhineirong() {
		return tongzhineirong;
	}

	/**
	 * 设置：发送状态
	 * @param songzhuangtai 发送状态
	 */
	public void setSongzhuangtai(String songzhuangtai) {
		this.songzhuangtai = songzhuangtai;
	}

	/**
	 * 获取：发送状态
	 * @return 发送状态
	 */
	public String getSongzhuangtai() {
		return songzhuangtai;
	}

	/**
	 * 设置：发送次数
	 * @param songcishu 发送次数
	 */
	public void setSongcishu(Integer songcishu) {
		this.songcishu = songcishu;
	}

	/**
	 * 获取：发送次数
	 * @return 发送次数
	 */
	public Integer getSongcishu() {
		return songcishu;
	}

	/**
	 * 设置：最后发送时间
	 * @param zuohoushijian 最后发送时间
	 */
	public void setZuohoushijian(Date zuohoushijian) {
		this.zuohoushijian = zuohoushijian;
	}

	/**
	 * 获取：最后发送时间
	 * @return 最后发送时间
	 */
	public Date getZuohoushijian() {
		return zuohoushijian;
	}

	/**
	 * 设置：错误信息
	 * @param cuowuxinxi 错误信息
	 */
	public void setCuowuxinxi(String cuowuxinxi) {
		this.cuowuxinxi = cuowuxinxi;
	}

	/**
	 * 获取：错误信息
	 * @return 错误信息
	 */
	public String getCuowuxinxi() {
		return cuowuxinxi;
	}

}
