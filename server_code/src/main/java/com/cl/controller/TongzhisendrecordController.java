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

import com.cl.entity.TongzhisendrecordEntity;
import com.cl.entity.view.TongzhisendrecordView;
import com.cl.enums.SendStatusEnum;

import com.cl.service.TongzhisendrecordService;
import com.cl.service.NotificationSendService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

@RestController
@RequestMapping("/tongzhisendrecord")
public class TongzhisendrecordController {
    @Autowired
    private TongzhisendrecordService tongzhisendrecordService;
    
    @Autowired
    private NotificationSendService notificationSendService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhisendrecordEntity tongzhisendrecord,
            HttpServletRequest request){
        EntityWrapper<TongzhisendrecordEntity> ew = new EntityWrapper<TongzhisendrecordEntity>();
        PageUtils page = tongzhisendrecordService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhisendrecord), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhisendrecordEntity tongzhisendrecord,
        HttpServletRequest request){
        EntityWrapper<TongzhisendrecordEntity> ew = new EntityWrapper<TongzhisendrecordEntity>();
        PageUtils page = tongzhisendrecordService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhisendrecord), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R list( TongzhisendrecordEntity tongzhisendrecord){
       	EntityWrapper<TongzhisendrecordEntity> ew = new EntityWrapper<TongzhisendrecordEntity>();
      	ew.allEq(MPUtil.allEQMapPre( tongzhisendrecord, "tongzhisendrecord")); 
        return R.ok().put("data", tongzhisendrecordService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(TongzhisendrecordEntity tongzhisendrecord){
        EntityWrapper< TongzhisendrecordEntity> ew = new EntityWrapper< TongzhisendrecordEntity>();
        ew.allEq(MPUtil.allEQMapPre( tongzhisendrecord, "tongzhisendrecord")); 
        TongzhisendrecordView tongzhisendrecordView =  tongzhisendrecordService.selectView(ew);
        return R.ok("查询通知发送记录成功").put("data", tongzhisendrecordView);
    }
	
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhisendrecordEntity tongzhisendrecord = tongzhisendrecordService.selectById(id);
        return R.ok().put("data", tongzhisendrecord);
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhisendrecordEntity tongzhisendrecord = tongzhisendrecordService.selectById(id);
        return R.ok().put("data", tongzhisendrecord);
    }
    
    @RequestMapping("/save")
    @SysLog("新增通知发送记录")
    public R save(@RequestBody TongzhisendrecordEntity tongzhisendrecord, HttpServletRequest request){
        tongzhisendrecordService.insert(tongzhisendrecord);
        return R.ok();
    }
    
    @IgnoreAuth
    @SysLog("新增通知发送记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhisendrecordEntity tongzhisendrecord, HttpServletRequest request){
        tongzhisendrecordService.insert(tongzhisendrecord);
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知发送记录")
    public R update(@RequestBody TongzhisendrecordEntity tongzhisendrecord, HttpServletRequest request){
        tongzhisendrecordService.updateById(tongzhisendrecord);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除通知发送记录")
    public R delete(@RequestBody Long[] ids){
        tongzhisendrecordService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    @RequestMapping("/retry/{id}")
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id, HttpServletRequest request){
        notificationSendService.retrySendNotification(id);
        return R.ok();
    }
    
}
