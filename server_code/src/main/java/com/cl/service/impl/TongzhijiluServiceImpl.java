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
import com.cl.service.JiuzhentongzhiService;
import com.cl.entity.JiuzhentongzhiEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;


@Service("tongzhijiluService")
public class TongzhijiluServiceImpl extends ServiceImpl<TongzhijiluDao, TongzhijiluEntity> implements TongzhijiluService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TongzhijiluEntity> page = new Query<TongzhijiluEntity>(params).getPage();
        TongzhijiluEntity tongzhijilu = new TongzhijiluEntity();
        
        // 构建查询条件
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<>();
        
        // 根据参数添加查询条件
        if(params.get("yuyuebianhao") != null && !"".equals(params.get("yuyuebianhao"))) {
            ew.like("yuyuebianhao", params.get("yuyuebianhao").toString());
        }
        if(params.get("zhanghao") != null && !"".equals(params.get("zhanghao"))) {
            ew.like("zhanghao", params.get("zhanghao").toString());
        }
        if(params.get("jieshouzhuangtai") != null && !"".equals(params.get("jieshouzhuangtai"))) {
            ew.eq("jieshouzhuangtai", params.get("jieshouzhuangtai").toString());
        }
        if(params.get("zuizhongzhuangtai") != null && !"".equals(params.get("zuizhongzhuangtai"))) {
            ew.eq("zuizhongzhuangtai", params.get("zuizhongzhuangtai").toString());
        }
        
        page.setRecords(baseMapper.selectListView(page, ew));
        return new PageUtils(page);
    }

    @Override
    @Transactional
    public TongzhijiluEntity createTongzhijilu(String yuyuebianhao, String tongzhibianhao, String yishengzhanghao,
                                               String zhanghao, String shouji, String tongzhileixing, String tongzhineirong) {
        TongzhijiluEntity tongzhijilu = new TongzhijiluEntity();
        tongzhijilu.setYuyuebianhao(yuyuebianhao);
        tongzhijilu.setTongzhibianhao(tongzhibianhao);
        tongzhijilu.setYishengzhanghao(yishengzhanghao);
        tongzhijilu.setZhanghao(zhanghao);
        tongzhijilu.setShouji(shouji);
        tongzhijilu.setTongzhileixing(tongzhileixing);
        tongzhijilu.setTongzhineirong(tongzhineirong);
        tongzhijilu.setFasongshijian(new Date());
        tongzhijilu.setJieshouzhuangtai("待发送");
        tongzhijilu.setChongshicishu(0);
        tongzhijilu.setZuizhongzhuangtai("处理中");
        
        this.insert(tongzhijilu);
        return tongzhijilu;
    }

    @Override
    @Transactional
    public void updateSendStatus(Long id, String status, String failReason) {
        TongzhijiluEntity tongzhijilu = this.selectById(id);
        if(tongzhijilu != null) {
            tongzhijilu.setJieshouzhuangtai(status);
            tongzhijilu.setFasongshijian(new Date());
            
            if("发送失败".equals(status)) {
                tongzhijilu.setShibaiyuanyin(failReason);
                tongzhijilu.setChongshicishu(tongzhijilu.getChongshicishu() + 1);
                
                // 如果重试次数超过3次，标记为最终失败
                if(tongzhijilu.getChongshicishu() >= 3) {
                    tongzhijilu.setZuizhongzhuangtai("失败");
                }
            } else if("发送成功".equals(status)) {
                tongzhijilu.setZuizhongzhuangtai("成功");
                tongzhijilu.setShibaiyuanyin(null);
            }
            
            this.updateById(tongzhijilu);
        }
    }

    @Override
    @Transactional
    public boolean retrySend(Long id) {
        TongzhijiluEntity tongzhijilu = this.selectById(id);
        if(tongzhijilu == null) {
            return false;
        }
        
        // 检查是否已经超过最大重试次数
        if(tongzhijilu.getChongshicishu() >= 3) {
            return false;
        }
        
        // 模拟重新发送通知
        boolean sendSuccess = doSendNotification(tongzhijilu);
        
        if(sendSuccess) {
            updateSendStatus(id, "发送成功", null);
        } else {
            updateSendStatus(id, "发送失败", "网络异常或用户未在线");
        }
        
        return sendSuccess;
    }

    @Override
    @Transactional
    public int retryBatch(Long[] ids) {
        int successCount = 0;
        for(Long id : ids) {
            if(retrySend(id)) {
                successCount++;
            }
        }
        return successCount;
    }
    
    /**
     * 实际发送通知的方法（模拟实现）
     * 实际项目中可以集成短信网关、推送服务等
     */
    private boolean doSendNotification(TongzhijiluEntity tongzhijilu) {
        // 这里模拟通知发送
        // 实际项目中应该调用短信网关、推送服务等
        
        // 模拟90%的成功率
        double random = Math.random();
        return random > 0.1;
    }
}
