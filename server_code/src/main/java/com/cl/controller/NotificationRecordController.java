package com.cl.controller;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;
import com.cl.entity.NotificationRecordEntity;
import com.cl.service.NotificationRecordService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Map;

@RestController
@RequestMapping("/notificationRecord")
public class NotificationRecordController {

    @Autowired
    private NotificationRecordService notificationRecordService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, NotificationRecordEntity notificationRecord,
                   HttpServletRequest request) {
        EntityWrapper<NotificationRecordEntity> ew = new EntityWrapper<>();
        PageUtils page = notificationRecordService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, notificationRecord), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, NotificationRecordEntity notificationRecord,
                   HttpServletRequest request) {
        EntityWrapper<NotificationRecordEntity> ew = new EntityWrapper<>();
        PageUtils page = notificationRecordService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, notificationRecord), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        NotificationRecordEntity notificationRecord = notificationRecordService.selectById(id);
        return R.ok().put("data", notificationRecord);
    }

    @RequestMapping("/save")
    @SysLog("新增通知记录")
    public R save(@RequestBody NotificationRecordEntity notificationRecord) {
        notificationRecordService.insert(notificationRecord);
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知记录")
    public R update(@RequestBody NotificationRecordEntity notificationRecord) {
        notificationRecordService.updateById(notificationRecord);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除通知记录")
    public R delete(@RequestBody Long[] ids) {
        notificationRecordService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    @RequestMapping("/retry/{id}")
    @Transactional
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id) {
        NotificationRecordEntity record = notificationRecordService.selectById(id);
        if (record != null && "failed".equals(record.getStatus())) {
            try {
                sendNotification(record);
                record.setStatus("success");
                record.setLastRetryTime(new java.util.Date());
                record.setRetryCount(record.getRetryCount() + 1);
                notificationRecordService.updateById(record);
                return R.ok("通知发送成功");
            } catch (Exception e) {
                record.setLastRetryTime(new java.util.Date());
                record.setRetryCount(record.getRetryCount() + 1);
                record.setErrorMessage(e.getMessage());
                if (record.getRetryCount() >= record.getMaxRetryCount()) {
                    record.setStatus("failed_final");
                }
                notificationRecordService.updateById(record);
                return R.error("通知发送失败: " + e.getMessage());
            }
        }
        return R.error("通知记录不存在或状态不允许重试");
    }

    private void sendNotification(NotificationRecordEntity record) throws Exception {
        // 模拟发送通知的逻辑
        // 实际项目中这里可以集成短信、邮件等发送服务
        System.out.println("发送通知到: " + record.getPhone() + ", 内容: " + record.getContent());
        // 这里可以添加实际的发送逻辑
    }
}
