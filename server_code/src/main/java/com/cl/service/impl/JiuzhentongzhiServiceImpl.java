package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;


import com.cl.dao.JiuzhentongzhiDao;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.entity.view.JiuzhentongzhiView;

@Service("jiuzhentongzhiService")
public class JiuzhentongzhiServiceImpl extends ServiceImpl<JiuzhentongzhiDao, JiuzhentongzhiEntity> implements JiuzhentongzhiService {

    private static final Logger logger = LoggerFactory.getLogger(JiuzhentongzhiServiceImpl.class);
    private static final int MAX_RETRY_COUNT = 3;

     	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<JiuzhentongzhiEntity> page = this.selectPage(
                new Query<JiuzhentongzhiEntity>(params).getPage(),
                new EntityWrapper<JiuzhentongzhiEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<JiuzhentongzhiEntity> wrapper) {
	  Page<JiuzhentongzhiView> page =new Query<JiuzhentongzhiView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page,wrapper));
    	PageUtils pageUtil = new PageUtils(page);
    	return pageUtil;
 	}
    
	@Override
	public List<JiuzhentongzhiView> selectListView(Wrapper<JiuzhentongzhiEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public JiuzhentongzhiView selectView(Wrapper<JiuzhentongzhiEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}
    
    @Override
    public boolean sendNotification(JiuzhentongzhiEntity entity) {
        boolean success = false;
        try {
            // 这里实现实际的通知发送逻辑，例如发送短信、邮件等
            // 假设这里是发送短信
            logger.info("发送通知给用户: {}", entity.getZhanghao());
            
            // 模拟通知发送
            // TODO: 替换为实际的通知发送代码
            Thread.sleep(100);
            
            // 假设发送成功
            success = true;
            
            // 更新通知状态为发送成功
            entity.setTongzhizhuangtai(1); // 1: 发送成功
            entity.setCuowuxinxi(null);
        } catch (Exception e) {
            logger.error("发送通知失败，ID: {}", entity.getId(), e);
            
            // 更新通知状态为发送失败
            entity.setTongzhizhuangtai(2); // 2: 发送失败
            entity.setChongshishu(entity.getChongshishu() == null ? 1 : entity.getChongshishu() + 1);
            entity.setZuichongshishijian(new Date());
            entity.setCuowuxinxi(e.getMessage());
        } finally {
            // 保存更新后的通知记录
            this.updateById(entity);
        }
        return success;
    }
    
    @Override
    public void sendNotifications(List<JiuzhentongzhiEntity> entities) {
        for (JiuzhentongzhiEntity entity : entities) {
            sendNotification(entity);
        }
    }
    
    @Override
    public void retryFailedNotifications() {
        // 查询所有发送失败且重试次数未达上限的通知
        List<JiuzhentongzhiEntity> failedNotifications = this.selectList(
            new EntityWrapper<JiuzhentongzhiEntity>()
                .eq("tongzhizhuangtai", 2) // 2: 发送失败
                .lt("chongshishu", MAX_RETRY_COUNT)
        );
        
        // 重试发送
        for (JiuzhentongzhiEntity entity : failedNotifications) {
            sendNotification(entity);
        }
    }
    
    @Override
    public boolean retryNotification(Long id) {
        JiuzhentongzhiEntity entity = this.selectById(id);
        if (entity == null) {
            return false;
        }
        
        // 检查是否可以重试
        if (entity.getTongzhizhuangtai() != 2) { // 不是发送失败状态
            return false;
        }
        
        if (entity.getChongshishu() != null && entity.getChongshishu() >= MAX_RETRY_COUNT) {
            return false;
        }
        
        return sendNotification(entity);
    }
	


}
