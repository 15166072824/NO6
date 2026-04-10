package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.TongzhisendrecordEntity;
import com.cl.entity.view.TongzhisendrecordView;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

public interface TongzhisendrecordService extends IService<TongzhisendrecordEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<TongzhisendrecordView> selectListView(Wrapper<TongzhisendrecordEntity> wrapper);
   	
   	TongzhisendrecordView selectView(@Param("ew") Wrapper<TongzhisendrecordEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<TongzhisendrecordEntity> wrapper);
   	
   
}
