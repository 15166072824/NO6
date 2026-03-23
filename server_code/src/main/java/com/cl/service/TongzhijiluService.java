package com.cl.service;

import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.TongzhijiluEntity;
import java.util.Map;

/**
 * 通知记录
 *
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
public interface TongzhijiluService extends IService<TongzhijiluEntity> {

    PageUtils queryPage(Map<String, Object> params);

    /**
     * 创建通知记录
     * @param yuyuebianhao 预约编号
     * @param tongzhibianhao 通知编号
     * @param yishengzhanghao 医生账号
     * @param zhanghao 用户账号
     * @param shouji 用户手机
     * @param tongzhileixing 通知类型
     * @param tongzhineirong 通知内容
     * @return 通知记录实体
     */
    TongzhijiluEntity createTongzhijilu(String yuyuebianhao, String tongzhibianhao, String yishengzhanghao,
                                        String zhanghao, String shouji, String tongzhileixing, String tongzhineirong);

    /**
     * 更新通知发送状态
     * @param id 记录ID
     * @param status 状态
     * @param failReason 失败原因
     */
    void updateSendStatus(Long id, String status, String failReason);

    /**
     * 重试发送失败的通知
     * @param id 记录ID
     * @return 是否重试成功
     */
    boolean retrySend(Long id);

    /**
     * 批量重试发送失败的通知
     * @param ids 记录ID数组
     * @return 重试成功的数量
     */
    int retryBatch(Long[] ids);
}
