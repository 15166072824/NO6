package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.entity.NotificationRecordEntity;
import com.cl.utils.PageUtils;

import java.util.Map;

public interface NotificationRecordService extends IService<NotificationRecordEntity> {
    PageUtils queryPage(Map<String, Object> params);
    PageUtils queryPage(Map<String, Object> params, Wrapper<NotificationRecordEntity> wrapper);
}
