package com.cl.controller;

import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Calendar;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.cl.annotation.SysLog;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.view.YishengyuyueView;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;

import com.cl.service.YishengyuyueService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.CommonUtil;

/**
 * 医生预约
 * 后端接口
 * @author
 * @email
 * @date 2023-05-07 16:11:38
 */
@RestController
@RequestMapping("/yishengyuyue")
public class YishengyuyueController {
    @Autowired
    private YishengyuyueService yishengyuyueService;

	@Autowired
	private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TokenService tokenService;

    /**
     * 后端列表
     */
    @RequestMapping("/page")
    public R page(@RequestBody(required = false) Map<String, Object> params, YishengyuyueEntity yishengyuyue,
                  HttpServletRequest request){
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
		PageUtils page = yishengyuyueService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yishengyuyue), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 前端列表
     */
	@RequestMapping("/list")
    public R list(@RequestBody(required = false) Map<String, Object> params, YishengyuyueEntity yishengyuyue,
                  HttpServletRequest request){
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
		PageUtils page = yishengyuyueService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yishengyuyue), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/lists")
    public R list(YishengyuyueEntity yishengyuyue){
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
		ew.allEq(MPUtil.allEQMapPre(yishengyuyue, "yishengyuyue"));
        return R.ok().put("data", yishengyuyueService.selectListView(ew));
    }

	/**
     * 查询
     */
    @RequestMapping("/query")
    public R query(YishengyuyueEntity yishengyuyue){
        EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
		ew.allEq(MPUtil.allEQMapPre(yishengyuyue, "yishengyuyue"));
		YishengyuyueView yishengyuyueView =  yishengyuyueService.selectView(ew);
		return R.ok("查询医生预约成功").put("data", yishengyuyueView);
    }

    /**
     * 后端详情
     */
    @RequestMapping("/info")
    public R info(@RequestBody Long id){
        YishengyuyueEntity yishengyuyue = yishengyuyueService.selectById(id);
        return R.ok().put("data", yishengyuyue);
    }

    /**
     * 前端详情
     */
	@RequestMapping("/detail")
    public R detail(@RequestBody Long id){
        YishengyuyueEntity yishengyuyue = yishengyuyueService.selectById(id);
        return R.ok().put("data", yishengyuyue);
    }

    /**
     * 后端保存
     */
    @RequestMapping("/save")
	@SysLog("新增医生预约")
    public R save(@RequestBody YishengyuyueEntity yishengyuyue, HttpServletRequest request){
		// 只保存预约，不在这里触发通知；通知统一在审核通过(shBatch, sfsh=是)时触发
        yishengyuyueService.insert(yishengyuyue);
        return R.ok();
    }

    /**
     * 前端保存
     */
	@SysLog("新增医生预约")
    @RequestMapping("/add")
    public R add(@RequestBody YishengyuyueEntity yishengyuyue, HttpServletRequest request){
		// 只保存预约，不在这里触发通知；通知统一在审核通过(shBatch, sfsh=是)时触发
        yishengyuyueService.insert(yishengyuyue);
        return R.ok();
    }

    /**
     * 是否已为该预约编号生成过通知（用于防重复发送）
     * 说明：本项目“发送通知”的真实机制是插入 jiuzhentongzhi 记录供前端/后台展示。
     */
    private boolean hasNotifications(String yuyuebianhao) {
        if (StringUtils.isBlank(yuyuebianhao)) {
            return false;
        }
        EntityWrapper<JiuzhentongzhiEntity> ew = new EntityWrapper<JiuzhentongzhiEntity>();
        // 依赖 tongzhibeizhu 中包含 “预约编号:xxx” 来去重
        ew.like("tongzhibeizhu", "预约编号:" + yuyuebianhao);
        Integer count = jiuzhentongzhiService.selectCount(ew);
        return count != null && count > 0;
    }

    /**
     * 预约成功后立刻创建全部提醒通知（一次性“发送”所有后续提醒）
     * 注意：这里的“发送”= 立即写入 jiuzhentongzhi 表（用户/后台可立即看到所有提醒记录）
     */
    private void createAllNotifications(YishengyuyueEntity appointment) {
        // 二次检查，避免并发/重复审核导致重复通知
        if (hasNotifications(appointment.getYuyuebianhao())) {
            return;
        }

        Date appointmentTime = appointment.getYuyueshijian();
        if (appointmentTime == null) {
            appointmentTime = new Date();
        }

        // 1) 预约成功通知
        createNotification(appointment, "预约成功通知", appointmentTime);

        // 2) 就诊前 1 天提醒
        Date oneDayBefore = new Date(appointmentTime.getTime() - 24L * 60L * 60L * 1000L);
        createNotification(appointment, "就诊前1天提醒", oneDayBefore);

        // 3) 就诊前 1 小时提醒
        Date oneHourBefore = new Date(appointmentTime.getTime() - 60L * 60L * 1000L);
        createNotification(appointment, "就诊前1小时提醒", oneHourBefore);
    }

    /**
     * 创建单条就诊通知记录
     */
    private void createNotification(YishengyuyueEntity appointment, String type, Date notifyTime) {
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        // 避免用时间戳撞号
        notification.setTongzhibianhao(java.util.UUID.randomUUID().toString());
        notification.setYishengzhanghao(appointment.getYishengzhanghao());
        notification.setDianhua(appointment.getDianhua());
        notification.setJiuzhenshijian(appointment.getYuyueshijian());
        notification.setTongzhishijian(notifyTime);
        notification.setZhanghao(appointment.getZhanghao());
        notification.setShouji(appointment.getShouji());
        // 在通知备注中写入预约编号，作为去重依据
        notification.setTongzhibeizhu(type + " - 预约编号:" + appointment.getYuyuebianhao());
        notification.setAddtime(new Date());

        jiuzhentongzhiService.insert(notification);
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
	@SysLog("修改医生预约")
    public R update(@RequestBody YishengyuyueEntity yishengyuyue, HttpServletRequest request){
        yishengyuyueService.updateById(yishengyuyue);
        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
	@SysLog("删除医生预约")
    public R delete(@RequestBody Long[] ids){
        yishengyuyueService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    /**
     * 审核
     * 约定：sfsh="是" 视为“预约成功”发生的时刻，只在这里触发一次通知
     */
    @RequestMapping("/shBatch")
	@Transactional
	@SysLog("审核医生预约")
    public R update(@RequestBody Long[] ids, String sfsh, String shhf){
        List<YishengyuyueEntity> list = new ArrayList<YishengyuyueEntity>();
        for(Long id : ids) {
            YishengyuyueEntity yishengyuyue = yishengyuyueService.selectById(id);
            yishengyuyue.setSfsh(sfsh);
            yishengyuyue.setShhf(shhf);
            list.add(yishengyuyue);

            // 审核通过（sfsh=是）视为“预约成功”，此刻一次性创建全部提醒通知（防重复）
            if ("是".equals(sfsh) && !hasNotifications(yishengyuyue.getYuyuebianhao())) {
                createAllNotifications(yishengyuyue);
            }
        }
        yishengyuyueService.updateBatchById(list);
        return R.ok();
    }
}
