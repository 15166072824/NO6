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


import com.cl.dao.TongzhisendrecordDao;
import com.cl.entity.TongzhisendrecordEntity;
import com.cl.entity.view.TongzhisendrecordView;
import com.cl.service.TongzhisendrecordService;

@Service("tongzhisendrecordService")
public class TongzhisendrecordServiceImpl extends ServiceImpl<TongzhisendrecordDao, TongzhisendrecordEntity> implements TongzhisendrecordService {

    	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TongzhisendrecordEntity> page = this.selectPage(
                new Query<TongzhisendrecordEntity>(params).getPage(),
                new EntityWrapper<TongzhisendrecordEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<TongzhisendrecordEntity> wrapper) {
		  Page<TongzhisendrecordView> page =new Query<TongzhisendrecordView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<TongzhisendrecordView> selectListView(Wrapper<TongzhisendrecordEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public TongzhisendrecordView selectView(Wrapper<TongzhisendrecordEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}
	


}
