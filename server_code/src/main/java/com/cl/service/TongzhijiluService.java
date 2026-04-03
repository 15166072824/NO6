package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.view.TongzhijiluView;
import com.cl.utils.PageUtils;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 通知记录服务接口
 */
public interface TongzhijiluService extends IService<TongzhijiluEntity> {

    PageUtils queryPage(Map<String, Object> params);

    PageUtils queryPage(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper);

    List<TongzhijiluView> selectListView(Wrapper<TongzhijiluEntity> wrapper);

    TongzhijiluView selectView(Wrapper<TongzhijiluEntity> wrapper);

    List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper);

    /**
     * 查询需要重试的通知记录
     */
    List<TongzhijiluEntity> selectRetryList(Integer maxRetryCount);

    /**
     * 根据预约编号查询通知记录
     */
    List<TongzhijiluEntity> selectByYuyuebianhao(String yuyuebianhao);

    /**
     * 创建预约通知记录（预约成功后立即创建所有后续提醒）
     */
    void createAppointmentNotifications(String yuyuebianhao, String zhanghao, String shouji,
                                        String yishengzhanghao, String yishengxingming,
                                        java.util.Date yuyueshijian);

    /**
     * 发送通知
     */
    boolean sendNotification(TongzhijiluEntity notification);

    /**
     * 重试发送失败的通知
     */
    void retryFailedNotifications();

    /**
     * 手动重试发送指定通知
     */
    boolean manualRetry(Long id);
}
