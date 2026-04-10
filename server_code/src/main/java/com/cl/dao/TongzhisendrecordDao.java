package com.cl.dao;

import com.cl.entity.TongzhisendrecordEntity;
import com.cl.entity.view.TongzhisendrecordView;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;

import org.apache.ibatis.annotations.Param;

public interface TongzhisendrecordDao extends BaseMapper<TongzhisendrecordEntity> {
	
	List<TongzhisendrecordView> selectListView(@Param("ew") Wrapper<TongzhisendrecordEntity> wrapper);

	List<TongzhisendrecordView> selectListView(Pagination page,@Param("ew") Wrapper<TongzhisendrecordEntity> wrapper);
	
	TongzhisendrecordView selectView(@Param("ew") Wrapper<TongzhisendrecordEntity> wrapper);


}
