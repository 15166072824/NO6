package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.Date;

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
	public boolean retrySendNotification(Long id) {
		TongzhijiluEntity record = this.selectById(id);
		if (record == null) {
			return false;
		}
		
		// 模拟发送通知
		try {
			// 这里可以调用实际的通知发送接口（短信、推送等）
			boolean sendSuccess = simulateSendNotification(record);
			
			if (sendSuccess) {
				record.setFasongzhuangtai(1); // 发送成功
				record.setShijifasongshijian(new Date());
				record.setShibaiyuanyin(null);
			} else {
				record.setFasongzhuangtai(2); // 发送失败
				record.setShibaiyuanyin("发送失败，网络异常");
			}
			
			record.setChongshicishu(record.getChongshicishu() + 1);
			this.updateById(record);
			
			return sendSuccess;
		} catch (Exception e) {
			record.setFasongzhuangtai(2); // 发送失败
			record.setShibaiyuanyin(e.getMessage());
			record.setChongshicishu(record.getChongshicishu() + 1);
			this.updateById(record);
			return false;
		}
	}
	
	/**
	 * 模拟发送通知
	 */
	private boolean simulateSendNotification(TongzhijiluEntity record) {
		// 实际项目中这里应该调用短信网关、推送服务等
		// 模拟90%成功率
		return Math.random() > 0.1;
	}


}
