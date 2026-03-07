package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.TongzhijiluEntity;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.TongzhijiluView;


/**
 * 通知记录
 * 服务层接口
 * @author 
 * @email 
 * @date 2025-03-08
 */
public interface TongzhijiluService extends IService<TongzhijiluEntity> {

	/**
	 * 分页查询通知记录
	 * @param params 查询参数
	 * @return 分页结果
	 */
    PageUtils queryPage(Map<String, Object> params);
    
    /**
	 * 查询通知记录列表视图（不带分页）
	 * @param wrapper 查询条件包装器
	 * @return 通知记录视图列表
	 */
   	List<TongzhijiluView> selectListView(Wrapper<TongzhijiluEntity> wrapper);
   	
   	/**
	 * 查询单条通知记录视图
	 * @param wrapper 查询条件包装器
	 * @return 通知记录视图对象
	 */
   	TongzhijiluView selectView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
   	
   	/**
	 * 分页查询通知记录（带自定义查询条件）
	 * @param params 查询参数
	 * @param wrapper 查询条件包装器
	 * @return 分页结果
	 */
   	PageUtils queryPage(Map<String, Object> params,Wrapper<TongzhijiluEntity> wrapper);
   	
}
