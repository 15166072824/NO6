package com.cl.entity.view;

import com.cl.entity.TongzhijiluEntity;

import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

@TableName("tongzhijilu")
public class TongzhijiluView  extends TongzhijiluEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    public TongzhijiluView() {
        super();
    }
    
}
