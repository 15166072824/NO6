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
 *
 * @author 
 * @email 
 * @date 2025-04-05
 */
public interface TongzhijiluService extends IService<TongzhijiluEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<TongzhijiluView> selectListView(Wrapper<TongzhijiluEntity> wrapper);
   	
   	TongzhijiluView selectView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<TongzhijiluEntity> wrapper);
   	
   	/**
   	 * 查询发送失败的通知记录
   	 */
   	List<TongzhijiluEntity> selectFailedNotifications();
   	
   	/**
   	 * 查询需要重试的通知记录
   	 */
   	List<TongzhijiluEntity> selectRetryNotifications(Integer maxRetryCount);
   	
   	/**
   	 * 根据预约编号查询通知记录
   	 */
   	List<TongzhijiluEntity> selectByYuyuebianhao(String yuyuebianhao);
   	
   	/**
   	 * 查询用户的未读通知
   	 */
   	List<TongzhijiluEntity> selectUnreadByUser(String zhanghao);
   	
   	/**
   	 * 重试发送通知
   	 */
   	boolean retrySendNotification(Long id);
   	
   	/**
   	 * 批量重试发送通知
   	 */
   	boolean batchRetrySendNotifications(List<Long> ids);
   	
   	/**
   	 * 标记通知为已读
   	 */
   	boolean markAsRead(Long id);
   	
   	/**
   	 * 标记通知为已接收
   	 */
   	boolean markAsReceived(Long id);
}
