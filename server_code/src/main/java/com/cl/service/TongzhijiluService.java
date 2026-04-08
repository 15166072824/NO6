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
 * @date 2025-04-08
 */
public interface TongzhijiluService extends IService<TongzhijiluEntity> {

    PageUtils queryPage(Map<String, Object> params);
   
   	List<TongzhijiluView> selectListView(Wrapper<TongzhijiluEntity> wrapper);
   	
   	TongzhijiluView selectView(@Param("ew") Wrapper<TongzhijiluEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<TongzhijiluEntity> wrapper);

    /**
     * 查询需要重试的通知记录
     * @param maxRetryCount 最大重试次数
     * @return 需要重试的通知记录列表
     */
    List<TongzhijiluEntity> selectRetryList(Integer maxRetryCount);

    /**
     * 查询发送失败的通知记录
     * @return 发送失败的通知记录列表
     */
    List<TongzhijiluEntity> selectFailedList();

    /**
     * 根据预约编号查询通知记录
     * @param yuyuebianhao 预约编号
     * @return 通知记录列表
     */
    List<TongzhijiluEntity> selectByYuyuebianhao(String yuyuebianhao);
   	
   
}
