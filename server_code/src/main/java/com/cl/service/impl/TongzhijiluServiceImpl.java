package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Date;
import java.util.Calendar;
import java.text.SimpleDateFormat;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;

import com.cl.dao.TongzhijiluDao;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.TongzhijiluService;
import com.cl.entity.view.TongzhijiluView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Service("tongzhijiluService")
public class TongzhijiluServiceImpl extends ServiceImpl<TongzhijiluDao, TongzhijiluEntity> implements TongzhijiluService {

    @Autowired
    private TongzhijiluDao tongzhijiluDao;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TongzhijiluEntity> page = this.selectPage(
                new Query<TongzhijiluEntity>(params).getPage(),
                new EntityWrapper<TongzhijiluEntity>()
        );
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper) {
        Page<TongzhijiluView> page = new Query<TongzhijiluView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page, wrapper));
        PageUtils pageUtil = new PageUtils(page);
        return pageUtil;
    }

    @Override
    public List<TongzhijiluView> selectListView(Wrapper<TongzhijiluEntity> wrapper) {
        return baseMapper.selectListView(wrapper);
    }

    @Override
    public TongzhijiluView selectView(Wrapper<TongzhijiluEntity> wrapper) {
        return baseMapper.selectView(wrapper);
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }

    @Override
    public List<TongzhijiluEntity> selectRetryList(Integer maxRetryCount) {
        return tongzhijiluDao.selectRetryList(maxRetryCount);
    }

    @Override
    public List<TongzhijiluEntity> selectByYuyuebianhao(String yuyuebianhao) {
        return tongzhijiluDao.selectByYuyuebianhao(yuyuebianhao);
    }

    @Override
    @Transactional
    public void createAppointmentNotifications(String yuyuebianhao, String zhanghao, String shouji,
                                               String yishengzhanghao, String yishengxingming,
                                               Date yuyueshijian) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String formattedTime = sdf.format(yuyueshijian);

        // 1. 预约成功通知（立即发送）
        TongzhijiluEntity successNotification = new TongzhijiluEntity<>();
        successNotification.setYuyuebianhao(yuyuebianhao);
        successNotification.setTongzhileixing(1);
        successNotification.setTongzhineirong(String.format("预约成功！您已成功预约%s医生，就诊时间为%s，请准时就诊。",
                yishengxingming != null ? yishengxingming : yishengzhanghao, formattedTime));
        successNotification.setZhanghao(zhanghao);
        successNotification.setShouji(shouji);
        successNotification.setFasongzhuangtai(0);
        successNotification.setChongshicishu(0);
        successNotification.setYuyueshijian(yuyueshijian);
        successNotification.setYishengzhanghao(yishengzhanghao);
        successNotification.setYishengxingming(yishengxingming);
        this.insert(successNotification);

        // 2. 就诊前一天提醒
        TongzhijiluEntity oneDayBefore = new TongzhijiluEntity<>();
        oneDayBefore.setYuyuebianhao(yuyuebianhao);
        oneDayBefore.setTongzhileixing(2);
        oneDayBefore.setTongzhineirong(String.format("就诊提醒：您明天（%s）有预约就诊，医生：%s，请提前做好准备。",
                formattedTime.split(" ")[0], yishengxingming != null ? yishengxingming : yishengzhanghao));
        oneDayBefore.setZhanghao(zhanghao);
        oneDayBefore.setShouji(shouji);
        oneDayBefore.setFasongzhuangtai(0);
        oneDayBefore.setChongshicishu(0);
        oneDayBefore.setYuyueshijian(yuyueshijian);
        oneDayBefore.setYishengzhanghao(yishengzhanghao);
        oneDayBefore.setYishengxingming(yishengxingming);
        this.insert(oneDayBefore);

        // 3. 就诊当天提醒
        TongzhijiluEntity sameDay = new TongzhijiluEntity<>();
        sameDay.setYuyuebianhao(yuyuebianhao);
        sameDay.setTongzhileixing(3);
        sameDay.setTongzhineirong(String.format("就诊提醒：您今天（%s）有预约就诊，医生：%s，请准时到达。",
                formattedTime, yishengxingming != null ? yishengxingming : yishengzhanghao));
        sameDay.setZhanghao(zhanghao);
        sameDay.setShouji(shouji);
        sameDay.setFasongzhuangtai(0);
        sameDay.setChongshicishu(0);
        sameDay.setYuyueshijian(yuyueshijian);
        sameDay.setYishengzhanghao(yishengzhanghao);
        sameDay.setYishengxingming(yishengxingming);
        this.insert(sameDay);

        // 4. 就诊前一小时提醒
        TongzhijiluEntity oneHourBefore = new TongzhijiluEntity<>();
        oneHourBefore.setYuyuebianhao(yuyuebianhao);
        oneHourBefore.setTongzhileixing(4);
        oneHourBefore.setTongzhineirong(String.format("就诊提醒：您在一小时后（%s）有预约就诊，医生：%s，请尽快前往医院。",
                formattedTime, yishengxingming != null ? yishengxingming : yishengzhanghao));
        oneHourBefore.setZhanghao(zhanghao);
        oneHourBefore.setShouji(shouji);
        oneHourBefore.setFasongzhuangtai(0);
        oneHourBefore.setChongshicishu(0);
        oneHourBefore.setYuyueshijian(yuyueshijian);
        oneHourBefore.setYishengzhanghao(yishengzhanghao);
        oneHourBefore.setYishengxingming(yishengxingming);
        this.insert(oneHourBefore);

        // 立即发送预约成功通知
        this.sendNotification(successNotification);
    }

    @Override
    public boolean sendNotification(TongzhijiluEntity notification) {
        try {
            // 模拟发送通知（实际项目中这里调用短信接口或推送服务）
            boolean sendSuccess = simulateSendSMS(notification.getShouji(), notification.getTongzhineirong());

            if (sendSuccess) {
                notification.setFasongzhuangtai(1);
                notification.setFasongshijian(new Date());
                notification.setShibaiyuanyin(null);
            } else {
                notification.setFasongzhuangtai(2);
                notification.setShibaiyuanyin("短信发送失败");
            }

            this.updateById(notification);
            return sendSuccess;
        } catch (Exception e) {
            notification.setFasongzhuangtai(2);
            notification.setShibaiyuanyin(e.getMessage());
            this.updateById(notification);
            return false;
        }
    }

    /**
     * 模拟发送短信（实际项目中替换为真实的短信接口）
     */
    private boolean simulateSendSMS(String phone, String content) {
        // 模拟发送，实际项目中调用短信服务商接口
        // 例如：阿里云短信、腾讯云短信等
        System.out.println("发送短信到：" + phone + "，内容：" + content);
        // 模拟成功率95%
        return Math.random() > 0.05;
    }

    @Override
    @Transactional
    public void retryFailedNotifications() {
        // 查询发送失败且重试次数小于3次的通知
        List<TongzhijiluEntity> failedList = this.selectRetryList(3);

        for (TongzhijiluEntity notification : failedList) {
            // 增加重试次数
            notification.setChongshicishu(notification.getChongshicishu() + 1);
            // 重新发送
            this.sendNotification(notification);
        }
    }

    @Override
    @Transactional
    public boolean manualRetry(Long id) {
        TongzhijiluEntity notification = this.selectById(id);
        if (notification == null) {
            return false;
        }

        // 重置状态为待发送
        notification.setFasongzhuangtai(0);
        notification.setChongshicishu(notification.getChongshicishu() + 1);
        notification.setShibaiyuanyin(null);
        this.updateById(notification);

        // 重新发送
        return this.sendNotification(notification);
    }
}
