package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.TongzhijiluEntity;
import java.util.List;
import java.util.Map;
import java.util.Date;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.TongzhijiluView;


/**
 * 通知记录
 *
 * @author 
 * @email 
 * @date 2025-04-12 10:00:00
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
   	 * 重试发送通知
   	 */
   	boolean retrySendNotification(Long id);
   	
   	/**
   	 * 批量重试发送通知
   	 */
   	boolean batchRetrySendNotifications(Long[] ids);
   	
   	/**
   	 * 标记通知为已接收
   	 */
   	boolean markAsReceived(Long id);
   	
   	/**
   	 * 标记通知为已读
   	 */
   	boolean markAsRead(Long id);
   	
   	/**
   	 * 根据预约创建所有通知记录
   	 */
   	boolean createNotificationsForAppointment(String yuyuebianhao, String yishengzhanghao, 
  	        String zhanghao, Date jiuzhenshijian, String doctorName, String userPhone);
   	
}
