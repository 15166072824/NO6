package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service("notifyService")
public class NotifyService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    private static final int MAX_RETRY_COUNT = 3;

    /**
     * 预约审核通过后，立即创建并发送所有后续通知
     * @param yuyue 预约实体
     * @return 是否成功
     */
    @Transactional
    public boolean createAndSendNotifications(YishengyuyueEntity yuyue) {
        try {
            // 1. 创建预约成功通知（立即发送）
            createAppointmentSuccessNotify(yuyue);

            // 2. 创建就诊前一天提醒通知
            createOneDayBeforeNotify(yuyue);

            // 3. 创建就诊当天提醒通知
            createSameDayNotify(yuyue);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 创建预约成功通知
     */
    private void createAppointmentSuccessNotify(YishengyuyueEntity yuyue) {
        JiuzhentongzhiEntity notify = new JiuzhentongzhiEntity();
        notify.setTongzhibianhao(generateNotifyCode());
        notify.setYuyuebianhao(yuyue.getYuyuebianhao());
        notify.setYishengzhanghao(yuyue.getYishengzhanghao());
        notify.setDianhua(yuyue.getDianhua());
        notify.setZhanghao(yuyue.getZhanghao());
        notify.setShouji(yuyue.getShouji());
        notify.setJiuzhenshijian(yuyue.getYuyueshijian());
        notify.setTongzhishijian(new Date());
        notify.setTongzhileixing(1); // 预约成功通知
        notify.setTongzhibeizhu(String.format("您的预约已成功！医生账号：%s，就诊时间：%s，请按时就诊。",
                yuyue.getYishengzhanghao(),
                formatDate(yuyue.getYuyueshijian())));
        notify.setTongzhizhuangtai(0); // 待发送
        notify.setJieshouzhuangtai(0); // 未接收
        notify.setChongshicishu(0);

        // 保存通知记录
        jiuzhentongzhiService.insert(notify);

        // 立即发送
        sendNotify(notify);
    }

    /**
     * 创建就诊前一天提醒通知
     */
    private void createOneDayBeforeNotify(YishengyuyueEntity yuyue) {
        JiuzhentongzhiEntity notify = new JiuzhentongzhiEntity();
        notify.setTongzhibianhao(generateNotifyCode());
        notify.setYuyuebianhao(yuyue.getYuyuebianhao());
        notify.setYishengzhanghao(yuyue.getYishengzhanghao());
        notify.setDianhua(yuyue.getDianhua());
        notify.setZhanghao(yuyue.getZhanghao());
        notify.setShouji(yuyue.getShouji());
        notify.setJiuzhenshijian(yuyue.getYuyueshijian());
        notify.setTongzhishijian(new Date());
        notify.setTongzhileixing(2); // 就诊前一天提醒
        notify.setTongzhibeizhu(String.format("就诊提醒：您明天（%s）有就诊安排，医生账号：%s，请做好准备。",
                formatDate(yuyue.getYuyueshijian()),
                yuyue.getYishengzhanghao()));
        notify.setTongzhizhuangtai(0); // 待发送
        notify.setJieshouzhuangtai(0); // 未接收
        notify.setChongshicishu(0);

        // 保存通知记录
        jiuzhentongzhiService.insert(notify);

        // 立即发送
        sendNotify(notify);
    }

    /**
     * 创建就诊当天提醒通知
     */
    private void createSameDayNotify(YishengyuyueEntity yuyue) {
        JiuzhentongzhiEntity notify = new JiuzhentongzhiEntity();
        notify.setTongzhibianhao(generateNotifyCode());
        notify.setYuyuebianhao(yuyue.getYuyuebianhao());
        notify.setYishengzhanghao(yuyue.getYishengzhanghao());
        notify.setDianhua(yuyue.getDianhua());
        notify.setZhanghao(yuyue.getZhanghao());
        notify.setShouji(yuyue.getShouji());
        notify.setJiuzhenshijian(yuyue.getYuyueshijian());
        notify.setTongzhishijian(new Date());
        notify.setTongzhileixing(3); // 就诊当天提醒
        notify.setTongzhibeizhu(String.format("就诊提醒：您今天（%s）有就诊安排，医生账号：%s，请准时到达。",
                formatDate(yuyue.getYuyueshijian()),
                yuyue.getYishengzhanghao()));
        notify.setTongzhizhuangtai(0); // 待发送
        notify.setJieshouzhuangtai(0); // 未接收
        notify.setChongshicishu(0);

        // 保存通知记录
        jiuzhentongzhiService.insert(notify);

        // 立即发送
        sendNotify(notify);
    }

    /**
     * 发送通知
     * @param notify 通知实体
     * @return 发送结果
     */
    public boolean sendNotify(JiuzhentongzhiEntity notify) {
        try {
            // 模拟发送通知的逻辑
            // 实际项目中可能需要调用短信服务、邮件服务等
            System.out.println("发送通知：" + notify.getTongzhibianhao());
            System.out.println("通知类型：" + getNotifyTypeName(notify.getTongzhileixing()));
            System.out.println("通知内容：" + notify.getTongzhibeizhu());
            System.out.println("发送给：" + notify.getShouji());

            // 模拟发送成功（实际项目中需要根据真实的发送结果来判断）
            // 这里模拟90%的成功率
            boolean sendSuccess = Math.random() > 0.1;

            if (sendSuccess) {
                // 更新通知状态为发送成功
                notify.setTongzhizhuangtai(1);
                notify.setZuihousongshishijian(new Date());
                jiuzhentongzhiService.updateById(notify);
                return true;
            } else {
                // 更新通知状态为发送失败
                notify.setTongzhizhuangtai(2);
                notify.setChongshicishu(notify.getChongshicishu() == null ? 1 : notify.getChongshicishu() + 1);
                notify.setZuihousongshishijian(new Date());
                notify.setShibaiyuanyin("发送失败，网络异常或接收方不可用");
                jiuzhentongzhiService.updateById(notify);
                return false;
            }
        } catch (Exception e) {
            // 处理异常情况
            notify.setTongzhizhuangtai(2);
            notify.setChongshicishu(notify.getChongshicishu() == null ? 1 : notify.getChongshicishu() + 1);
            notify.setZuihousongshishijian(new Date());
            notify.setShibaiyuanyin("发送异常：" + e.getMessage());
            jiuzhentongzhiService.updateById(notify);
            return false;
        }
    }

    /**
     * 重试发送失败的通知
     * @param notify 通知实体
     * @return 发送结果
     */
    public boolean retryNotify(JiuzhentongzhiEntity notify) {
        // 检查重试次数是否超过限制
        if (notify.getChongshicishu() != null && notify.getChongshicishu() >= MAX_RETRY_COUNT) {
            notify.setShibaiyuanyin("重试次数超过限制（最多" + MAX_RETRY_COUNT + "次）");
            jiuzhentongzhiService.updateById(notify);
            return false;
        }

        // 重新发送通知
        return sendNotify(notify);
    }

    /**
     * 批量发送通知
     * @param notifyList 通知列表
     */
    public void batchSendNotify(List<JiuzhentongzhiEntity> notifyList) {
        for (JiuzhentongzhiEntity notify : notifyList) {
            sendNotify(notify);
        }
    }

    /**
     * 生成通知编号
     */
    private String generateNotifyCode() {
        return "TZ" + System.currentTimeMillis();
    }

    /**
     * 格式化日期
     */
    private String formatDate(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(date);
    }

    /**
     * 获取通知类型名称
     */
    private String getNotifyTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "预约成功通知";
            case 2: return "就诊前一天提醒";
            case 3: return "就诊当天提醒";
            default: return "未知类型";
        }
    }
}
