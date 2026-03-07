package com.cl.dao;

import com.cl.entity.TongzhijiluEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;

import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.TongzhijiluView;


/**
 * 通知记录
 * 数据库访问层接口
 * @author 
 * @email 
 * @date 2025-03-08
 */
public interface TongzhijiluDao extends BaseMapper<TongzhijiluEntity> {
	
	/**
	 * 查询通知记录列表视图（不带分页）
	 * @param wrapper 查询条件包装器
	 * @return 通知记录视图列表
	 */
	List<TongzhijiluView> selectListView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);

	/**
	 * 查询通知记录列表视图（带分页）
	 * @param page 分页对象
	 * @param wrapper 查询条件包装器
	 * @return 通知记录视图列表
	 */
	List<TongzhijiluView> selectListView(Pagination page,@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
	
	/**
	 * 查询单条通知记录视图
	 * @param wrapper 查询条件包装器
	 * @return 通知记录视图对象
	 */
	TongzhijiluView selectView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
	

}
