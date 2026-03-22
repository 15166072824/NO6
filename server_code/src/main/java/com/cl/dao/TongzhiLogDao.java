package com.cl.dao;

import com.cl.entity.TongzhiLogEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;

import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.TongzhiLogView;


public interface TongzhiLogDao extends BaseMapper<TongzhiLogEntity> {
	
	List<TongzhiLogView> selectListView(@Param("ew") Wrapper<TongzhiLogEntity> wrapper);

	List<TongzhiLogView> selectListView(Pagination page,@Param("ew") Wrapper<TongzhiLogEntity> wrapper);
	
	TongzhiLogView selectView(@Param("ew") Wrapper<TongzhiLogEntity> wrapper);
	

}
