package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.Date;
import java.util.HashMap;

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

@Service("tongzhijiluService")
public class TongzhijiluServiceImpl extends ServiceImpl<TongzhijiluDao, TongzhijiluEntity> implements TongzhijiluService {

    	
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
	public List<TongzhijiluEntity> selectRetryList(Integer maxRetryCount) {
		return baseMapper.selectRetryList(maxRetryCount);
	}
	
	@Override
	public List<TongzhijiluView> selectFailedList(Wrapper<TongzhijiluEntity> wrapper) {
		return baseMapper.selectFailedList(wrapper);
	}
	
	@Override
	public boolean handleNotification(Long id, Integer handleStatus, String handleRemark, String handler) {
		TongzhijiluEntity entity = this.selectById(id);
		if (entity == null) {
			return false;
		}
		entity.setChulizhuangtai(handleStatus);
		entity.setChulibeizhu(handleRemark);
		entity.setChuliren(handler);
		entity.setChulishijian(new Date());
		return this.updateById(entity);
	}
	
	@Override
	public boolean batchRetry(Long[] ids) {
		if (ids == null || ids.length == 0) {
			return false;
		}
		for (Long id : ids) {
			TongzhijiluEntity entity = this.selectById(id);
			if (entity != null && entity.getFasongzhuangtai() == 3) {
				entity.setFasongzhuangtai(0);
				entity.setShibaiyuanyin(null);
				this.updateById(entity);
			}
		}
		return true;
	}
	
	@Override
	public boolean updateReceiveStatus(Long id, Integer receiveStatus) {
		TongzhijiluEntity entity = this.selectById(id);
		if (entity == null) {
			return false;
		}
		entity.setJieshouzhuangtai(receiveStatus);
		entity.setJieshoushijian(new Date());
		return this.updateById(entity);
	}
	
	@Override
	public boolean markAsRead(Long id) {
		return updateReceiveStatus(id, 2);
	}
	
	@Override
	public Integer getUnreadCount(String zhanghao) {
		EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
		wrapper.eq("zhanghao", zhanghao);
		wrapper.eq("fasongzhuangtai", 2);
		wrapper.lt("jieshouzhuangtai", 2);
		return this.selectCount(wrapper);
	}
	
	@Override
	public Map<String, Object> getSendStatistics() {
		Map<String, Object> result = new HashMap<>();
		
		// 总通知数
		int total = this.selectCount(null);
		result.put("total", total);
		
		// 待发送
		EntityWrapper<TongzhijiluEntity> pendingWrapper = new EntityWrapper<>();
		pendingWrapper.eq("fasongzhuangtai", 0);
		result.put("pending", this.selectCount(pendingWrapper));
		
		// 发送中
		EntityWrapper<TongzhijiluEntity> sendingWrapper = new EntityWrapper<>();
		sendingWrapper.eq("fasongzhuangtai", 1);
		result.put("sending", this.selectCount(sendingWrapper));
		
		// 发送成功
		EntityWrapper<TongzhijiluEntity> successWrapper = new EntityWrapper<>();
		successWrapper.eq("fasongzhuangtai", 2);
		result.put("success", this.selectCount(successWrapper));
		
		// 发送失败
		EntityWrapper<TongzhijiluEntity> failedWrapper = new EntityWrapper<>();
		failedWrapper.eq("fasongzhuangtai", 3);
		result.put("failed", this.selectCount(failedWrapper));
		
		return result;
	}
	
	@Override
	public Map<String, Object> getFailureStatistics() {
		Map<String, Object> result = new HashMap<>();
		
		// 未处理失败
		EntityWrapper<TongzhijiluEntity> unhandledWrapper = new EntityWrapper<>();
		unhandledWrapper.eq("fasongzhuangtai", 3);
		unhandledWrapper.eq("chulizhuangtai", 0);
		result.put("unhandled", this.selectCount(unhandledWrapper));
		
		// 已处理失败
		EntityWrapper<TongzhijiluEntity> handledWrapper = new EntityWrapper<>();
		handledWrapper.eq("fasongzhuangtai", 3);
		handledWrapper.eq("chulizhuangtai", 1);
		result.put("handled", this.selectCount(handledWrapper));
		
		// 已忽略失败
		EntityWrapper<TongzhijiluEntity> ignoredWrapper = new EntityWrapper<>();
		ignoredWrapper.eq("fasongzhuangtai", 3);
		ignoredWrapper.eq("chulizhuangtai", 2);
		result.put("ignored", this.selectCount(ignoredWrapper));
		
		return result;
	}
	
	@Override
	public void autoRetryFailedNotifications() {
		// 查询需要重试的记录（失败且重试次数小于3次且未处理）
		List<TongzhijiluEntity> retryList = this.selectRetryList(3);
		for (TongzhijiluEntity entity : retryList) {
			// 重置状态为待发送
			entity.setFasongzhuangtai(0);
			entity.setRetrycount(entity.getRetrycount() + 1);
			this.updateById(entity);
		}
	}
	
	@Override
	public boolean cleanExpiredRecords(Integer days) {
		if (days == null || days <= 0) {
			return false;
		}
		
		// 计算过期时间
		Date expireTime = new Date(System.currentTimeMillis() - days * 24 * 60 * 60 * 1000L);
		
		EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
		wrapper.lt("addtime", expireTime);
		wrapper.eq("fasongzhuangtai", 2); // 只删除已发送成功的
		
		return this.delete(wrapper);
	}

}
