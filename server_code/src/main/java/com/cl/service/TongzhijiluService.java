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
 * @date 2025-03-27 15:44:15
 */
public interface TongzhijiluService extends IService<TongzhijiluEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<TongzhijiluView> selectListView(Wrapper<TongzhijiluEntity> wrapper);
   	
   	TongzhijiluView selectView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<TongzhijiluEntity> wrapper);
   	
   	/**
   	 * 查询需要重试的通知记录
   	 */
   	List<TongzhijiluEntity> selectRetryList(Integer maxRetryCount);
   	
   	/**
   	 * 查询发送失败的通知记录
   	 */
   	List<TongzhijiluView> selectFailedList(Wrapper<TongzhijiluEntity> wrapper);
   	
   	/**
   	 * 处理通知记录
   	 */
   	boolean handleNotification(Long id, Integer handleStatus, String handleRemark, String handler);
   	
   	/**
   	 * 批量重试发送失败的通知
   	 */
   	boolean batchRetry(Long[] ids);
   	
   	/**
   	 * 更新接收状态
   	 */
   	boolean updateReceiveStatus(Long id, Integer receiveStatus);
   	
   	/**
   	 * 标记通知为已读
   	 */
   	boolean markAsRead(Long id);
   	
   	/**
   	 * 获取用户的未读通知数量
   	 */
   	Integer getUnreadCount(String zhanghao);
   	
   	/**
   	 * 获取发送统计
     	 */
   	Map<String, Object> getSendStatistics();
   	
   	/**
   	 * 获取失败统计
     	 */
   	Map<String, Object> getFailureStatistics();
   	
   	/**
   	 * 自动重试所有失败的通知
     	 */
   	void autoRetryFailedNotifications();
   	
   	/**
   	 * 清理过期通知记录
   	 */
   	boolean cleanExpiredRecords(Integer days);
   	
}
