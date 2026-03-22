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

import com.cl.entity.TongzhiLogEntity;
import com.cl.entity.view.TongzhiLogView;

import com.cl.service.TongzhiLogService;
import com.cl.service.NotificationService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

@RestController
@RequestMapping("/tongzhilog")
public class TongzhiLogController {
    @Autowired
    private TongzhiLogService tongzhiLogService;
    
    @Autowired
    private NotificationService notificationService;


    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhiLogEntity tongzhilog,
    		HttpServletRequest request){
        EntityWrapper<TongzhiLogEntity> ew = new EntityWrapper<TongzhiLogEntity>();
        PageUtils page = tongzhiLogService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhilog), params), params));
        return R.ok().put("data", page);
    }

	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhiLogEntity tongzhilog,
		HttpServletRequest request){
        EntityWrapper<TongzhiLogEntity> ew = new EntityWrapper<TongzhiLogEntity>();
		PageUtils page = tongzhiLogService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhilog), params), params));
        return R.ok().put("data", page);
    }

	@RequestMapping("/lists")
    public R list( TongzhiLogEntity tongzhilog){
       	EntityWrapper<TongzhiLogEntity> ew = new EntityWrapper<TongzhiLogEntity>();
      	ew.allEq(MPUtil.allEQMapPre( tongzhilog, "tongzhilog")); 
        return R.ok().put("data", tongzhiLogService.selectListView(ew));
    }

	@RequestMapping("/query")
    public R query(TongzhiLogEntity tongzhilog){
        EntityWrapper< TongzhiLogEntity> ew = new EntityWrapper< TongzhiLogEntity>();
 		ew.allEq(MPUtil.allEQMapPre( tongzhilog, "tongzhilog")); 
		TongzhiLogView tongzhilogView =  tongzhiLogService.selectView(ew);
		return R.ok("Query notification log success").put("data", tongzhilogView);
    }
	
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhiLogEntity tongzhilog = tongzhiLogService.selectById(id);
		tongzhilog = tongzhiLogService.selectView(new EntityWrapper<TongzhiLogEntity>().eq("id", id));
        return R.ok().put("data", tongzhilog);
    }

	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhiLogEntity tongzhilog = tongzhiLogService.selectById(id);
		tongzhilog = tongzhiLogService.selectView(new EntityWrapper<TongzhiLogEntity>().eq("id", id));
        return R.ok().put("data", tongzhilog);
    }
    
    @RequestMapping("/retry/{id}")
    @Transactional
    @SysLog("Retry notification send")
    public R retry(@PathVariable("id") Long id){
        boolean success = notificationService.retryNotification(id);
        if (success) {
            return R.ok("Retry send success");
        } else {
            return R.error("Retry send failed");
        }
    }

    @RequestMapping("/save")
    @SysLog("Add notification log")
    public R save(@RequestBody TongzhiLogEntity tongzhilog, HttpServletRequest request){
    	tongzhiLogService.insert(tongzhilog);
        return R.ok();
    }
    
    @SysLog("Add notification log")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhiLogEntity tongzhilog, HttpServletRequest request){
        tongzhiLogService.insert(tongzhilog);
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    @SysLog("Update notification log")
    public R update(@RequestBody TongzhiLogEntity tongzhilog, HttpServletRequest request){
        tongzhiLogService.updateById(tongzhilog);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("Delete notification log")
    public R delete(@RequestBody Long[] ids){
        tongzhiLogService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
	
}
