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

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.view.JiuzhentongzhiView;

import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TongzhiFasongService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

/**
 * 就诊通知
 * 后端接口
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@RestController
@RequestMapping("/jiuzhentongzhi")
public class JiuzhentongzhiController {
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhiFasongService tongzhiFasongService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,JiuzhentongzhiEntity jiuzhentongzhi,
                  HttpServletRequest request){
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yisheng")) {
            jiuzhentongzhi.setYishengzhanghao((String)request.getSession().getAttribute("username"));
        }
        if(tableName.equals("yonghu")) {
            jiuzhentongzhi.setZhanghao((String)request.getSession().getAttribute("username"));
        }
        EntityWrapper<JiuzhentongzhiEntity> ew = new EntityWrapper<JiuzhentongzhiEntity>();
        PageUtils page = jiuzhentongzhiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, jiuzhentongzhi), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,JiuzhentongzhiEntity jiuzhentongzhi,
                  HttpServletRequest request){
        EntityWrapper<JiuzhentongzhiEntity> ew = new EntityWrapper<JiuzhentongzhiEntity>();
        PageUtils page = jiuzhentongzhiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, jiuzhentongzhi), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R list( JiuzhentongzhiEntity jiuzhentongzhi){
        EntityWrapper<JiuzhentongzhiEntity> ew = new EntityWrapper<JiuzhentongzhiEntity>();
        ew.allEq(MPUtil.allEQMapPre( jiuzhentongzhi, "jiuzhentongzhi")); 
        return R.ok().put("data", jiuzhentongzhiService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(JiuzhentongzhiEntity jiuzhentongzhi){
        EntityWrapper< JiuzhentongzhiEntity> ew = new EntityWrapper< JiuzhentongzhiEntity>();
        ew.allEq(MPUtil.allEQMapPre( jiuzhentongzhi, "jiuzhentongzhi")); 
        JiuzhentongzhiView jiuzhentongzhiView =  jiuzhentongzhiService.selectView(ew);
        return R.ok("查询就诊通知成功").put("data", jiuzhentongzhiView);
    }
    
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectById(id);
        jiuzhentongzhi = jiuzhentongzhiService.selectView(new EntityWrapper<JiuzhentongzhiEntity>().eq("id", id));
        return R.ok().put("data", jiuzhentongzhi);
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectById(id);
        jiuzhentongzhi = jiuzhentongzhiService.selectView(new EntityWrapper<JiuzhentongzhiEntity>().eq("id", id));
        return R.ok().put("data", jiuzhentongzhi);
    }

    @RequestMapping("/save")
    @SysLog("新增就诊通知")
    public R save(@RequestBody JiuzhentongzhiEntity jiuzhentongzhi, HttpServletRequest request){
        jiuzhentongzhiService.insert(jiuzhentongzhi);
        return R.ok();
    }
    
    @SysLog("新增就诊通知")
    @RequestMapping("/add")
    public R add(@RequestBody JiuzhentongzhiEntity jiuzhentongzhi, HttpServletRequest request){
        jiuzhentongzhiService.insert(jiuzhentongzhi);
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    @SysLog("修改就诊通知")
    public R update(@RequestBody JiuzhentongzhiEntity jiuzhentongzhi, HttpServletRequest request){
        jiuzhentongzhiService.updateById(jiuzhentongzhi);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除就诊通知")
    public R delete(@RequestBody Long[] ids){
        jiuzhentongzhiService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    @RequestMapping("/queryByYuyueId/{yuyueId}")
    public R queryByYuyueId(@PathVariable("yuyueId") Long yuyueId){
        List<JiuzhentongzhiEntity> list = jiuzhentongzhiService.selectByYuyueId(yuyueId);
        return R.ok().put("data", list);
    }

    @RequestMapping("/queryFailedNotifications")
    public R queryFailedNotifications(){
        List<JiuzhentongzhiEntity> list = jiuzhentongzhiService.selectFailedNotifications();
        return R.ok().put("data", list);
    }

    @RequestMapping("/retrySingle/{id}")
    @SysLog("重试单个通知发送")
    public R retrySingle(@PathVariable("id") Long id){
        boolean success = tongzhiFasongService.retrySingleNotification(id);
        if(success) {
            return R.ok().put("message", "重试成功");
        } else {
            return R.error("重试失败，仅允许重试失败的通知");
        }
    }

    @RequestMapping("/retryAll")
    @SysLog("批量重试失败通知")
    public R retryAll(){
        tongzhiFasongService.retryFailedNotifications();
        return R.ok().put("message", "已触发批量重试");
    }

    @RequestMapping("/markAsReceived/{id}")
    @SysLog("标记通知已接收")
    public R markAsReceived(@PathVariable("id") Long id){
        boolean success = tongzhiFasongService.markAsReceived(id);
        if(success) {
            return R.ok().put("message", "标记成功");
        } else {
            return R.error("标记失败");
        }
    }

    @RequestMapping("/statistics")
    public R statistics(){
        Map<String, Object> result = new HashMap<>();
        EntityWrapper<JiuzhentongzhiEntity> ew = new EntityWrapper<>();
        
        ew.eq("tongzhizhuangtai", "0");
        long pendingCount = jiuzhentongzhiService.selectCount(ew);
        result.put("pendingCount", pendingCount);
        
        ew = new EntityWrapper<>();
        ew.eq("tongzhizhuangtai", "1");
        long successCount = jiuzhentongzhiService.selectCount(ew);
        result.put("successCount", successCount);
        
        ew = new EntityWrapper<>();
        ew.eq("tongzhizhuangtai", "2");
        long failedCount = jiuzhentongzhiService.selectCount(ew);
        result.put("failedCount", failedCount);
        
        ew = new EntityWrapper<>();
        ew.eq("tongzhizhuangtai", "3");
        long receivedCount = jiuzhentongzhiService.selectCount(ew);
        result.put("receivedCount", receivedCount);
        
        long totalCount = pendingCount + successCount + failedCount + receivedCount;
        result.put("totalCount", totalCount);
        
        return R.ok().put("data", result);
    }
}
