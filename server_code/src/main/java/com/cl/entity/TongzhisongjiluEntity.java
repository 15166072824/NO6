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


@TableName("tongzhisongjilu")
public class TongzhisongjiluEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public TongzhisongjiluEntity() {
	}
	
	public TongzhisongjiluEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}
	
	@TableId(type = IdType.AUTO)
	private Long id;
	
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addtime;
	
	private String tongzhibianhao;
	
	private String yuyuebianhao;
	
	private String yishengzhanghao;
	
	private String zhanghao;
	
	private String shouji;
	
	private String tongzhileixing;
	
	private String tongzhineirong;
	
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date jihuafasongshijian;
	
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date shijifasongshijian;
	
	private String fasongzhuangtai;
	
	private String jieshouzhuangtai;
	
	private Integer zhongcishu;
	
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date zuizhongshijian;
	
	private String cuowuxinxi;
	
	private String chulizhuangtai;
	
	private String chuliren;
	
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date chulishijian;
	
	private String chulibeizhu;
	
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
	public String getTongzhibianhao() {
		return tongzhibianhao;
	}
	public void setTongzhibianhao(String tongzhibianhao) {
		this.tongzhibianhao = tongzhibianhao;
	}
	public String getYuyuebianhao() {
		return yuyuebianhao;
	}
	public void setYuyuebianhao(String yuyuebianhao) {
		this.yuyuebianhao = yuyuebianhao;
	}
	public String getYishengzhanghao() {
		return yishengzhanghao;
	}
	public void setYishengzhanghao(String yishengzhanghao) {
		this.yishengzhanghao = yishengzhanghao;
	}
	public String getZhanghao() {
		return zhanghao;
	}
	public void setZhanghao(String zhanghao) {
		this.zhanghao = zhanghao;
	}
	public String getShouji() {
		return shouji;
	}
	public void setShouji(String shouji) {
		this.shouji = shouji;
	}
	public String getTongzhileixing() {
		return tongzhileixing;
	}
	public void setTongzhileixing(String tongzhileixing) {
		this.tongzhileixing = tongzhileixing;
	}
	public String getTongzhineirong() {
		return tongzhineirong;
	}
	public void setTongzhineirong(String tongzhineirong) {
		this.tongzhineirong = tongzhineirong;
	}
	public Date getJihuafasongshijian() {
		return jihuafasongshijian;
	}
	public void setJihuafasongshijian(Date jihuafasongshijian) {
		this.jihuafasongshijian = jihuafasongshijian;
	}
	public Date getShijifasongshijian() {
		return shijifasongshijian;
	}
	public void setShijifasongshijian(Date shijifasongshijian) {
		this.shijifasongshijian = shijifasongshijian;
	}
	public String getFasongzhuangtai() {
		return fasongzhuangtai;
	}
	public void setFasongzhuangtai(String fasongzhuangtai) {
		this.fasongzhuangtai = fasongzhuangtai;
	}
	public String getJieshouzhuangtai() {
		return jieshouzhuangtai;
	}
	public void setJieshouzhuangtai(String jieshouzhuangtai) {
		this.jieshouzhuangtai = jieshouzhuangtai;
	}
	public Integer getZhongcishu() {
		return zhongcishu;
	}
	public void setZhongcishu(Integer zhongcishu) {
		this.zhongcishu = zhongcishu;
	}
	public Date getZuizhongshijian() {
		return zuizhongshijian;
	}
	public void setZuizhongshijian(Date zuizhongshijian) {
		this.zuizhongshijian = zuizhongshijian;
	}
	public String getCuowuxinxi() {
		return cuowuxinxi;
	}
	public void setCuowuxinxi(String cuowuxinxi) {
		this.cuowuxinxi = cuowuxinxi;
	}
	public String getChulizhuangtai() {
		return chulizhuangtai;
	}
	public void setChulizhuangtai(String chulizhuangtai) {
		this.chulizhuangtai = chulizhuangtai;
	}
	public String getChuliren() {
		return chuliren;
	}
	public void setChuliren(String chuliren) {
		this.chuliren = chuliren;
	}
	public Date getChulishijian() {
		return chulishijian;
	}
	public void setChulishijian(Date chulishijian) {
		this.chulishijian = chulishijian;
	}
	public String getChulibeizhu() {
		return chulibeizhu;
	}
	public void setChulibeizhu(String chulibeizhu) {
		this.chulibeizhu = chulibeizhu;
	}
}
