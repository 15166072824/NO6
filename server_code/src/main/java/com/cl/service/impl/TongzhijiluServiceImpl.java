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
	public List<TongzhijiluEntity> selectPendingList() {
		return baseMapper.selectPendingList();
	}

	@Override
	public boolean retrySendNotification(Long id) {
		TongzhijiluEntity notification = this.selectById(id);
		if (notification == null) {
			return false;
		}
		// 重置状态为待发送
		notification.setFasongzhuangtai(0);
		notification.setShibaiyuanyin(null);
		return this.updateById(notification);
	}

	@Override
	public boolean batchRetrySendNotifications(List<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return false;
		}
		List<TongzhijiluEntity> notifications = this.selectBatchIds(ids);
		for (TongzhijiluEntity notification : notifications) {
			notification.setFasongzhuangtai(0);
			notification.setShibaiyuanyin(null);
		}
		return this.updateBatchById(notifications);
	}
	
}
