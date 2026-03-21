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

import com.cl.entity.TongzhiRecordEntity;
import com.cl.entity.view.TongzhiRecordView;

import com.cl.service.TongzhiRecordService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;


@RestController
@RequestMapping("/tongzhirecord")
public class TongzhiRecordController {
    @Autowired
    private TongzhiRecordService tongzhiRecordService;


    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhiRecordEntity tongzhiRecord,
            HttpServletRequest request){
        EntityWrapper<TongzhiRecordEntity> ew = new EntityWrapper<TongzhiRecordEntity>();

        PageUtils page = tongzhiRecordService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhiRecord), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhiRecordEntity tongzhiRecord,
        HttpServletRequest request){
        EntityWrapper<TongzhiRecordEntity> ew = new EntityWrapper<TongzhiRecordEntity>();

        PageUtils page = tongzhiRecordService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhiRecord), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R list( TongzhiRecordEntity tongzhiRecord){
       	EntityWrapper<TongzhiRecordEntity> ew = new EntityWrapper<TongzhiRecordEntity>();
      	ew.allEq(MPUtil.allEQMapPre( tongzhiRecord, "tongzhiRecord")); 
        return R.ok().put("data", tongzhiRecordService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(TongzhiRecordEntity tongzhiRecord){
        EntityWrapper< TongzhiRecordEntity> ew = new EntityWrapper< TongzhiRecordEntity>();
 		ew.allEq(MPUtil.allEQMapPre( tongzhiRecord, "tongzhiRecord")); 
		TongzhiRecordView tongzhiRecordView =  tongzhiRecordService.selectView(ew);
		return R.ok("查询通知记录成功").put("data", tongzhiRecordView);
    }
	
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhiRecordEntity tongzhiRecord = tongzhiRecordService.selectById(id);
		tongzhiRecord = tongzhiRecordService.selectView(new EntityWrapper<TongzhiRecordEntity>().eq("id", id));
        return R.ok().put("data", tongzhiRecord);
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhiRecordEntity tongzhiRecord = tongzhiRecordService.selectById(id);
		tongzhiRecord = tongzhiRecordService.selectView(new EntityWrapper<TongzhiRecordEntity>().eq("id", id));
        return R.ok().put("data", tongzhiRecord);
    }
    

    @RequestMapping("/save")
    @SysLog("新增通知记录")
    public R save(@RequestBody TongzhiRecordEntity tongzhiRecord, HttpServletRequest request){
        tongzhiRecordService.insert(tongzhiRecord);
        return R.ok();
    }
    
    @IgnoreAuth
    @SysLog("新增通知记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhiRecordEntity tongzhiRecord, HttpServletRequest request){
        tongzhiRecordService.insert(tongzhiRecord);
        return R.ok();
    }


    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知记录")
    public R update(@RequestBody TongzhiRecordEntity tongzhiRecord, HttpServletRequest request){
        tongzhiRecordService.updateById(tongzhiRecord);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除通知记录")
    public R delete(@RequestBody Long[] ids){
        tongzhiRecordService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
	
    @RequestMapping("/retry/{id}")
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id){
        TongzhiRecordEntity record = tongzhiRecordService.selectById(id);
        if (record != null && !"成功".equals(record.getSongzhuangtai())) {
            record.setChongshicishu(record.getChongshicishu() + 1);
            record.setZuihoufasongshijian(new Date());
            tongzhiRecordService.updateById(record);
            return R.ok("重试成功");
        }
        return R.error("无法重试");
    }

}
