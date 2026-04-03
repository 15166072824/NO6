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
 		tew.allEq(MPUtil.allEQMapPre( tongzhijilu, "tongzhijilu")); 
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
     * 更新接收状态
     */
    @RequestMapping("/updateReceiveStatus")
    @Transactional
    @SysLog("更新接收状态")
    public R updateReceiveStatus(@RequestParam Long id, @RequestParam Integer status) {
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        if (tongzhijilu == null) {
            return R.error("通知记录不存在");
        }
        tongzhijilu.setJieshouzhuangtai(status);
        tongzhijilu.setJieshoushijian(new Date());
        tongzhijiluService.updateById(tongzhijilu);
        return R.ok();
    }

    /**
     * 获取用户的通知列表
     */
    @RequestMapping("/userNotifications")
    public R userNotifications(@RequestParam Map<String, Object> params, HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        String username = (String) request.getSession().getAttribute("username");
        
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("zhanghao", username);
        ew.orderBy("addtime", false);
        
        PageUtils page = tongzhijiluService.queryPage(params, ew);
        return R.ok().put("data", page);
    }

    /**
     * 标记通知为已读
     */
    @RequestMapping("/markAsRead")
    @Transactional
    public R markAsRead(@RequestBody Long[] ids) {
        List<TongzhijiluEntity> list = new ArrayList<>();
        for (Long id : ids) {
            TongzhijiluEntity entity = new TongzhijiluEntity();
            entity.setId(id);
            entity.setJieshouzhuangtai(2);
            entity.setJieshoushijian(new Date());
            list.add(entity);
        }
        tongzhijiluService.updateBatchById(list);
        return R.ok();
    }

    /**
     * 获取未读通知数量
     */
    @RequestMapping("/unreadCount")
    public R unreadCount(HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        String username = (String) request.getSession().getAttribute("username");
        
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("zhanghao", username);
        ew.eq("jieshouzhuangtai", 0);
        
        int count = tongzhijiluService.selectCount(ew);
        return R.ok().put("data", count);
    }

    /**
     * 获取发送失败的通知列表
     */
    @RequestMapping("/failedList")
    public R failedList(@RequestParam Map<String, Object> params) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("fasongzhuangtai", 2);
        ew.orderBy("addtime", false);
        
        PageUtils page = tongzhijiluService.queryPage(params, ew);
        return R.ok().put("data", page);
    }

    /**
     * 手动重试发送通知
     */
    @RequestMapping("/retry/{id}")
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id) {
        boolean result = tongzhijiluService.retrySendNotification(id);
        if (result) {
            return R.ok("已加入重试队列");
        }
        return R.error("重试失败");
    }

    /**
     * 批量重试发送通知
     */
    @RequestMapping("/batchRetry")
    @SysLog("批量重试发送通知")
    public R batchRetry(@RequestBody Long[] ids) {
        boolean result = tongzhijiluService.batchRetrySendNotifications(Arrays.asList(ids));
        if (result) {
            return R.ok("已加入重试队列");
        }
        return R.error("批量重试失败");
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
     * 获取通知类型统计
     */
    @RequestMapping("/statistics")
    public R statistics() {
        // 统计各类型通知数量
        EntityWrapper<TongzhijiluEntity> ew1 = new EntityWrapper<>();
        ew1.eq("tongzhileixing", 1);
        int appointmentSuccess = tongzhijiluService.selectCount(ew1);
        
        EntityWrapper<TongzhijiluEntity> ew2 = new EntityWrapper<>();
        ew2.eq("tongzhileixing", 2);
        int reminder24h = tongzhijiluService.selectCount(ew2);
        
        EntityWrapper<TongzhijiluEntity> ew3 = new EntityWrapper<>();
        ew3.eq("tongzhileixing", 3);
        int reminder1h = tongzhijiluService.selectCount(ew3);
        
        // 统计发送状态
        EntityWrapper<TongzhijiluEntity> ewPending = new EntityWrapper<>();
        ewPending.eq("fasongzhuangtai", 0);
        int pendingCount = tongzhijiluService.selectCount(ewPending);
        
        EntityWrapper<TongzhijiluEntity> ewSuccess = new EntityWrapper<>();
        ewSuccess.eq("fasongzhuangtai", 1);
        int successCount = tongzhijiluService.selectCount(ewSuccess);
        
        EntityWrapper<TongzhijiluEntity> ewFailed = new EntityWrapper<>();
        ewFailed.eq("fasongzhuangtai", 2);
        int failedCount = tongzhijiluService.selectCount(ewFailed);
        
        Map<String, Object> result = new HashMap<>();
        result.put("appointmentSuccess", appointmentSuccess);
        result.put("reminder24h", reminder24h);
        result.put("reminder1h", reminder1h);
        result.put("pendingCount", pendingCount);
        result.put("successCount", successCount);
        result.put("failedCount", failedCount);
        
        return R.ok().put("data", result);
    }
    
}
