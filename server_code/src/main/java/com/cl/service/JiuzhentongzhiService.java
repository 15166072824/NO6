package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.JiuzhentongzhiEntity;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.JiuzhentongzhiView;


/**
 * 就诊通知
 *
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
public interface JiuzhentongzhiService extends IService<JiuzhentongzhiEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<JiuzhentongzhiView> selectListView(Wrapper<JiuzhentongzhiEntity> wrapper);
   	
   	JiuzhentongzhiView selectView(@Param("ew") Wrapper<JiuzhentongzhiEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<JiuzhentongzhiEntity> wrapper);
   	
   	/**
   	 * 创建预约通知（预约成功后立即创建所有后续提醒）
   	 * @param yuyueId 预约ID
   	 * @param yishengyuyue 预约信息
   	 */
   	void createAppointmentNotifications(Long yuyueId, com.cl.entity.YishengyuyueEntity yishengyuyue);
   	
   	/**
   	 * 发送通知
   	 * @param tongzhiId 通知ID
   	 * @return 是否发送成功
   	 */
   	boolean sendNotification(Long tongzhiId);
   	
   	/**
   	 * 重试发送失败的通知
   	 * @param tongzhiId 通知ID
   	 * @return 是否重试成功
   	 */
   	boolean retryNotification(Long tongzhiId);
   	
   	/**
   	 * 更新接收状态
   	 * @param tongzhiId 通知ID
   	 * @param status 接收状态
   	 */
   	void updateReceiveStatus(Long tongzhiId, Integer status);
   	
   	/**
   	 * 获取发送失败的通知列表
   	 * @param params 查询参数
   	 * @return 分页结果
   	 */
   	PageUtils getFailedNotifications(Map<String, Object> params);
   	
   	/**
   	 * 批量重试发送失败的通知
   	 * @param ids 通知ID数组
   	 * @return 重试结果
   	 */
   	Map<String, Object> batchRetryNotifications(Long[] ids);
   	
}
