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


import com.cl.dao.JiuzhentongzhiDao;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.entity.view.JiuzhentongzhiView;

@Service("jiuzhentongzhiService")
public class JiuzhentongzhiServiceImpl extends ServiceImpl<JiuzhentongzhiDao, JiuzhentongzhiEntity> implements JiuzhentongzhiService {
    	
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
	
	/**
	 * 重试发送失败的通知
	 */
	@Override
	public void retrySendFailedNotifications() {
		EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
		wrapper.eq("tongzhizhuangtai", 2)
		       .lt("chongshicishu", MAX_RETRY_COUNT);
		List<JiuzhentongzhiEntity> failedList = this.selectList(wrapper);
		
		for (JiuzhentongzhiEntity tongzhi : failedList) {
			try {
				boolean success = sendNotification(tongzhi);
				if (success) {
					tongzhi.setTongzhizhuangtai(1);
					tongzhi.setFasongjieguo("重试发送成功");
				} else {
					tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);
					if (tongzhi.getChongshicishu() >= MAX_RETRY_COUNT) {
						tongzhi.setFasongjieguo("重试超过" + MAX_RETRY_COUNT + "次，发送失败");
					} else {
						tongzhi.setFasongjieguo("第" + tongzhi.getChongshicishu() + "次重试发送失败");
					}
				}
				tongzhi.setZuihoufasongshijian(new Date());
				this.updateById(tongzhi);
			} catch (Exception e) {
				e.printStackTrace();
				tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);
				tongzhi.setFasongjieguo("重试异常：" + e.getMessage());
				tongzhi.setZuihoufasongshijian(new Date());
				this.updateById(tongzhi);
			}
		}
	}
	
	/**
	 * 手动重发单个通知
	 */
	@Override
	public boolean retrySendNotification(Long id) {
		JiuzhentongzhiEntity tongzhi = this.selectById(id);
		if (tongzhi == null) {
			return false;
		}
		
		try {
			boolean success = sendNotification(tongzhi);
			if (success) {
				tongzhi.setTongzhizhuangtai(1);
				tongzhi.setFasongjieguo("手动重发成功");
			} else {
				tongzhi.setTongzhizhuangtai(2);
				tongzhi.setFasongjieguo("手动重发失败");
			}
			tongzhi.setZuihoufasongshijian(new Date());
			this.updateById(tongzhi);
			return success;
		} catch (Exception e) {
			e.printStackTrace();
			tongzhi.setTongzhizhuangtai(2);
			tongzhi.setFasongjieguo("手动重发异常：" + e.getMessage());
			tongzhi.setZuihoufasongshijian(new Date());
			this.updateById(tongzhi);
			return false;
		}
	}
	
	/**
	 * 发送通知
	 */
	@Override
	public boolean sendNotification(JiuzhentongzhiEntity tongzhi) {
		try {
			System.out.println("正在发送通知给用户：" + tongzhi.getZhanghao());
			System.out.println("通知内容：" + tongzhi.getTongzhibeizhu());
			System.out.println("通知时间：" + new Date());
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	


}
