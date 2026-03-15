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

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.view.TongzhijiluView;

import com.cl.service.TongzhijiluService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

/**
 * 通知记录
 * 后端接口
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@RestController
@RequestMapping("/tongzhijilu")
public class TongzhijiluController {
    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhijiluEntity tongzhijilu,
                HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 前端列表
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhijiluEntity tongzhijilu,
        HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( TongzhijiluEntity tongzhijilu){
           EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
          ew.allEq(MPUtil.allEQMapPre( tongzhijilu, "tongzhijilu")); 
        return R.ok().put("data", tongzhijiluService.selectListView(ew));
    }

     /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(TongzhijiluEntity tongzhijilu){
        EntityWrapper< TongzhijiluEntity> ew = new EntityWrapper< TongzhijiluEntity>();
         ew.allEq(MPUtil.allEQMapPre( tongzhijilu, "tongzhijilu")); 
        TongzhijiluView tongzhijiluView =  tongzhijiluService.selectView(ew);
        return R.ok("查询通知记录成功").put("data", tongzhijiluView);
    }
    
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }

    /**
     * 前端详情
     */
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }
    
    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @SysLog("新增通知记录")
    public R save(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
        tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @SysLog("新增通知记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
        tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知记录")
    public R update(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
        tongzhijiluService.updateById(tongzhijilu);
        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除通知记录")
    public R delete(@RequestBody Long[] ids){
        tongzhijiluService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    /**
     * 获取发送统计
     */
    @RequestMapping("/statistics/send")
    public R sendStatistics(){
        Map<String, Object> statistics = tongzhijiluService.getSendStatistics();
        return R.ok().put("data", statistics);
    }
    
    /**
     * 获取失败统计
     */
    @RequestMapping("/statistics/failure")
    public R failureStatistics(){
        Map<String, Object> statistics = tongzhijiluService.getFailureStatistics();
        return R.ok().put("data", statistics);
    }
    
    /**
     * 获取失败列表
     */
    @RequestMapping("/failedList")
    public R failedList(@RequestParam Map<String, Object> params, HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("fasongzhuangtai", 3); // 发送失败
        
        // 处理状态筛选
        String chulizhuangtai = (String) params.get("chulizhuangtai");
        if (StringUtils.isNotBlank(chulizhuangtai)) {
            ew.eq("chulizhuangtai", chulizhuangtai);
        }
        
        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(ew, params), params));
        return R.ok().put("data", page);
    }
    
    /**
     * 处理通知记录
     */
    @RequestMapping("/handle/{id}")
    @SysLog("处理通知记录")
    public R handle(@PathVariable("id") Long id, 
                    @RequestParam Integer chulizhuangtai,
                    @RequestParam(required = false) String chulibeizhu,
                    HttpServletRequest request){
        String chuliren = (String) request.getSession().getAttribute("username");
        boolean result = tongzhijiluService.handleNotification(id, chulizhuangtai, chulibeizhu, chuliren);
        if (result) {
            return R.ok("处理成功");
        } else {
            return R.error("处理失败");
        }
    }
    
    /**
     * 批量重试
     */
    @RequestMapping("/batchRetry")
    @SysLog("批量重试通知")
    public R batchRetry(@RequestBody Long[] ids){
        boolean result = tongzhijiluService.batchRetry(ids);
        if (result) {
            return R.ok("批量重试成功");
        } else {
            return R.error("批量重试失败");
        }
    }
    
    /**
     * 标记为已读
     */
    @RequestMapping("/markRead/{id}")
    public R markRead(@PathVariable("id") Long id){
        boolean result = tongzhijiluService.markAsRead(id);
        if (result) {
            return R.ok("标记成功");
        } else {
            return R.error("标记失败");
        }
    }
    
    /**
     * 获取用户未读通知数量
     */
    @RequestMapping("/unreadCount")
    public R unreadCount(@RequestParam String zhanghao){
        Integer count = tongzhijiluService.getUnreadCount(zhanghao);
        return R.ok().put("data", count);
    }
    
    /**
     * 自动重试失败通知
     */
    @RequestMapping("/autoRetry")
    @SysLog("自动重试失败通知")
    public R autoRetry(){
        tongzhijiluService.autoRetryFailedNotifications();
        return R.ok("自动重试任务已启动");
    }
    
    /**
     * 清理过期记录
     */
    @RequestMapping("/cleanExpired")
    @SysLog("清理过期通知记录")
    public R cleanExpired(@RequestParam Integer days){
        boolean result = tongzhijiluService.cleanExpiredRecords(days);
        if (result) {
            return R.ok("清理成功");
        } else {
            return R.error("清理失败");
        }
    }

}
