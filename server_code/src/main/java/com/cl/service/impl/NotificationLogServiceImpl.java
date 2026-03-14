package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.Date;
import java.util.Calendar;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;

import com.cl.dao.NotificationLogDao;
import com.cl.entity.NotificationLogEntity;
import com.cl.service.NotificationLogService;
import com.cl.entity.view.NotificationLogView;

@Service("notificationLogService")
public class NotificationLogServiceImpl extends ServiceImpl<NotificationLogDao, NotificationLogEntity> implements NotificationLogService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<NotificationLogEntity> page = this.selectPage(
                new Query<NotificationLogEntity>(params).getPage(),
                new EntityWrapper<NotificationLogEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
    public PageUtils queryPage(Map<String, Object> params, Wrapper<NotificationLogEntity> wrapper) {
        Page<NotificationLogView> page = new Query<NotificationLogView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page, wrapper));
        PageUtils pageUtil = new PageUtils(page);
        return pageUtil;
    }
    
    @Override
    public List<NotificationLogView> selectListView(Wrapper<NotificationLogEntity> wrapper) {
        return baseMapper.selectListView(wrapper);
    }

    @Override
    public NotificationLogView selectView(Wrapper<NotificationLogEntity> wrapper) {
        return baseMapper.selectView(wrapper);
    }

    @Override
    public void saveNotificationLog(String notificationId, String type, String account, String phone, String name, String content, Date scheduledTime) {
        NotificationLogEntity log = new NotificationLogEntity();
        log.setNotificationId(notificationId);
        log.setNotificationType(type);
        log.setRecipientAccount(account);
        log.setRecipientPhone(phone);
        log.setRecipientName(name);
        log.setContent(content);
        log.setSendStatus(0);
        log.setRetryCount(0);
        log.setScheduledTime(scheduledTime);
        log.setAddtime(new Date());
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(scheduledTime);
        calendar.add(Calendar.MINUTE, -30);
        log.setNextRetryTime(calendar.getTime());
        
        this.insert(log);
    }

    @Override
    public void updateNotificationStatus(String notificationId, boolean success, String failReason) {
        EntityWrapper<NotificationLogEntity> ew = new EntityWrapper<>();
        ew.eq("notification_id", notificationId);
        NotificationLogEntity log = this.selectOne(ew);
        
        if (log != null) {
            if (success) {
                log.setSendStatus(1);
                log.setSendTime(new Date());
                log.setFailReason(null);
            } else {
                int retryCount = log.getRetryCount() != null ? log.getRetryCount() : 0;
                log.setRetryCount(retryCount + 1);
                log.setFailReason(failReason);
                
                if (retryCount >= 3) {
                    log.setSendStatus(-1);
                } else {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(new Date());
                    calendar.add(Calendar.MINUTE, 10 * (retryCount + 1));
                    log.setNextRetryTime(calendar.getTime());
                }
            }
            this.updateById(log);
        }
    }

    @Override
    public List<NotificationLogEntity> getFailedNotificationsNeedRetry() {
        EntityWrapper<NotificationLogEntity> ew = new EntityWrapper<>();
        ew.eq("send_status", 0);
        ew.le("next_retry_time", new Date());
        ew.lt("retry_count", 3);
        ew.orderBy("next_retry_time", true);
        return this.selectList(ew);
    }

    @Override
    public void markAsPermanentFailure(String notificationId, String reason) {
        EntityWrapper<NotificationLogEntity> ew = new EntityWrapper<>();
        ew.eq("notification_id", notificationId);
        NotificationLogEntity log = this.selectOne(ew);
        
        if (log != null) {
            log.setSendStatus(-1);
            log.setFailReason(reason);
            log.setRetryCount(999);
            this.updateById(log);
        }
    }
}
