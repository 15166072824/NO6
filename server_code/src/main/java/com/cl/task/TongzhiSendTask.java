package com.cl.task;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.TongzhisongjiluEntity;
import com.cl.service.TongzhisongjiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class TongzhiSendTask {

    @Autowired
    private TongzhisongjiluService tongzhisongjiluService;

    @Scheduled(cron = "0 0/5 * * * ?")
    public void sendTongzhi() {
        System.out.println("执行通知发送定时任务：" + new Date());
        
        EntityWrapper<TongzhisongjiluEntity> ew = new EntityWrapper<>();
        ew.eq("zhuangtai", "待发送").or().eq("zhuangtai", "发送失败").lt("chongshicishu", 5);
        List<TongzhisongjiluEntity> list = tongzhisongjiluService.selectList(ew);
        
        for (TongzhisongjiluEntity jilu : list) {
            try {
                sendMessage(jilu);
                jilu.setZhuangtai("发送成功");
                jilu.setChongshicishu(jilu.getChongshicishu() + 1);
                jilu.setFasongshijian(new Date());
            } catch (Exception e) {
                jilu.setZhuangtai("发送失败");
                jilu.setChongshicishu(jilu.getChongshicishu() + 1);
                jilu.setCuowuxinxi(e.getMessage());
                jilu.setFasongshijian(new Date());
                if (jilu.getChongshicishu() >= 5) {
                    jilu.setZhuangtai("发送失败，已达最大重试次数");
                }
            }
            tongzhisongjiluService.updateById(jilu);
        }
    }

    private void sendMessage(TongzhisongjiluEntity jilu) throws Exception {
        System.out.println("发送通知：" + jilu.getTongzhibianhao() + " 到手机：" + jilu.getShouji());
    }
}
