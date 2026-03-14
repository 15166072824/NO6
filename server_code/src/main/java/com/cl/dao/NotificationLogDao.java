package com.cl.dao;

import com.cl.entity.NotificationLogEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.cl.entity.view.NotificationLogView;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;

import java.util.List;
import java.util.Map;

public interface NotificationLogDao extends BaseMapper<NotificationLogEntity> {
    List<NotificationLogView> selectListView(Wrapper<NotificationLogEntity> wrapper);
    
    List<NotificationLogView> selectView(@Param("ew") Wrapper<NotificationLogEntity> wrapper);
    
    Page<NotificationLogView> selectListView(Page page, @Param("ew") Wrapper<NotificationLogEntity> wrapper);
    
    List<Map<String, Object>> selectValue(@Param("ew") Wrapper<NotificationLogEntity> wrapper);
}
