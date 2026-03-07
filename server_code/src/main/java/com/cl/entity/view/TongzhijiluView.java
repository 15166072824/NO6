package com.cl.entity.view;

import com.cl.entity.TongzhijiluEntity;

import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
 
/**
 * 通知记录视图
 * 用于前端展示通知记录的视图类
 * @author 
 * @email 
 * @date 2025-03-08
 */
@TableName("tongzhijilu")
public class TongzhijiluView  extends TongzhijiluEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 默认构造函数
	 */
	public TongzhijiluView(){
	}
 
 	/**
	 * 通过通知记录实体构造视图对象
	 * @param tongzhijiluEntity 通知记录实体，将其属性复制到当前视图对象
	 */
 	public TongzhijiluView(TongzhijiluEntity tongzhijiluEntity){
		try {
			BeanUtils.copyProperties(this, tongzhijiluEntity);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
 		
	}
}
