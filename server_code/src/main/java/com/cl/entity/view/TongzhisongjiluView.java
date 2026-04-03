package com.cl.entity.view;

import com.cl.entity.TongzhisongjiluEntity;
import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;
import java.io.Serializable;
import java.util.Date;

@TableName("tongzhisongjilu")
public class TongzhisongjiluView extends TongzhisongjiluEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public TongzhisongjiluView(){
		
	}
 
	public TongzhisongjiluView(TongzhisongjiluEntity tongzhisongjiluEntity){
		try {
			BeanUtils.copyProperties(this, tongzhisongjiluEntity);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}
}
