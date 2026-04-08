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
import com.cl.service.TongzhiService;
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
 * @date 2025-04-08
 */
@RestController
@RequestMapping("/tongzhijilu")
public class TongzhijiluController {
    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Autowired
    private TongzhiService tongzhiService;

    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

        // 根据发送状态筛选
        if (tongzhijilu.getFasongzhuangtai() != null) {
            ew.eq("fasongzhuangtai", tongzhijilu.getFasongzhuangtai());
        }

        // 根据接收状态筛选
        if (tongzhijilu.getJieshouzhuangtai() != null) {
            ew.eq("jieshouzhuangtai", tongzhijilu.getJieshouzhuangtai());
        }

        // 根据处理状态筛选
        if (tongzhijilu.getChulizhuangtai() != null) {
            ew.eq("chulizhuangtai", tongzhijilu.getChulizhuangtai());
        }

        // 根据用户账号筛选
        if (StringUtils.isNotBlank(tongzhijilu.getZhanghao())) {
            ew.like("zhanghao", tongzhijilu.getZhanghao());
        }

        // 根据预约编号筛选
        if (StringUtils.isNotBlank(tongzhijilu.getYuyuebianhao())) {
            ew.like("yuyuebianhao", tongzhijilu.getYuyuebianhao());
        }

        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 前端列表
     */
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (tableName.equals("yonghu")) {
            tongzhijilu.setZhanghao((String) request.getSession().getAttribute("username"));
        }

        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/lists")
    public R list(TongzhijiluEntity tongzhijilu) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.allEq(MPUtil.allEQMapPre(tongzhijilu, "tongzhijilu"));
        return R.ok().put("data", tongzhijiluService.selectListView(ew));
    }

    /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(TongzhijiluEntity tongzhijilu) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.allEq(MPUtil.allEQMapPre(tongzhijilu, "tongzhijilu"));
        TongzhijiluView tongzhijiluView = tongzhijiluService.selectView(ew);
        return R.ok("查询通知记录成功").put("data", tongzhijiluView);
    }

    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }

    /**
     * 前端详情
     */
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }

    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @SysLog("新增通知记录")
    public R save(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request) {
        tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }

    /**
     * 前端保存
     */
    @SysLog("新增通知记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request) {
        tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知记录")
    public R update(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request) {
        tongzhijiluService.updateById(tongzhijilu);
        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除通知记录")
    public R delete(@RequestBody Long[] ids) {
        tongzhijiluService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    /**
     * 重试发送失败的通知
     */
    @RequestMapping("/retry")
    @SysLog("重试发送通知")
    public R retry(@RequestBody Long[] ids) {
        int successCount = 0;
        int failCount = 0;

        for (Long id : ids) {
            TongzhijiluEntity tongzhi = tongzhijiluService.selectById(id);
            if (tongzhi != null) {
                boolean success = tongzhiService.sendNotification(tongzhi);
                if (success) {
                    successCount++;
                } else {
                    failCount++;
                }
            }
        }

        return R.ok().put("msg", "重试完成：成功" + successCount + "条，失败" + failCount + "条");
    }

    /**
     * 批量重试所有失败的通知
     */
    @RequestMapping("/retryAll")
    @SysLog("批量重试所有失败通知")
    public R retryAll() {
        tongzhiService.retryFailedNotifications();
        return R.ok("批量重试任务已启动");
    }

    /**
     * 处理发送失败的通知
     */
    @RequestMapping("/handle")
    @Transactional
    @SysLog("处理通知记录")
    public R handle(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String chulibeizhu = (String) params.get("chulibeizhu");

        TongzhijiluEntity tongzhi = tongzhijiluService.selectById(id);
        if (tongzhi == null) {
            return R.error("通知记录不存在");
        }

        tongzhi.setChulizhuangtai(TongzhiService.CHULI_STATUS_PROCESSED);
        tongzhi.setChulibeizhu(chulibeizhu);
        tongzhi.setChulishijian(new Date());
        tongzhijiluService.updateById(tongzhi);

        return R.ok("处理成功");
    }

    /**
     * 获取发送失败的通知列表
     */
    @RequestMapping("/failedList")
    public R failedList() {
        List<TongzhijiluEntity> list = tongzhijiluService.selectFailedList();
        return R.ok().put("data", list);
    }

    /**
     * 获取需要重试的通知列表
     */
    @RequestMapping("/retryList")
    public R retryList() {
        List<TongzhijiluEntity> list = tongzhijiluService.selectRetryList(TongzhiService.MAX_RETRY_COUNT);
        return R.ok().put("data", list);
    }

    /**
     * 标记通知为已读
     */
    @RequestMapping("/markRead/{id}")
    @SysLog("标记通知已读")
    public R markRead(@PathVariable("id") Long id) {
        tongzhiService.markAsRead(id);
        return R.ok("标记成功");
    }

    /**
     * 批量标记已读
     */
    @RequestMapping("/markReadBatch")
    @Transactional
    @SysLog("批量标记通知已读")
    public R markReadBatch(@RequestBody Long[] ids) {
        for (Long id : ids) {
            tongzhiService.markAsRead(id);
        }
        return R.ok("批量标记成功");
    }

    /**
     * 获取用户未读通知数量
     */
    @RequestMapping("/unreadCount")
    public R unreadCount(HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (!tableName.equals("yonghu")) {
            return R.ok().put("count", 0);
        }

        String zhanghao = (String) request.getSession().getAttribute("username");
        int count = tongzhiService.getUnreadCount(zhanghao);
        return R.ok().put("count", count);
    }

    /**
     * 获取用户的所有通知
     */
    @RequestMapping("/myNotifications")
    public R myNotifications(HttpServletRequest request) {
        String tableName = request.getSession().getAttribute("tableName").toString();
        if (!tableName.equals("yonghu")) {
            return R.ok().put("data", new ArrayList<>());
        }

        String zhanghao = (String) request.getSession().getAttribute("username");
        List<TongzhijiluEntity> list = tongzhiService.getUserNotifications(zhanghao);
        return R.ok().put("data", list);
    }

    /**
     * 根据预约编号查询通知记录
     */
    @RequestMapping("/byYuyue/{yuyuebianhao}")
    public R byYuyue(@PathVariable("yuyuebianhao") String yuyuebianhao) {
        List<TongzhijiluEntity> list = tongzhijiluService.selectByYuyuebianhao(yuyuebianhao);
        return R.ok().put("data", list);
    }

    /**
     * 统计通知发送情况
     */
    @RequestMapping("/statistics")
    public R statistics() {
        Map<String, Object> result = new HashMap<>();

        // 总通知数
        int total = tongzhijiluService.selectCount(new EntityWrapper<>());
        result.put("total", total);

        // 发送成功数
        int success = tongzhijiluService.selectCount(
                new EntityWrapper<TongzhijiluEntity>().eq("fasongzhuangtai", TongzhiService.FASONG_STATUS_SUCCESS));
        result.put("success", success);

        // 发送失败数
        int failed = tongzhijiluService.selectCount(
                new EntityWrapper<TongzhijiluEntity>().eq("fasongzhuangtai", TongzhiService.FASONG_STATUS_FAILED));
        result.put("failed", failed);

        // 待发送数
        int pending = tongzhijiluService.selectCount(
                new EntityWrapper<TongzhijiluEntity>().eq("fasongzhuangtai", TongzhiService.FASONG_STATUS_PENDING));
        result.put("pending", pending);

        // 未处理数
        int unprocessed = tongzhijiluService.selectCount(
                new EntityWrapper<TongzhijiluEntity>().eq("chulizhuangtai", TongzhiService.CHULI_STATUS_UNPROCESSED));
        result.put("unprocessed", unprocessed);

        return R.ok().put("data", result);
    }
}
