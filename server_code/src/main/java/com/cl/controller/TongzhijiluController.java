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
    public R page(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

        // 支持按发送状态筛选
        if (tongzhijilu.getFasongzhuangtai() != null) {
            ew.eq("fasongzhuangtai", tongzhijilu.getFasongzhuangtai());
        }
        // 支持按接收状态筛选
        if (tongzhijilu.getJieshouzhuangtai() != null) {
            ew.eq("jieshouzhuangtai", tongzhijilu.getJieshouzhuangtai());
        }
        // 支持按处理状态筛选
        if (tongzhijilu.getChulizhuangtai() != null) {
            ew.eq("chulizhuangtai", tongzhijilu.getChulizhuangtai());
        }
        // 支持按通知类型筛选
        if (tongzhijilu.getTongzhileixing() != null) {
            ew.eq("tongzhileixing", tongzhijilu.getTongzhileixing());
        }
        // 支持按预约编号模糊查询
        if (StringUtils.isNotBlank(tongzhijilu.getYuyuebianhao())) {
            ew.like("yuyuebianhao", tongzhijilu.getYuyuebianhao());
        }
        // 支持按用户账号模糊查询
        if (StringUtils.isNotBlank(tongzhijilu.getZhanghao())) {
            ew.like("zhanghao", tongzhijilu.getZhanghao());
        }

        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }


    /**
     * 前端列表
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request) {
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
     * 重试发送通知
     */
    @RequestMapping("/retry/{id}")
    @Transactional
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id) {
        boolean success = tongzhijiluService.retrySendNotification(id);
        if (success) {
            return R.ok("重试发送成功");
        } else {
            return R.error("重试发送失败，请检查失败原因或联系管理员");
        }
    }

    /**
     * 批量重试发送
     */
    @RequestMapping("/retryBatch")
    @Transactional
    @SysLog("批量重试发送通知")
    public R retryBatch(@RequestBody Long[] ids) {
        int successCount = 0;
        int failCount = 0;
        for (Long id : ids) {
            boolean success = tongzhijiluService.retrySendNotification(id);
            if (success) {
                successCount++;
            } else {
                failCount++;
            }
        }
        return R.ok("批量重试完成：成功" + successCount + "条，失败" + failCount + "条");
    }

    /**
     * 处理通知记录
     */
    @RequestMapping("/handle")
    @Transactional
    @SysLog("处理通知记录")
    public R handle(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String beizhu = params.get("beizhu") != null ? params.get("beizhu").toString() : "";
        boolean success = tongzhijiluService.handleNotification(id, beizhu);
        if (success) {
            return R.ok("处理成功");
        } else {
            return R.error("处理失败");
        }
    }

    /**
     * 批量处理通知记录
     */
    @RequestMapping("/handleBatch")
    @Transactional
    @SysLog("批量处理通知记录")
    public R handleBatch(@RequestBody Map<String, Object> params) {
        List<Integer> idList = (List<Integer>) params.get("ids");
        String beizhu = params.get("beizhu") != null ? params.get("beizhu").toString() : "";
        int successCount = 0;
        for (Integer id : idList) {
            boolean success = tongzhijiluService.handleNotification(Long.valueOf(id), beizhu);
            if (success) {
                successCount++;
            }
        }
        return R.ok("批量处理完成：成功" + successCount + "条");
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
     * 获取待处理的通知列表
     */
    @RequestMapping("/pendingList")
    public R pendingList(@RequestParam Map<String, Object> params) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("chulizhuangtai", 0);
        ew.andNew().eq("fasongzhuangtai", 2).or().eq("jieshouzhuangtai", 2);
        ew.orderBy("addtime", false);
        PageUtils page = tongzhijiluService.queryPage(params, ew);
        return R.ok().put("data", page);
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
     * 总数量
     */
    @RequestMapping("/count")
    public R count(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu, HttpServletRequest request) {
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        int count = tongzhijiluService.selectCount(MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", count);
    }

    /**
     * 获取统计信息
     */
    @RequestMapping("/statistics")
    public R statistics() {
        Map<String, Object> result = new HashMap<>();
        
        // 总通知数
        int totalCount = tongzhijiluService.selectCount(new EntityWrapper<TongzhijiluEntity>());
        result.put("totalCount", totalCount);
        
        // 发送成功数
        int successCount = tongzhijiluService.selectCount(
                new EntityWrapper<TongzhijiluEntity>().eq("fasongzhuangtai", 1));
        result.put("successCount", successCount);
        
        // 发送失败数
        int failedCount = tongzhijiluService.selectCount(
                new EntityWrapper<TongzhijiluEntity>().eq("fasongzhuangtai", 2));
        result.put("failedCount", failedCount);
        
        // 待发送数
        int pendingCount = tongzhijiluService.selectCount(
                new EntityWrapper<TongzhijiluEntity>().eq("fasongzhuangtai", 0));
        result.put("pendingCount", pendingCount);
        
        // 待处理数（发送失败或接收失败且未处理）
        int unhandledCount = tongzhijiluService.selectCount(
                new EntityWrapper<TongzhijiluEntity>()
                        .eq("chulizhuangtai", 0)
                        .andNew()
                        .eq("fasongzhuangtai", 2)
                        .or()
                        .eq("jieshouzhuangtai", 2));
        result.put("unhandledCount", unhandledCount);
        
        return R.ok().put("data", result);
    }

}
