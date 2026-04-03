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

import com.cl.entity.TongzhisongjiluEntity;
import com.cl.entity.view.TongzhisongjiluView;

import com.cl.service.TongzhisongjiluService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

@RestController
@RequestMapping("/tongzhisongjilu")
public class TongzhisongjiluController {
    @Autowired
    private TongzhisongjiluService tongzhisongjiluService;

    @Autowired
    private TokenService tokenService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhisongjiluEntity tongzhisongjilu,
                                                                                        HttpServletRequest request){
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yisheng")) {
            tongzhisongjilu.setYishengzhanghao((String)request.getSession().getAttribute("username"));
        }
        if(tableName.equals("yonghu")) {
            tongzhisongjilu.setZhanghao((String)request.getSession().getAttribute("username"));
        }
        EntityWrapper<TongzhisongjiluEntity> ew = new EntityWrapper<TongzhisongjiluEntity>();
        PageUtils page = tongzhisongjiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhisongjilu), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhisongjiluEntity tongzhisongjilu,
		HttpServletRequest request){
        EntityWrapper<TongzhisongjiluEntity> ew = new EntityWrapper<TongzhisongjiluEntity>();
		PageUtils page = tongzhisongjiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhisongjilu), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R list( TongzhisongjiluEntity tongzhisongjilu){
       	EntityWrapper<TongzhisongjiluEntity> ew = new EntityWrapper<TongzhisongjiluEntity>();
      	ew.allEq(MPUtil.allEQMapPre( tongzhisongjilu, "tongzhisongjilu"));
        return R.ok().put("data", tongzhisongjiluService.selectListView(ew));
    }

	 @RequestMapping("/query")
    public R query(TongzhisongjiluEntity tongzhisongjilu){
        EntityWrapper< TongzhisongjiluEntity> ew = new EntityWrapper< TongzhisongjiluEntity>();
 		ew.allEq(MPUtil.allEQMapPre( tongzhisongjilu, "tongzhisongjilu"));
		TongzhisongjiluView tongzhisongjiluView =  tongzhisongjiluService.selectView(ew);
		return R.ok("查询通知发送记录成功").put("data", tongzhisongjiluView);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhisongjiluEntity tongzhisongjilu = tongzhisongjiluService.selectById(id);
		tongzhisongjilu = tongzhisongjiluService.selectView(new EntityWrapper<TongzhisongjiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhisongjilu);
    }

	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhisongjiluEntity tongzhisongjilu = tongzhisongjiluService.selectById(id);
		tongzhisongjilu = tongzhisongjiluService.selectView(new EntityWrapper<TongzhisongjiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhisongjilu);
    }

    @RequestMapping("/save")
    @SysLog("新增通知发送记录")
    public R save(@RequestBody TongzhisongjiluEntity tongzhisongjilu, HttpServletRequest request){
        tongzhisongjiluService.insert(tongzhisongjilu);
        return R.ok();
    }

    @SysLog("新增通知发送记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhisongjiluEntity tongzhisongjilu, HttpServletRequest request){
        tongzhisongjiluService.insert(tongzhisongjilu);
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知发送记录")
    public R update(@RequestBody TongzhisongjiluEntity tongzhisongjilu, HttpServletRequest request){
        tongzhisongjiluService.updateById(tongzhisongjilu);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除通知发送记录")
    public R delete(@RequestBody Long[] ids){
        tongzhisongjiluService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public R value(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName,HttpServletRequest request) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", MPUtil.camelToSnake(xColumnName));
        params.put("yColumn", MPUtil.camelToSnake(yColumnName));
        EntityWrapper<TongzhisongjiluEntity> ew = new EntityWrapper<TongzhisongjiluEntity>();
        List<Map<String, Object>> result = MPUtil.snakeListToCamel(tongzhisongjiluService.selectValue(params, ew));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }

    @RequestMapping("/group/{columnName}")
    public R group(@PathVariable("columnName") String columnName,HttpServletRequest request) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("column", MPUtil.camelToSnake(columnName));
        EntityWrapper<TongzhisongjiluEntity> ew = new EntityWrapper<TongzhisongjiluEntity>();
        List<Map<String, Object>> result = MPUtil.snakeListToCamel(tongzhisongjiluService.selectValue(params, ew));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }

    @RequestMapping("/chuli")
    @Transactional
    @SysLog("处理通知发送记录")
    public R chuli(@RequestBody TongzhisongjiluEntity tongzhisongjilu, HttpServletRequest request){
        String tableName = request.getSession().getAttribute("tableName").toString();
        String username = (String)request.getSession().getAttribute("username");
        tongzhisongjilu.setChuliren(username);
        tongzhisongjilu.setChulishijian(new Date());
        tongzhisongjiluService.updateById(tongzhisongjilu);
        return R.ok();
    }

    @RequestMapping("/retry/{id}")
    @Transactional
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id, HttpServletRequest request){
        TongzhisongjiluEntity tongzhisongjilu = tongzhisongjiluService.selectById(id);
        if(tongzhisongjilu == null) {
            return R.error("记录不存在");
        }

        tongzhisongjilu.setFasongzhuangtai("发送中");
        tongzhisongjilu.setZhongcishu(tongzhisongjilu.getZhongcishu() + 1);
        tongzhisongjilu.setZuizhongshijian(new Date());
        tongzhisongjiluService.updateById(tongzhisongjilu);

        boolean success = sendNotification(tongzhisongjilu);

        if(success) {
            tongzhisongjilu.setFasongzhuangtai("发送成功");
            tongzhisongjilu.setShijifasongshijian(new Date());
            tongzhisongjilu.setJieshouzhuangtai("已接收");
            tongzhisongjilu.setChulizhuangtai("已处理");
            tongzhisongjilu.setCuowuxinxi("");
        } else {
            tongzhisongjilu.setFasongzhuangtai("发送失败");
            tongzhisongjilu.setCuowuxinxi("重试发送失败");
        }
        tongzhisongjiluService.updateById(tongzhisongjilu);

        return success ? R.ok("重试发送成功") : R.error("重试发送失败");
    }

    @RequestMapping("/batchRetry")
    @Transactional
    @SysLog("批量重试发送通知")
    public R batchRetry(@RequestBody Long[] ids, HttpServletRequest request){
        int successCount = 0;
        int failCount = 0;

        for(Long id : ids) {
            TongzhisongjiluEntity tongzhisongjilu = tongzhisongjiluService.selectById(id);
            if(tongzhisongjilu == null) {
                failCount++;
                continue;
            }

            tongzhisongjilu.setFasongzhuangtai("发送中");
            tongzhisongjilu.setZhongcishu(tongzhisongjilu.getZhongcishu() + 1);
            tongzhisongjilu.setZuizhongshijian(new Date());
            tongzhisongjiluService.updateById(tongzhisongjilu);

            boolean success = sendNotification(tongzhisongjilu);

            if(success) {
                tongzhisongjilu.setFasongzhuangtai("发送成功");
                tongzhisongjilu.setShijifasongshijian(new Date());
                tongzhisongjilu.setJieshouzhuangtai("已接收");
                tongzhisongjilu.setChulizhuangtai("已处理");
                tongzhisongjilu.setCuowuxinxi("");
                successCount++;
            } else {
                tongzhisongjilu.setFasongzhuangtai("发送失败");
                tongzhisongjilu.setCuowuxinxi("重试发送失败");
                failCount++;
            }
            tongzhisongjiluService.updateById(tongzhisongjilu);
        }

        return R.ok().put("successCount", successCount).put("failCount", failCount);
    }

    private boolean sendNotification(TongzhisongjiluEntity tongzhisongjilu) {
        try {
            Thread.sleep(100);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
