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
import com.cl.service.NotificationService;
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
 * @date 2025-04-05
 */
@RestController
@RequestMapping("/tongzhijilu")
public class TongzhijiluController {
    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private TokenService tokenService;

    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request){
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yonghu")) {
            tongzhijilu.setZhanghao((String)request.getSession().getAttribute("username"));
        }
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 前端列表
     */
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request){
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yonghu")) {
            tongzhijilu.setZhanghao((String)request.getSession().getAttribute("username"));
        }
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
     * 获取发送失败的通知列表（管理员使用）
     */
    @RequestMapping("/failedList")
    public R failedList(HttpServletRequest request){
        List<TongzhijiluEntity> list = tongzhijiluService.selectFailedNotifications();
        return R.ok().put("data", list);
    }

    /**
     * 获取需要重试的通知列表（管理员使用）
     */
    @RequestMapping("/retryList")
    public R retryList(@RequestParam(defaultValue = "3") Integer maxRetryCount, HttpServletRequest request){
        List<TongzhijiluEntity> list = tongzhijiluService.selectRetryNotifications(maxRetryCount);
        return R.ok().put("data", list);
    }

    /**
     * 重试发送通知（管理员使用）
     */
    @RequestMapping("/retry/{id}")
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id, HttpServletRequest request){
        boolean result = tongzhijiluService.retrySendNotification(id);
        if (result) {
            return R.ok("重试发送通知成功");
        } else {
            return R.error("重试发送通知失败");
        }
    }

    /**
     * 批量重试发送通知（管理员使用）
     */
    @RequestMapping("/batchRetry")
    @SysLog("批量重试发送通知")
    public R batchRetry(@RequestBody Long[] ids, HttpServletRequest request){
        boolean result = tongzhijiluService.batchRetrySendNotifications(Arrays.asList(ids));
        if (result) {
            return R.ok("批量重试发送通知成功");
        } else {
            return R.error("批量重试发送通知失败");
        }
    }

    /**
     * 标记通知为已读（用户）
     */
    @RequestMapping("/markRead/{id}")
    public R markRead(@PathVariable("id") Long id, HttpServletRequest request){
        boolean result = notificationService.markNotificationAsRead(id);
        if (result) {
            return R.ok("标记已读成功");
        } else {
            return R.error("标记已读失败");
        }
    }

    /**
     * 标记通知为已接收（用户）
     */
    @RequestMapping("/markReceived/{id}")
    public R markReceived(@PathVariable("id") Long id, HttpServletRequest request){
        boolean result = notificationService.markNotificationAsReceived(id);
        if (result) {
            return R.ok("标记已接收成功");
        } else {
            return R.error("标记已接收失败");
        }
    }

    /**
     * 获取用户的通知列表
     */
    @RequestMapping("/userNotifications")
    public R userNotifications(HttpServletRequest request){
        String zhanghao = (String)request.getSession().getAttribute("username");
        List<TongzhijiluEntity> list = notificationService.getUserNotifications(zhanghao);
        return R.ok().put("data", list);
    }

    /**
     * 获取用户未读通知数量
     */
    @RequestMapping("/unreadCount")
    public R unreadCount(HttpServletRequest request){
        String zhanghao = (String)request.getSession().getAttribute("username");
        int count = notificationService.getUnreadNotificationCount(zhanghao);
        return R.ok().put("data", count);
    }

    /**
     * 根据预约编号查询通知记录
     */
    @RequestMapping("/byYuyue/{yuyuebianhao}")
    public R byYuyue(@PathVariable("yuyuebianhao") String yuyuebianhao, HttpServletRequest request){
        List<TongzhijiluEntity> list = tongzhijiluService.selectByYuyuebianhao(yuyuebianhao);
        return R.ok().put("data", list);
    }

    /**
     * 提醒计数接口
     */
    @RequestMapping("/remind/{tableName}/{columnName}/{type}")
    @IgnoreAuth
    public R remindCount(@PathVariable("tableName") String tableName, @PathVariable("columnName") String columnName,
                         @PathVariable("type") String type, @RequestParam Map<String, Object> map) {
        map.put("table", tableName);
        map.put("column", columnName);
        map.put("type", type);

        if(type.equals("2")) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar c = Calendar.getInstance();
            Date remindStartDate = null;
            Date remindEndDate = null;
            if(map.get("remindstart")!=null) {
                Integer remindStart = Integer.parseInt(map.get("remindstart").toString());
                c.setTime(new Date());
                c.add(Calendar.DAY_OF_MONTH,remindStart);
                remindStartDate = c.getTime();
                map.put("remindstart", sdf.format(remindStartDate));
            }
            if(map.get("remindend")!=null) {
                Integer remindEnd = Integer.parseInt(map.get("remindend").toString());
                c.setTime(new Date());
                c.add(Calendar.DAY_OF_MONTH,remindEnd);
                remindEndDate = c.getTime();
                map.put("remindend", sdf.format(remindEndDate));
            }
        }

        int count = tongzhijiluService.selectCount(new EntityWrapper<TongzhijiluEntity>());
        return R.ok().put("count", count);
    }
}
