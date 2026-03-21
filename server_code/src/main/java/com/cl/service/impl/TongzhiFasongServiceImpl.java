package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.TongzhijiluService;
import com.cl.service.TongzhiFasongService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知发送服务实现类
 */
@Service("tongzhiFasongService")
public class TongzhiFasongServiceImpl implements TongzhiFasongService {

    private static final Logger logger = LoggerFactory.getLogger(TongzhiFasongServiceImpl.class);

    // 通知类型常量
    public static final int TONGZHI_YUYUE_CHENGGONG = 1;      // 预约成功通知
    public static final int TONGZHI_JIUZHEN_24H = 2;          // 就诊前24小时提醒
    public static final int TONGZHI_JIUZHEN_1H = 3;           // 就诊前1小时提醒
    public static final int TONGZHI_JIUZHEN_DANGTIAN = 4;     // 就诊当天提醒

    // 发送状态常量
    public static final int FASONG_DAIFASONG = 0;             // 待发送
    public static final int FASONG_CHENGGONG = 1;             // 发送成功
    public static final int FASONG_SHIBAI = 2;                // 发送失败

    // 处理状态常量
    public static final int CHULI_WEICHULI = 0;               // 未处理
    public static final int CHULI_YICHULI = 1;                // 已处理

    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 预约审核通过后，立即创建并发送所有后续通知
     */
    @Override
    @Async
    @Transactional
    public void createAndSendAllNotifications(YishengyuyueEntity yuyue) {
        logger.info("开始为预约 [{}] 创建所有通知", yuyue.getYuyuebianhao());

        try {
            // 1. 创建预约成功通知（立即发送）
            createAndSendNotification(yuyue, TONGZHI_YUYUE_CHENGGONG, new Date());

            // 2. 创建就诊前24小时提醒
            Date jiuzhenTime24h = calculateNotificationTime(yuyue.getYuyueshijian(), -24);
            createAndSendNotification(yuyue, TONGZHI_JIUZHEN_24H, jiuzhenTime24h);

            // 3. 创建就诊前1小时提醒
            Date jiuzhenTime1h = calculateNotificationTime(yuyue.getYuyueshijian(), -1);
            createAndSendNotification(yuyue, TONGZHI_JIUZHEN_1H, jiuzhenTime1h);

            // 4. 创建就诊当天提醒
            Date jiuzhenTimeDay = calculateNotificationTime(yuyue.getYuyueshijian(), 0);
            createAndSendNotification(yuyue, TONGZHI_JIUZHEN_DANGTIAN, jiuzhenTimeDay);

            logger.info("预约 [{}] 的所有通知创建完成", yuyue.getYuyuebianhao());
        } catch (Exception e) {
            logger.error("为预约 [{}] 创建通知时发生错误: {}", yuyue.getYuyuebianhao(), e.getMessage(), e);
        }
    }

    /**
     * 创建并发送单个通知
     */
    private void createAndSendNotification(YishengyuyueEntity yuyue, int tongzhileixing, Date scheduledTime) {
        try {
            // 创建通知记录
            TongzhijiluEntity tongzhijilu = new TongzhijiluEntity();
            tongzhijilu.setYuyuebianhao(yuyue.getYuyuebianhao());
            tongzhijilu.setTongzhileixing(tongzhileixing);
            tongzhijilu.setTongzhileixingmingcheng(getNotificationTypeName(tongzhileixing));
            tongzhijilu.setZhanghao(yuyue.getZhanghao());
            tongzhijilu.setShouji(yuyue.getShouji());
            tongzhijilu.setYishengzhanghao(yuyue.getYishengzhanghao());
            tongzhijilu.setJiuzhenshijian(yuyue.getYuyueshijian());
            tongzhijilu.setTongzhineirong(generateNotificationContent(tongzhileixing, yuyue));
            tongzhijilu.setFasongzhuangtai(FASONG_DAIFASONG);
            tongzhijilu.setChongshicishu(0);
            tongzhijilu.setZuidachongshicishu(MAX_RETRY_COUNT);
            tongzhijilu.setChulizhuangtai(CHULI_WEICHULI);

            // 保存到数据库
            tongzhijiluService.insert(tongzhijilu);

            // 立即尝试发送通知
            boolean success = sendNotification(tongzhijilu);

            if (success) {
                logger.info("通知 [{}] 发送成功", tongzhijilu.getTongzhileixingmingcheng());
            } else {
                logger.warn("通知 [{}] 发送失败，已记录待重试", tongzhijilu.getTongzhileixingmingcheng());
            }

        } catch (Exception e) {
            logger.error("创建通知时发生错误: {}", e.getMessage(), e);
        }
    }

    /**
     * 计算通知发送时间
     */
    private Date calculateNotificationTime(Date jiuzhenTime, int hoursBefore) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(jiuzhenTime);
        calendar.add(Calendar.HOUR_OF_DAY, hoursBefore);
        return calendar.getTime();
    }

    /**
     * 发送单个通知
     */
    @Override
    public boolean sendNotification(TongzhijiluEntity tongzhijilu) {
        try {
            // 模拟发送通知（实际项目中这里可以集成短信、邮件、推送等服务）
            boolean sendSuccess = doSendNotification(tongzhijilu);

            if (sendSuccess) {
                // 更新发送成功状态
                tongzhijilu.setFasongzhuangtai(FASONG_CHENGGONG);
                tongzhijilu.setFasongshijian(new Date());
                tongzhijilu.setShibaiyuanyin(null);
            } else {
                // 更新发送失败状态
                tongzhijilu.setFasongzhuangtai(FASONG_SHIBAI);
                tongzhijilu.setShibaiyuanyin("通知发送失败，可能是网络原因或服务异常");
            }

            tongzhijiluService.updateById(tongzhijilu);
            return sendSuccess;

        } catch (Exception e) {
            logger.error("发送通知时发生错误: {}", e.getMessage(), e);
            // 更新发送失败状态
            tongzhijilu.setFasongzhuangtai(FASONG_SHIBAI);
            tongzhijilu.setShibaiyuanyin("发送异常: " + e.getMessage());
            tongzhijiluService.updateById(tongzhijilu);
            return false;
        }
    }

    /**
     * 实际执行通知发送（模拟实现）
     * 实际项目中可以替换为真实的短信、邮件、推送服务
     */
    private boolean doSendNotification(TongzhijiluEntity tongzhijilu) {
        // 这里模拟通知发送，实际项目中应该调用短信网关、邮件服务等
        // 为了演示，我们假设90%的概率发送成功
        double random = Math.random();

        // 模拟发送延迟
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 模拟发送结果（90%成功率）
        boolean success = random > 0.1;

        if (success) {
            logger.info("通知已发送至用户 [{}]，类型: {}",
                    tongzhijilu.getZhanghao(),
                    tongzhijilu.getTongzhileixingmingcheng());
        } else {
            logger.warn("通知发送失败，用户: [{}]，类型: {}",
                    tongzhijilu.getZhanghao(),
                    tongzhijilu.getTongzhileixingmingcheng());
        }

        return success;
    }

    /**
     * 重试发送失败的通知
     */
    @Override
    public boolean retryFailedNotification(Long id) {
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        if (tongzhijilu == null) {
            logger.error("通知记录不存在: {}", id);
            return false;
        }

        if (tongzhijilu.getFasongzhuangtai() != FASONG_SHIBAI) {
            logger.warn("通知 [{}] 不是失败状态，无需重试", id);
            return false;
        }

        if (tongzhijilu.getChongshicishu() >= tongzhijilu.getZuidachongshicishu()) {
            logger.warn("通知 [{}] 已达到最大重试次数", id);
            return false;
        }

        // 增加重试次数
        tongzhijilu.setChongshicishu(tongzhijilu.getChongshicishu() + 1);
        tongzhijilu.setFasongzhuangtai(FASONG_DAIFASONG);
        tongzhijilu.setShibaiyuanyin(null);
        tongzhijiluService.updateById(tongzhijilu);

        // 重新发送
        return sendNotification(tongzhijilu);
    }

    /**
     * 批量重试发送失败的通知
     */
    @Override
    public int retryFailedNotifications(List<Long> ids) {
        int successCount = 0;
        for (Long id : ids) {
            if (retryFailedNotification(id)) {
                successCount++;
            }
        }
        return successCount;
    }

    /**
     * 获取发送失败的通知列表
     */
    @Override
    public List<TongzhijiluEntity> getFailedNotifications() {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", FASONG_SHIBAI);
        wrapper.lt("chongshicishu", MAX_RETRY_COUNT);
        return tongzhijiluService.selectList(wrapper);
    }

    /**
     * 自动重试所有失败的通知（定时任务调用）
     */
    @Override
    public void autoRetryFailedNotifications() {
        logger.info("开始自动重试失败的通知...");
        List<TongzhijiluEntity> failedList = getFailedNotifications();

        if (failedList.isEmpty()) {
            logger.info("没有需要重试的失败通知");
            return;
        }

        logger.info("发现 [{}] 条失败的通知需要重试", failedList.size());

        int successCount = 0;
        for (TongzhijiluEntity tongzhijilu : failedList) {
            if (retryFailedNotification(tongzhijilu.getId())) {
                successCount++;
            }
        }

        logger.info("自动重试完成，成功: [{}]，失败: [{}]", successCount, failedList.size() - successCount);
    }

    /**
     * 生成通知内容
     */
    @Override
    public String generateNotificationContent(int tongzhileixing, YishengyuyueEntity yuyue) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm");
        String jiuzhenTime = sdf.format(yuyue.getYuyueshijian());

        switch (tongzhileixing) {
            case TONGZHI_YUYUE_CHENGGONG:
                return String.format("【预约成功】尊敬的%s，您已成功预约%s医生，就诊时间为%s，请准时前往。",
                        yuyue.getZhanghao(), yuyue.getYishengzhanghao(), jiuzhenTime);

            case TONGZHI_JIUZHEN_24H:
                return String.format("【就诊提醒】尊敬的%s，您预约的%s医生就诊将在24小时后（%s）开始，请提前做好准备。",
                        yuyue.getZhanghao(), yuyue.getYishengzhanghao(), jiuzhenTime);

            case TONGZHI_JIUZHEN_1H:
                return String.format("【就诊提醒】尊敬的%s，您预约的%s医生就诊将在1小时后（%s）开始，请尽快前往医院。",
                        yuyue.getZhanghao(), yuyue.getYishengzhanghao(), jiuzhenTime);

            case TONGZHI_JIUZHEN_DANGTIAN:
                return String.format("【就诊提醒】尊敬的%s，您预约的%s医生就诊今天（%s）开始，请携带相关证件准时就诊。",
                        yuyue.getZhanghao(), yuyue.getYishengzhanghao(), jiuzhenTime);

            default:
                return "【系统通知】您有一条新的就诊通知。";
        }
    }

    /**
     * 获取通知类型名称
     */
    @Override
    public String getNotificationTypeName(int tongzhileixing) {
        switch (tongzhileixing) {
            case TONGZHI_YUYUE_CHENGGONG:
                return "预约成功通知";
            case TONGZHI_JIUZHEN_24H:
                return "就诊前24小时提醒";
            case TONGZHI_JIUZHEN_1H:
                return "就诊前1小时提醒";
            case TONGZHI_JIUZHEN_DANGTIAN:
                return "就诊当天提醒";
            default:
                return "未知类型";
        }
    }
}
