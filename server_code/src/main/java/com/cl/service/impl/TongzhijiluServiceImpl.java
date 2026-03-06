package com.cl.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Map;
import java.util.List;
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
    public void createNotificationsForAppointment(String yuyuebianhao, String zhanghao, String shouji,
                                                  String yishengzhanghao, Date yuyueshijian) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        // 1. 预约成功通知 - 立即创建并发送
        TongzhijiluEntity successNotify = new TongzhijiluEntity();
        successNotify.setYuyuebianhao(yuyuebianhao);
        successNotify.setTongzhileixing(1);
        successNotify.setZhanghao(zhanghao);
        successNotify.setShouji(shouji);
        successNotify.setYishengzhanghao(yishengzhanghao);
        successNotify.setJiuzhenshijian(yuyueshijian);
        successNotify.setJihuatongzhishijian(new Date());
        successNotify.setFasongzhuangtai(0);
        successNotify.setJieshouzhuangtai(0);
        successNotify.setChongshicishu(0);
        successNotify.setChulizhuangtai(0);
        successNotify.setTongzhineirong("您的预约已成功！就诊时间：" + sdf.format(yuyueshijian) +
                "，医生：" + yishengzhanghao + "，请准时就诊。");
        this.insert(successNotify);

        // 立即执行发送
        sendNotification(successNotify);

        // 2. 就诊前一天提醒 - 立即创建并发送
        Calendar oneDayBefore = Calendar.getInstance();
        oneDayBefore.setTime(yuyueshijian);
        oneDayBefore.add(Calendar.DAY_OF_MONTH, -1);

        TongzhijiluEntity oneDayNotify = new TongzhijiluEntity();
        oneDayNotify.setYuyuebianhao(yuyuebianhao);
        oneDayNotify.setTongzhileixing(2);
        oneDayNotify.setZhanghao(zhanghao);
        oneDayNotify.setShouji(shouji);
        oneDayNotify.setYishengzhanghao(yishengzhanghao);
        oneDayNotify.setJiuzhenshijian(yuyueshijian);
        oneDayNotify.setJihuatongzhishijian(oneDayBefore.getTime());
        oneDayNotify.setFasongzhuangtai(0);
        oneDayNotify.setJieshouzhuangtai(0);
        oneDayNotify.setChongshicishu(0);
        oneDayNotify.setChulizhuangtai(0);
        oneDayNotify.setTongzhineirong("提醒：您明天有就诊预约，就诊时间：" + sdf.format(yuyueshijian) +
                "，医生：" + yishengzhanghao + "，请提前做好准备。");
        this.insert(oneDayNotify);

        // 立即执行发送（不再判断时间）
        sendNotification(oneDayNotify);

        // 3. 就诊前一小时提醒 - 立即创建并发送
        Calendar oneHourBefore = Calendar.getInstance();
        oneHourBefore.setTime(yuyueshijian);
        oneHourBefore.add(Calendar.HOUR_OF_DAY, -1);

        TongzhijiluEntity oneHourNotify = new TongzhijiluEntity();
        oneHourNotify.setYuyuebianhao(yuyuebianhao);
        oneHourNotify.setTongzhileixing(3);
        oneHourNotify.setZhanghao(zhanghao);
        oneHourNotify.setShouji(shouji);
        oneHourNotify.setYishengzhanghao(yishengzhanghao);
        oneHourNotify.setJiuzhenshijian(yuyueshijian);
        oneHourNotify.setJihuatongzhishijian(oneHourBefore.getTime());
        oneHourNotify.setFasongzhuangtai(0);
        oneHourNotify.setJieshouzhuangtai(0);
        oneHourNotify.setChongshicishu(0);
        oneHourNotify.setChulizhuangtai(0);
        oneHourNotify.setTongzhineirong("提醒：您一小时后有就诊预约，就诊时间：" + sdf.format(yuyueshijian) +
                "，医生：" + yishengzhanghao + "，请尽快前往医院。");
        this.insert(oneHourNotify);

        // 立即执行发送（不再判断时间）
        sendNotification(oneHourNotify);
    }

    /**
     * 发送通知（模拟短信/站内信发送）
     */
    private boolean sendNotification(TongzhijiluEntity notification) {
        try {
            // 模拟发送逻辑
            // 实际项目中这里调用短信接口或推送服务
            boolean sendSuccess = simulateSendMessage(notification);
            
            if (sendSuccess) {
                notification.setFasongzhuangtai(1);
                notification.setShijifasongshijian(new Date());
                notification.setJieshouzhuangtai(1);
            } else {
                notification.setFasongzhuangtai(2);
                notification.setShibaiyuanyin("发送服务暂时不可用");
                notification.setChongshicishu(notification.getChongshicishu() + 1);
            }
            
            this.updateById(notification);
            return sendSuccess;
            
        } catch (Exception e) {
            notification.setFasongzhuangtai(2);
            notification.setShibaiyuanyin(e.getMessage());
            notification.setChongshicishu(notification.getChongshicishu() + 1);
            this.updateById(notification);
            return false;
        }
    }
    
    /**
     * 模拟发送消息
     * 实际项目中替换为真实的短信/推送接口
     */
    private boolean simulateSendMessage(TongzhijiluEntity notification) {
        // 模拟90%成功率
        return Math.random() > 0.1;
    }

    @Override
    public boolean retrySendNotification(Long id) {
        TongzhijiluEntity notification = this.selectById(id);
        if (notification == null) {
            return false;
        }
        
        // 最多重试3次
        if (notification.getChongshicishu() >= 3) {
            notification.setShibaiyuanyin("已超过最大重试次数");
            this.updateById(notification);
            return false;
        }
        
        return sendNotification(notification);
    }

    @Override
    public boolean handleNotification(Long id, String beizhu) {
        TongzhijiluEntity notification = this.selectById(id);
        if (notification == null) {
            return false;
        }
        
        notification.setChulizhuangtai(1);
        notification.setChulibeizhu(beizhu);
        notification.setChulishijian(new Date());
        
        return this.updateById(notification);
    }
}
