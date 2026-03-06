package com.cl.entity.view;

import com.cl.entity.TongzhijiluEntity;

import com.baomidou.mybatisplus.annotations.TableName;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
 
public class TongzhijiluView  extends TongzhijiluEntity implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public TongzhijiluView(){
	}
 
 	public TongzhijiluView(TongzhijiluEntity tongzhijiluEntity){
		try {
			org.springframework.beans.BeanUtils.copyProperties(tongzhijiluEntity, this);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
 	}
}
