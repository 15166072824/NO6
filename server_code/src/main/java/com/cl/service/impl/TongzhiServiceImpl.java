package com.cl.service.impl;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.TongzhijiluService;
import com.cl.service.TongzhiService;
import com.cl.service.YishengService;
import com.cl.service.YonghuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知服务实现类
 */
@Service("tongzhiService")
public class TongzhiServiceImpl implements TongzhiService {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Autowired
    private YishengService yishengService;

    @Autowired
    private YonghuService yonghuService;

    @Override
    @Transactional
    public void createAndSendAllNotifications(YishengyuyueEntity yuyue) {
        if (yuyue == null || yuyue.getYuyueshijian() == null) {
            return;
        }

        Date jiuzhenshijian = yuyue.getYuyueshijian();
        Date now = new Date();

        // 创建4种类型的通知
        // 1. 预约成功通知 - 立即发送
        createAndSendNotification(yuyue, TONGZHI_TYPE_YUYUE_SUCCESS, now);

        // 2. 就诊前24小时提醒
        Date remind24h = calculateSendTime(TONGZHI_TYPE_24H_REMIND, jiuzhenshijian);
        if (remind24h.after(now)) {
            createAndSendNotification(yuyue, TONGZHI_TYPE_24H_REMIND, remind24h);
        }

        // 3. 就诊前1小时提醒
        Date remind1h = calculateSendTime(TONGZHI_TYPE_1H_REMIND, jiuzhenshijian);
        if (remind1h.after(now)) {
            createAndSendNotification(yuyue, TONGZHI_TYPE_1H_REMIND, remind1h);
        }

        // 4. 就诊前15分钟提醒
        Date remind15min = calculateSendTime(TONGZHI_TYPE_15MIN_REMIND, jiuzhenshijian);
        if (remind15min.after(now)) {
            createAndSendNotification(yuyue, TONGZHI_TYPE_15MIN_REMIND, remind15min);
        }
    }

    /**
     * 创建并发送通知
     */
    private void createAndSendNotification(YishengyuyueEntity yuyue, Integer tongzhileixing, Date sendTime) {
        try {
            TongzhijiluEntity tongzhi = new TongzhijiluEntity();
            tongzhi.setYuyuebianhao(yuyue.getYuyuebianhao());
            tongzhi.setTongzhileixing(tongzhileixing);
            tongzhi.setZhanghao(yuyue.getZhanghao());
            tongzhi.setShouji(yuyue.getShouji());
            tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
            tongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
            tongzhi.setJihuafasongshijian(sendTime);
            tongzhi.setTongzhineirong(generateNotificationContent(tongzhileixing, yuyue));
            tongzhi.setFasongzhuangtai(FASONG_STATUS_PENDING);
            tongzhi.setJieshouzhuangtai(JIESHOU_STATUS_UNRECEIVED);
            tongzhi.setChongshicishu(0);
            tongzhi.setChulizhuangtai(CHULI_STATUS_UNPROCESSED);
            tongzhi.setAddtime(new Date());

            // 保存通知记录
            tongzhijiluService.insert(tongzhi);

            // 如果是预约成功通知或已到发送时间，立即发送
            if (tongzhileixing == TONGZHI_TYPE_YUYUE_SUCCESS || sendTime.before(new Date())) {
                boolean success = sendNotification(tongzhi);
                if (success) {
                    tongzhi.setFasongzhuangtai(FASONG_STATUS_SUCCESS);
                    tongzhi.setShijifasongshijian(new Date());
                    tongzhi.setJieshouzhuangtai(JIESHOU_STATUS_RECEIVED);
                } else {
                    tongzhi.setFasongzhuangtai(FASONG_STATUS_FAILED);
                    tongzhi.setShibaiyuanyin("发送失败，等待重试");
                }
                tongzhijiluService.updateById(tongzhi);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean sendNotification(TongzhijiluEntity tongzhi) {
        try {
            // 模拟发送通知的逻辑
            // 实际项目中这里可以调用短信API、推送服务等
            // 例如：阿里云短信、腾讯云短信、极光推送等

            String shouji = tongzhi.getShouji();
            String content = tongzhi.getTongzhineirong();

            // 这里模拟发送过程
            // 实际项目中替换为真实的发送逻辑
            boolean sendSuccess = simulateSendSMS(shouji, content);

            if (sendSuccess) {
                tongzhi.setFasongzhuangtai(FASONG_STATUS_SUCCESS);
                tongzhi.setShijifasongshijian(new Date());
                tongzhi.setJieshouzhuangtai(JIESHOU_STATUS_RECEIVED);
            } else {
                tongzhi.setFasongzhuangtai(FASONG_STATUS_FAILED);
                tongzhi.setShibaiyuanyin("短信发送失败");
                tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);
            }

            tongzhijiluService.updateById(tongzhi);
            return sendSuccess;
        } catch (Exception e) {
            tongzhi.setFasongzhuangtai(FASONG_STATUS_FAILED);
            tongzhi.setShibaiyuanyin(e.getMessage());
            tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);
            tongzhijiluService.updateById(tongzhi);
            return false;
        }
    }

    /**
     * 模拟发送短信
     * 实际项目中替换为真实的发送逻辑
     */
    private boolean simulateSendSMS(String phone, String content) {
        // 模拟发送成功
        // 实际项目中这里调用短信服务商的API
        System.out.println("发送短信到 " + phone + ": " + content);
        return true;
    }

    @Override
    public void retryFailedNotifications() {
        List<TongzhijiluEntity> failedList = tongzhijiluService.selectRetryList(MAX_RETRY_COUNT);

        for (TongzhijiluEntity tongzhi : failedList) {
            // 增加重试次数
            tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);

            boolean success = sendNotification(tongzhi);

            if (!success && tongzhi.getChongshicishu() >= MAX_RETRY_COUNT) {
                // 超过最大重试次数，标记为需要人工处理
                tongzhi.setChulizhuangtai(CHULI_STATUS_UNPROCESSED);
                tongzhi.setShibaiyuanyin("超过最大重试次数，需要人工处理");
                tongzhijiluService.updateById(tongzhi);
            }
        }
    }

    @Override
    public void updateReceiveStatus(Long id, Integer status) {
        TongzhijiluEntity tongzhi = tongzhijiluService.selectById(id);
        if (tongzhi != null) {
            tongzhi.setJieshouzhuangtai(status);
            tongzhijiluService.updateById(tongzhi);
        }
    }

    @Override
    public void markAsRead(Long id) {
        updateReceiveStatus(id, JIESHOU_STATUS_READ);
    }

    @Override
    public List<TongzhijiluEntity> getUserNotifications(String zhanghao) {
        com.baomidou.mybatisplus.mapper.EntityWrapper<TongzhijiluEntity> wrapper =
                new com.baomidou.mybatisplus.mapper.EntityWrapper<>();
        wrapper.eq("zhanghao", zhanghao);
        wrapper.orderBy("addtime", false);
        return tongzhijiluService.selectList(wrapper);
    }

    @Override
    public int getUnreadCount(String zhanghao) {
        com.baomidou.mybatisplus.mapper.EntityWrapper<TongzhijiluEntity> wrapper =
                new com.baomidou.mybatisplus.mapper.EntityWrapper<>();
        wrapper.eq("zhanghao", zhanghao);
        wrapper.lt("jieshouzhuangtai", JIESHOU_STATUS_READ);
        return tongzhijiluService.selectCount(wrapper);
    }

    @Override
    public String generateNotificationContent(Integer tongzhileixing, YishengyuyueEntity yuyue) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String jiuzhenTime = yuyue.getYuyueshijian() != null ? sdf.format(yuyue.getYuyueshijian()) : "";

        switch (tongzhileixing) {
            case TONGZHI_TYPE_YUYUE_SUCCESS:
                return String.format("【医院预约】您好，您已成功预约%s医生，就诊时间为%s，请准时前往。预约编号：%s",
                        yuyue.getYishengzhanghao(), jiuzhenTime, yuyue.getYuyuebianhao());
            case TONGZHI_TYPE_24H_REMIND:
                return String.format("【就诊提醒】您好，您预约的%s医生就诊将在24小时后（%s）开始，请做好准备。预约编号：%s",
                        yuyue.getYishengzhanghao(), jiuzhenTime, yuyue.getYuyuebianhao());
            case TONGZHI_TYPE_1H_REMIND:
                return String.format("【就诊提醒】您好，您预约的%s医生就诊将在1小时后（%s）开始，请尽快前往医院。预约编号：%s",
                        yuyue.getYishengzhanghao(), jiuzhenTime, yuyue.getYuyuebianhao());
            case TONGZHI_TYPE_15MIN_REMIND:
                return String.format("【就诊提醒】您好，您预约的%s医生就诊将在15分钟后（%s）开始，请立即前往诊室。预约编号：%s",
                        yuyue.getYishengzhanghao(), jiuzhenTime, yuyue.getYuyuebianhao());
            default:
                return "【医院通知】您有一条新的消息";
        }
    }

    @Override
    public Date calculateSendTime(Integer tongzhileixing, Date jiuzhenshijian) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(jiuzhenshijian);

        switch (tongzhileixing) {
            case TONGZHI_TYPE_24H_REMIND:
                calendar.add(Calendar.HOUR_OF_DAY, -24);
                break;
            case TONGZHI_TYPE_1H_REMIND:
                calendar.add(Calendar.HOUR_OF_DAY, -1);
                break;
            case TONGZHI_TYPE_15MIN_REMIND:
                calendar.add(Calendar.MINUTE, -15);
                break;
            default:
                // 预约成功通知立即发送
                return new Date();
        }

        return calendar.getTime();
    }
}
