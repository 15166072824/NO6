package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import java.util.Calendar;
import java.util.Date;

@Service("tongzhijiluService")
public class TongzhijiluServiceImpl extends ServiceImpl<TongzhijiluDao, TongzhijiluEntity> implements TongzhijiluService {

    private static final Logger logger = LoggerFactory.getLogger(TongzhijiluServiceImpl.class);
    private static final int MAX_RETRY_TIMES = 3;
	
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
		  Page<TongzhijiluView> page =new Query<TongzhijiluView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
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
	@Async
	public void sendNotification(TongzhijiluEntity record) {
		try {
			record.setFasongshijian(new Date());
			record.setFasongzhuangtai("发送中");
			this.updateById(record);
			
			boolean success = doSendNotification(record);
			
			if (success) {
				record.setFasongzhuangtai("发送成功");
				record.setCuowuxinxi(null);
				logger.info("通知发送成功: {}", record.getTongzhibianhao());
			} else {
				handleSendFailure(record, "发送失败");
			}
			
			this.updateById(record);
		} catch (Exception e) {
			logger.error("发送通知异常", e);
			handleSendFailure(record, e.getMessage());
			this.updateById(record);
		}
	}
	
	private boolean doSendNotification(TongzhijiluEntity record) {
		try {
			logger.info("正在发送通知 - 编号: {}, 手机号: {}, 内容: {}", 
					record.getTongzhibianhao(), record.getShouji(), record.getTongzhineirong());
			
			Thread.sleep(100);
			
			return true;
		} catch (Exception e) {
			logger.error("发送通知失败", e);
			return false;
		}
	}
	
	private void handleSendFailure(TongzhijiluEntity record, String errorMsg) {
		record.setFasongzhuangtai("发送失败");
		record.setCuowuxinxi(errorMsg);
		
		Integer retryCount = record.getChongshicishu() == null ? 0 : record.getChongshicishu();
		retryCount++;
		record.setChongshicishu(retryCount);
		
		if (retryCount < MAX_RETRY_TIMES) {
			Calendar calendar = Calendar.getInstance();
			calendar.add(Calendar.MINUTE, 30 * retryCount);
			record.setXiayicishijian(calendar.getTime());
			logger.info("通知发送失败，计划第{}次重试，时间: {}", retryCount, record.getXiayicishijian());
		} else {
			record.setXiayicishijian(null);
			logger.warn("通知发送失败已达最大重试次数{}，不再重试", MAX_RETRY_TIMES);
		}
	}
	
	@Override
	public void retryFailedNotifications() {
		logger.info("开始执行通知重试任务");
		
		EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
		wrapper.eq("fasongzhuangtai", "发送失败")
			   .lt("chongshicishu", MAX_RETRY_TIMES)
			   .isNotNull("xiayicishijian")
			   .le("xiayicishijian", new Date());
		
		List<TongzhijiluEntity> records = this.selectList(wrapper);
		
		logger.info("找到{}条需要重试的通知", records.size());
		
		for (TongzhijiluEntity record : records) {
			sendNotification(record);
		}
		
		logger.info("通知重试任务执行完成");
	}
}
