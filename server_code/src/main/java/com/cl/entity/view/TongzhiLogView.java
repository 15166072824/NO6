package com.cl.entity.view;

import com.cl.entity.TongzhiLogEntity;

import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;

import java.io.Serializable;
import com.cl.utils.EncryptUtil;
 

@TableName("tongzhi_log")
public class TongzhiLogView  extends TongzhiLogEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public TongzhiLogView(){
	}
 
 	public TongzhiLogView(TongzhiLogEntity tongzhiLogEntity){
 	try {
			BeanUtils.copyProperties(this, tongzhiLogEntity);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
 		
	}



}
