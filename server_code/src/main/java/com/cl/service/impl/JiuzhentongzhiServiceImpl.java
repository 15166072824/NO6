package com.cl.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Map;
import java.util.List;
import java.util.Date;
import java.util.UUID;
import java.util.Calendar;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;


import com.cl.dao.JiuzhentongzhiDao;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.entity.view.JiuzhentongzhiView;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
	public void createAndSendAllNotifications(YishengyuyueEntity yuyue) {
	    String[] notificationTypes = {"预约成功提醒", "就诊前1天提醒", "就诊当天提醒"};
	    
	    for (String type : notificationTypes) {
	        JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
	        tongzhi.setTongzhibianhao("TZ" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
	        tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
	        tongzhi.setDianhua(yuyue.getDianhua());
	        tongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
	        tongzhi.setTongzhishijian(new Date());
	        tongzhi.setZhanghao(yuyue.getZhanghao());
	        tongzhi.setShouji(yuyue.getShouji());
	        tongzhi.setTongzhileixing(type);
	        tongzhi.setFasongzhuangtai("待发送");
	        tongzhi.setChongcicishu(0);
	        tongzhi.setAddtime(new Date());
	        
	        StringBuilder beizhu = new StringBuilder();
	        beizhu.append("尊敬的用户，您好！");
	        if ("预约成功提醒".equals(type)) {
	            beizhu.append("恭喜您预约成功！就诊时间：").append(yuyue.getYuyueshijian());
	        } else if ("就诊前1天提醒".equals(type)) {
	            beizhu.append("明天就是您的就诊日期了，请记得准时就诊！");
	        } else if ("就诊当天提醒".equals(type)) {
	            beizhu.append("今天是您的就诊日期，请准时到达医院就诊！");
	        }
	        tongzhi.setTongzhibeizhu(beizhu.toString());
	        
	        this.insert(tongzhi);
	        
	        boolean sendResult = sendNotification(tongzhi);
	        
	        if (sendResult) {
	            tongzhi.setFasongzhuangtai("发送成功");
	            logger.info("通知发送成功：" + type + "，用户：" + yuyue.getZhanghao());
	        } else {
	            tongzhi.setFasongzhuangtai("发送失败");
	            tongzhi.setShibaiyuanyin("短信网关连接超时");
	            logger.error("通知发送失败：" + type + "，用户：" + yuyue.getZhanghao());
	        }
	        tongzhi.setZuihoufasongshijian(new Date());
	        this.updateById(tongzhi);
	    }
	}
	
	@Override
	public boolean sendNotification(JiuzhentongzhiEntity tongzhi) {
	    try {
	        logger.info("正在发送通知：" + tongzhi.getTongzhileixing() + " 到手机：" + tongzhi.getShouji());
	        logger.info("通知内容：" + tongzhi.getTongzhibeizhu());
	        
	        sendSMSSimulate(tongzhi.getShouji(), tongzhi.getTongzhibeizhu());
	        
	        return true;
	    } catch (Exception e) {
	        logger.error("发送通知失败", e);
	        return false;
	    }
	}
	
	private void sendSMSSimulate(String phone, String content) {
	    logger.info("【模拟短信发送】手机号：" + phone + "，内容：" + content);
	}
	
	@Override
	public void retryFailedNotifications() {
	    EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
	    wrapper.eq("fasongzhuangtai", "发送失败");
	    wrapper.lt("chongcicishu", MAX_RETRY_COUNT);
	    
	    List<JiuzhentongzhiEntity> failedList = this.selectList(wrapper);
	    
	    for (JiuzhentongzhiEntity tongzhi : failedList) {
	        logger.info("重试发送通知：" + tongzhi.getId());
	        
	        boolean result = sendNotification(tongzhi);
	        tongzhi.setChongcicishu(tongzhi.getChongcicishu() + 1);
	        tongzhi.setZuihoufasongshijian(new Date());
	        
	        if (result) {
	            tongzhi.setFasongzhuangtai("发送成功");
	            tongzhi.setShibaiyuanyin("");
	            logger.info("重试发送成功，通知ID：" + tongzhi.getId());
	        } else {
	            if (tongzhi.getChongcicishu() >= MAX_RETRY_COUNT) {
	                tongzhi.setFasongzhuangtai("发送失败-需人工处理");
	            }
	            tongzhi.setShibaiyuanyin("重试" + tongzhi.getChongcicishu() + "次仍失败");
	            logger.warn("重试发送失败，通知ID：" + tongzhi.getId() + "，重试次数：" + tongzhi.getChongcicishu());
	        }
	        
	        this.updateById(tongzhi);
	    }
	}
	
	@Override
	public void processNotificationManually(Long id) {
	    JiuzhentongzhiEntity tongzhi = this.selectById(id);
	    if (tongzhi != null) {
	        tongzhi.setFasongzhuangtai("已人工处理");
	        tongzhi.setZuihoufasongshijian(new Date());
	        this.updateById(tongzhi);
	        logger.info("人工处理通知：" + id);
	    }
	}
	


}
