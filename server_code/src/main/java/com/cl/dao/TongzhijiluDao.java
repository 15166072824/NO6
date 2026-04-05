package com.cl.dao;

import com.cl.entity.TongzhijiluEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.cl.entity.view.TongzhijiluView;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.mapper.Wrapper;

/**
 * 通知记录Dao接口
 *
 * @author 
 * @email 
 * @date 2025-04-05
 */
public interface TongzhijiluDao extends BaseMapper<TongzhijiluEntity> {
	
	List<TongzhijiluEntity> selectListVO(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
	
	TongzhijiluEntity selectVO(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
	
	List<TongzhijiluView> selectListView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);

	List<TongzhijiluView> selectListView(Pagination page, @Param("ew") Wrapper<TongzhijiluEntity> wrapper);
	
	TongzhijiluView selectView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
	
	/**
	 * 查询发送失败的通知记录
	 */
	List<TongzhijiluEntity> selectFailedNotifications();
	
	/**
	 * 查询需要重试的通知记录
	 */
	List<TongzhijiluEntity> selectRetryNotifications(@Param("maxRetryCount") Integer maxRetryCount);
	
	/**
	 * 根据预约编号查询通知记录
	 */
	List<TongzhijiluEntity> selectByYuyuebianhao(@Param("yuyuebianhao") String yuyuebianhao);
	
	/**
	 * 查询用户的未读通知
	 */
	List<TongzhijiluEntity> selectUnreadByUser(@Param("zhanghao") String zhanghao);
}
