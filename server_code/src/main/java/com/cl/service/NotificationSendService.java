package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhisendrecordEntity;
import com.cl.enums.SendStatusEnum;
import com.cl.enums.NotificationTypeEnum;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TongzhisendrecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class NotificationSendService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhisendrecordService tongzhisendrecordService;

    @Transactional
    public void sendNotification(Long tongzhiId) {
        JiuzhentongzhiEntity notice = jiuzhentongzhiService.selectById(tongzhiId);
        if (notice == null) {
            System.out.println("通知不存在，ID: " + tongzhiId);
            return;
        }

        System.out.println("开始发送通知: " + notice.getTongzhibianhao());

        TongzhisendrecordEntity record = new TongzhisendrecordEntity();
        record.setTongzhiId(notice.getId());
        record.setTongzhibianhao(notice.getTongzhibianhao());
        record.setZhanghao(notice.getZhanghao());
        record.setShouji(notice.getShouji());
        record.setAddtime(new Date());

        try {
            notice.setSendStatus(SendStatusEnum.SENDING.getCode());
            jiuzhentongzhiService.updateById(notice);

            boolean sendSuccess = doSend(notice);

            if (sendSuccess) {
                notice.setSendStatus(SendStatusEnum.SUCCESS.getCode());
                record.setSendStatus(SendStatusEnum.SUCCESS.getCode());
                record.setSendTime(new Date());
                record.setErrorMessage(null);
                System.out.println("通知发送成功: " + notice.getTongzhibianhao());
            } else {
                notice.setSendStatus(SendStatusEnum.FAILED.getCode());
                notice.setRetryCount(notice.getRetryCount() + 1);
                notice.setErrorMessage("发送失败");
                record.setSendStatus(SendStatusEnum.FAILED.getCode());
                record.setErrorMessage("发送失败");
                System.out.println("通知发送失败: " + notice.getTongzhibianhao() + ", 重试次数: " + notice.getRetryCount());
            }

            jiuzhentongzhiService.updateById(notice);
            tongzhisendrecordService.insert(record);

        } catch (Exception e) {
            notice.setSendStatus(SendStatusEnum.FAILED.getCode());
            notice.setRetryCount(notice.getRetryCount() + 1);
            notice.setErrorMessage(e.getMessage());
            record.setSendStatus(SendStatusEnum.FAILED.getCode());
            record.setErrorMessage(e.getMessage());
            System.out.println("通知发送异常: " + notice.getTongzhibianhao() + ", 错误: " + e.getMessage());
            
            jiuzhentongzhiService.updateById(notice);
            tongzhisendrecordService.insert(record);
        }
    }

    private boolean doSend(JiuzhentongzhiEntity notice) {
        String typeDesc = NotificationTypeEnum.getDescByCode(notice.getTongzhiType());
        System.out.println("================== 发送通知开始 ==================");
        System.out.println("通知编号: " + notice.getTongzhibianhao());
        System.out.println("通知类型: " + typeDesc);
        System.out.println("接收人: " + notice.getZhanghao());
        System.out.println("手机号: " + notice.getShouji());
        System.out.println("通知内容: " + notice.getTongzhibeizhu());
        System.out.println("================== 发送通知结束 ==================");
        
        return true;
    }

    @Transactional
    public void retrySendNotification(Long recordId) {
        TongzhisendrecordEntity record = tongzhisendrecordService.selectById(recordId);
        if (record == null) {
            System.out.println("发送记录不存在，ID: " + recordId);
            return;
        }

        JiuzhentongzhiEntity notice = jiuzhentongzhiService.selectById(record.getTongzhiId());
        if (notice == null) {
            System.out.println("关联通知不存在，ID: " + record.getTongzhiId());
            return;
        }

        Integer maxRetryCount = notice.getMaxRetryCount();
        if (maxRetryCount == null) maxRetryCount = 3;

        if (notice.getRetryCount() >= maxRetryCount) {
            System.out.println("通知已达到最大重试次数: " + notice.getTongzhibianhao());
            return;
        }

        notice.setSendStatus(SendStatusEnum.PENDING.getCode());
        jiuzhentongzhiService.updateById(notice);

        System.out.println("重置通知状态为待发送，准备重试: " + notice.getTongzhibianhao());
    }
}
