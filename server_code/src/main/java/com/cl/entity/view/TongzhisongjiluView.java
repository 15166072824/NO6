package com.cl.entity.view;

import com.cl.entity.TongzhisongjiluEntity;

import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
 

@TableName("tongzhisongjilu")
public class TongzhisongjiluView  extends TongzhisongjiluEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public TongzhisongjiluView(){
	}
 
}
