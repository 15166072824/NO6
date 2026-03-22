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


import com.cl.dao.TongzhiLogDao;
import com.cl.entity.TongzhiLogEntity;
import com.cl.service.TongzhiLogService;
import com.cl.entity.view.TongzhiLogView;

@Service("tongzhiLogService")
public class TongzhiLogServiceImpl extends ServiceImpl<TongzhiLogDao, TongzhiLogEntity> implements TongzhiLogService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TongzhiLogEntity> page = this.selectPage(
                new Query<TongzhiLogEntity>(params).getPage(),
                new EntityWrapper<TongzhiLogEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<TongzhiLogEntity> wrapper) {
		  Page<TongzhiLogView> page =new Query<TongzhiLogView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<TongzhiLogView> selectListView(Wrapper<TongzhiLogEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public TongzhiLogView selectView(Wrapper<TongzhiLogEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}
	

}
