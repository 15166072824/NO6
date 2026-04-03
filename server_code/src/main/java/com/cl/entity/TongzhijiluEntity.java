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
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String jilubianhao;
    
    private Long tongzhiid;
    
    private String tongzhibianhao;
    
    private String zhanghao;
    
    private String shouji;
    
    private String tongzhileixing;
    
    private String songshizhuangtai;
    
    private Integer songshicishu;
    
    private String songshishijian;
    
    private String cuowuxinxi;
    
    private String chulizhuangtai;
    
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

    public void setJilubianhao(String jilubianhao) {
        this.jilubianhao = jilubianhao;
    }

    public String getJilubianhao() {
        return jilubianhao;
    }

    public void setTongzhiid(Long tongzhiid) {
        this.tongzhiid = tongzhiid;
    }

    public Long getTongzhiid() {
        return tongzhiid;
    }

    public void setTongzhibianhao(String tongzhibianhao) {
        this.tongzhibianhao = tongzhibianhao;
    }

    public String getTongzhibianhao() {
        return tongzhibianhao;
    }

    public void setZhanghao(String zhanghao) {
        this.zhanghao = zhanghao;
    }

    public String getZhanghao() {
        return zhanghao;
    }

    public void setShouji(String shouji) {
        this.shouji = shouji;
    }

    public String getShouji() {
        return shouji;
    }

    public void setTongzhileixing(String tongzhileixing) {
        this.tongzhileixing = tongzhileixing;
    }

    public String getTongzhileixing() {
        return tongzhileixing;
    }

    public void setSongshizhuangtai(String songshizhuangtai) {
        this.songshizhuangtai = songshizhuangtai;
    }

    public String getSongshizhuangtai() {
        return songshizhuangtai;
    }

    public void setSongshicishu(Integer songshicishu) {
        this.songshicishu = songshicishu;
    }

    public Integer getSongshicishu() {
        return songshicishu;
    }

    public void setSongshishijian(String songshishijian) {
        this.songshishijian = songshishijian;
    }

    public String getSongshishijian() {
        return songshishijian;
    }

    public void setCuowuxinxi(String cuowuxinxi) {
        this.cuowuxinxi = cuowuxinxi;
    }

    public String getCuowuxinxi() {
        return cuowuxinxi;
    }

    public void setChulizhuangtai(String chulizhuangtai) {
        this.chulizhuangtai = chulizhuangtai;
    }

    public String getChulizhuangtai() {
        return chulizhuangtai;
    }

}
