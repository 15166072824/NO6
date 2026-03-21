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


@TableName("tongzhi_record")
public class TongzhiRecordEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;


	public TongzhiRecordEntity() {
		
	}
	
	public TongzhiRecordEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}
	
	@TableId(type = IdType.AUTO)
	private Long id;
	
	private Long tongzhiId;
	
	private String tongzhibianhao;
	
	private String zhanghao;
	
	private String shouji;
	
	private String tongzhileixing;
	
	private String songzhuangtai;
	
	private String shibaiyuanyin;
	
	private Integer chongshicishu;
	
	private Date zuihoufasongshijian;
	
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
	public Long getTongzhiId() {
		return tongzhiId;
	}
	public void setTongzhiId(Long tongzhiId) {
		this.tongzhiId = tongzhiId;
	}
	public String getTongzhibianhao() {
		return tongzhibianhao;
	}
	public void setTongzhibianhao(String tongzhibianhao) {
		this.tongzhibianhao = tongzhibianhao;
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
	public String getSongzhuangtai() {
		return songzhuangtai;
	}
	public void setSongzhuangtai(String songzhuangtai) {
		this.songzhuangtai = songzhuangtai;
	}
	public String getShibaiyuanyin() {
		return shibaiyuanyin;
	}
	public void setShibaiyuanyin(String shibaiyuanyin) {
		this.shibaiyuanyin = shibaiyuanyin;
	}
	public Integer getChongshicishu() {
		return chongshicishu;
	}
	public void setChongshicishu(Integer chongshicishu) {
		this.chongshicishu = chongshicishu;
	}
	public Date getZuihoufasongshijian() {
		return zuihoufasongshijian;
	}
	public void setZuihoufasongshijian(Date zuihoufasongshijian) {
		this.zuihoufasongshijian = zuihoufasongshijian;
	}
}
