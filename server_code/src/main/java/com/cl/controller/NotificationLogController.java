package com.cl.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

import com.cl.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.NotificationLogEntity;
import com.cl.entity.view.NotificationLogView;

import com.cl.service.NotificationLogService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

/**
 * 通知日志
 * 后端接口
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@RestController
@RequestMapping("/notificationlog")
public class NotificationLogController {
    @Autowired
    private NotificationLogService notificationLogService;

    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,NotificationLogEntity notificationLog,
                                                                                                                                            HttpServletRequest request){
                    EntityWrapper<NotificationLogEntity> ew = new EntityWrapper<NotificationLogEntity>();
                                                                                                                                                                                                                                
        
        
        PageUtils page = notificationLogService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, notificationLog), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( NotificationLogEntity notificationLog){
       	EntityWrapper<NotificationLogEntity> ew = new EntityWrapper<NotificationLogEntity>();
      	ew.allEq(MPUtil.allEQMapPre( notificationLog, "notificationlog")); 
        return R.ok().put("data", notificationLogService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(NotificationLogEntity notificationLog){
        EntityWrapper< NotificationLogEntity> ew = new EntityWrapper< NotificationLogEntity>();
 		ew.allEq(MPUtil.allEQMapPre( notificationLog, "notificationlog")); 
		NotificationLogView notificationLogView =  notificationLogService.selectView(ew);
		return R.ok("查询通知日志成功").put("data", notificationLogView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        NotificationLogEntity notificationLog = notificationLogService.selectById(id);
		notificationLog = notificationLogService.selectView(new EntityWrapper<NotificationLogEntity>().eq("id", id));
        return R.ok().put("data", notificationLog);
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知日志")
    public R update(@RequestBody NotificationLogEntity notificationLog, HttpServletRequest request){
        //ValidatorUtils.validateEntity(notificationLog);
        notificationLogService.updateById(notificationLog);//全部更新
        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除通知日志")
    public R delete(@RequestBody Long[] ids){
        notificationLogService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    /**
     * 手动重试发送失败的通知
     */
    @RequestMapping("/retry/{id}")
    @SysLog("重试通知发送")
    public R retry(@PathVariable("id") Long id){
        try {
            NotificationLogEntity log = notificationLogService.selectById(id);
            if (log != null && log.getSendStatus() == -1) {
                log.setSendStatus(0);
                log.setRetryCount(0);
                log.setFailReason(null);
                Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.MINUTE, 5);
                log.setNextRetryTime(calendar.getTime());
                notificationLogService.updateById(log);
                return R.ok("已加入重试队列");
            } else if (log != null && log.getSendStatus() == 0) {
                return R.ok("通知已在重试队列中");
            } else {
                return R.error("该通知无需重试");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("重试失败：" + e.getMessage());
        }
    }
}
