package com.cl.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Map;
import java.util.List;
import java.util.Date;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;

import com.cl.dao.YishengyuyueDao;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.YishengyuyueService;
import com.cl.entity.view.YishengyuyueView;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;

@Service("yishengyuyueService")
public class YishengyuyueServiceImpl extends ServiceImpl<YishengyuyueDao, YishengyuyueEntity> implements YishengyuyueService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
     
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<YishengyuyueEntity> page = this.selectPage(
                new Query<YishengyuyueEntity>(params).getPage(),
                new EntityWrapper<YishengyuyueEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
	  Page<YishengyuyueView> page =new Query<YishengyuyueView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page,wrapper));
     	PageUtils pageUtil = new PageUtils(page);
     	return pageUtil;
  	}
    
	@Override
	public List<YishengyuyueView> selectListView(Wrapper<YishengyuyueEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public YishengyuyueView selectView(Wrapper<YishengyuyueEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}
	
	@Override
    public boolean insert(YishengyuyueEntity entity) {
        boolean result = super.insert(entity);
        if (result) {
            // 预约成功后立即发送所有后续提醒
            sendAllNotifications(entity);
        }
        return result;
    }
    
    private void sendAllNotifications(YishengyuyueEntity entity) {
        // 创建就诊通知
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao(String.valueOf(System.currentTimeMillis()));
        notification.setYishengzhanghao(entity.getYishengzhanghao());
        notification.setDianhua(entity.getDianhua());
        notification.setJiuzhenshijian(entity.getYuyueshijian());
        notification.setTongzhishijian(new Date());
        notification.setZhanghao(entity.getZhanghao());
        notification.setShouji(entity.getShouji());
        notification.setTongzhibeizhu("预约成功提醒：您已成功预约医生，就诊时间为" + entity.getYuyueshijian());
        notification.setSendStatus("pending");
        notification.setRetryCount(0);
        
        // 保存通知
        jiuzhentongzhiService.insert(notification);
        
        // 发送通知
        boolean sendSuccess = sendNotification(notification);
        
        // 更新通知状态
        if (sendSuccess) {
            notification.setSendStatus("success");
        } else {
            notification.setSendStatus("failed");
            notification.setRetryCount(notification.getRetryCount() + 1);
            // 这里可以添加异步重试逻辑
        }
        jiuzhentongzhiService.updateById(notification);
    }
    
    private boolean sendNotification(JiuzhentongzhiEntity notification) {
        try {
            // 模拟发送通知的逻辑，比如短信、邮件等
            // 这里可以添加实际的发送逻辑
            System.out.println("发送通知：" + notification.getTongzhibeizhu() + " 到 " + notification.getShouji());
            // 模拟发送成功
            return true;
        } catch (Exception e) {
            System.err.println("发送通知失败：" + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }




}
