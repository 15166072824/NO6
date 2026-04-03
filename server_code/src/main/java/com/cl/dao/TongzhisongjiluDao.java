package com.cl.dao;

import com.cl.entity.TongzhisongjiluEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.cl.entity.view.TongzhisongjiluView;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


public interface TongzhisongjiluDao extends BaseMapper<TongzhisongjiluEntity> {
	
	List<TongzhisongjiluEntity> selectListVO(@Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);
	
	TongzhisongjiluEntity selectVO(@Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);
	
	List<TongzhisongjiluView> selectListView(@Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);

	List<TongzhisongjiluView> selectListView(Pagination page,@Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);
	
	TongzhisongjiluView selectView(@Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);
	
	List<Map<String, Object>> selectValue(@Param("params") Map<String, Object> params,@Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);

}
