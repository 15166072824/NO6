package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.TongzhiLogEntity;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.TongzhiLogView;


public interface TongzhiLogService extends IService<TongzhiLogEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<TongzhiLogView> selectListView(Wrapper<TongzhiLogEntity> wrapper);
   	
   	TongzhiLogView selectView(@Param("ew") Wrapper<TongzhiLogEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<TongzhiLogEntity> wrapper);
   	
   
}
