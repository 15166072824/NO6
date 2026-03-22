package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.Date;
import java.util.regex.Pattern;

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
	public List<TongzhijiluEntity> selectFailedNotifications(Integer maxRetryCount) {
		return baseMapper.selectFailedNotifications(maxRetryCount);
	}
	
	@Override
	public List<TongzhijiluEntity> selectByYuyuebianhao(String yuyuebianhao) {
		return baseMapper.selectByYuyuebianhao(yuyuebianhao);
	}
	
	@Override
	public boolean retrySendNotification(Long id) {
		TongzhijiluEntity notification = this.selectById(id);
		if (notification == null) {
			return false;
		}
		
		// 检查是否已经超过最大重试次数
		if (notification.getChongshicishu() >= 3) {
			notification.setShibaiyuanyin("手动重试失败：已超过最大重试次数(3次)");
			this.updateById(notification);
			return false;
		}
		
		// 检查手机号
		String phone = notification.getShouji();
		if (!isValidPhone(phone)) {
			notification.setFasongzhuangtai(2);
			notification.setShibaiyuanyin("手动重试失败：手机号格式无效 - " + (phone == null ? "空" : phone));
			this.updateById(notification);
			return false;
		}
		
		// 执行发送
		boolean sendSuccess = doSend(notification);
		
		Date now = new Date();
		notification.setFasongshijian(now);
		notification.setChongshicishu(notification.getChongshicishu() + 1);
		
		if (sendSuccess) {
			notification.setFasongzhuangtai(1); // 发送成功
			notification.setShibaiyuanyin(null);
		} else {
			notification.setFasongzhuangtai(2); // 发送失败
			if (notification.getChongshicishu() >= 3) {
				notification.setShibaiyuanyin("手动重试失败：已达到最大重试次数(3次)");
			} else {
				notification.setShibaiyuanyin("手动重试失败，已重试" + notification.getChongshicishu() + "次");
			}
		}
		
		return this.updateById(notification) && sendSuccess;
	}
	
	@Override
	public int retrySendFailedNotifications() {
		// 查询发送失败且重试次数小于3次的通知
		List<TongzhijiluEntity> failedNotifications = this.selectFailedNotifications(3);
		int successCount = 0;
		
		for (TongzhijiluEntity notification : failedNotifications) {
			if (retrySendNotification(notification.getId())) {
				successCount++;
			}
		}
		
		return successCount;
	}
	
	// 手机号正则表达式
	private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
	
	/**
	 * 验证手机号是否有效
	 */
	private boolean isValidPhone(String phone) {
		if (phone == null || phone.trim().isEmpty()) {
			return false;
		}
		return PHONE_PATTERN.matcher(phone.trim()).matches();
	}
	
	/**
	 * 执行实际发送
	 * 规则：手机号合法就成功，不合法就失败（可预期，用于测试）
	 */
	private boolean doSend(TongzhijiluEntity notification) {
		// 发送前再次检查手机号
		if (!isValidPhone(notification.getShouji())) {
			return false;
		}
		// 手机号合法，发送成功
		return true;
	}
	

}
