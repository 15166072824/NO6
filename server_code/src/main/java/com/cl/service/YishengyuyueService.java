package com.cl.service;

import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.YishengyuyueEntity;
import java.util.Map;

/**
 * 医生预约 服务类
 */
public interface YishengyuyueService extends IService<YishengyuyueEntity> {

    PageUtils queryPage(Map<String, Object> params);
}
