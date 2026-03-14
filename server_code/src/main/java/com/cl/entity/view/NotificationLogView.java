package com.cl.entity.view;

import com.cl.entity.NotificationLogEntity;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.mapper.Wrapper;

public class NotificationLogView extends NotificationLogEntity {
    public NotificationLogView() {
    }

    public NotificationLogView(NotificationLogEntity entity) {
        if (entity != null) {
            try {
                org.apache.commons.beanutils.BeanUtils.copyProperties(this, entity);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
