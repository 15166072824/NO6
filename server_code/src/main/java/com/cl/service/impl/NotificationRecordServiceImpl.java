package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.dao.NotificationRecordDao;
import com.cl.entity.NotificationRecordEntity;
import com.cl.service.NotificationRecordService;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service("notificationRecordService")
public class NotificationRecordServiceImpl extends ServiceImpl<NotificationRecordDao, NotificationRecordEntity> implements NotificationRecordService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<NotificationRecordEntity> page = this.selectPage(
                new Query<NotificationRecordEntity>(params).getPage(),
                new EntityWrapper<NotificationRecordEntity>()
        );
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, Wrapper<NotificationRecordEntity> wrapper) {
        Page<NotificationRecordEntity> page = new Query<NotificationRecordEntity>(params).getPage();
        page.setRecords(baseMapper.selectPage(page, wrapper).getRecords());
        return new PageUtils(page);
    }
}
