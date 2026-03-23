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
    public R page(@RequestParam Map<String, Object> params,TongzhijiluEntity tongzhijilu,
                                                                                                                                                    HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        
        // 根据参数添加查询条件
        if(params.get("yuyuebianhao") != null && !"".equals(params.get("yuyuebianhao"))) {
            ew.like("yuyuebianhao", params.get("yuyuebianhao").toString());
        }
        if(params.get("zhanghao") != null && !"".equals(params.get("zhanghao"))) {
            ew.like("zhanghao", params.get("zhanghao").toString());
        }
        if(params.get("jieshouzhuangtai") != null && !"".equals(params.get("jieshouzhuangtai"))) {
            ew.eq("jieshouzhuangtai", params.get("jieshouzhuangtai").toString());
        }
        if(params.get("zuizhongzhuangtai") != null && !"".equals(params.get("zuizhongzhuangtai"))) {
            ew.eq("zuizhongzhuangtai", params.get("zuizhongzhuangtai").toString());
        }
                                                                                                                                                                                                        
        
        
        PageUtils page = tongzhijiluService.queryPage(params);
        return R.ok().put("data", page);
    }









    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhijiluEntity tongzhijilu,
		HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

		PageUtils page = tongzhijiluService.queryPage(params);
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( TongzhijiluEntity tongzhijilu){
       	EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
      	ew.allEq(MPUtil.allEQMapPre( tongzhijilu, "tongzhijilu")); 
        return R.ok().put("data", tongzhijiluService.selectList(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(TongzhijiluEntity tongzhijilu){
        EntityWrapper< TongzhijiluEntity> ew = new EntityWrapper< TongzhijiluEntity>();
 		ew.allEq(MPUtil.allEQMapPre( tongzhijilu, "tongzhijilu")); 
		TongzhijiluEntity tongzhijiluView =  tongzhijiluService.selectOne(ew);
		return R.ok("查询通知记录成功").put("data", tongzhijiluView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        return R.ok().put("data", tongzhijilu);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        return R.ok().put("data", tongzhijilu);
    }
    



    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @SysLog("新增通知记录")
    public R save(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(tongzhijilu);
        tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @SysLog("新增通知记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(tongzhijilu);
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
        //ValidatorUtils.validateEntity(tongzhijilu);
        tongzhijiluService.updateById(tongzhijilu);//全部更新
        return R.ok();
    }

    /**
     * 处理通知记录（管理员处理失败的通知）
     */
    @RequestMapping("/handle")
    @Transactional
    @SysLog("处理通知记录")
    public R handle(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
        TongzhijiluEntity entity = tongzhijiluService.selectById(tongzhijilu.getId());
        if(entity == null) {
            return R.error("记录不存在");
        }
        
        // 更新处理备注
        if(StringUtils.isNotBlank(tongzhijilu.getChulibeizhu())) {
            entity.setChulibeizhu(tongzhijilu.getChulibeizhu());
        }
        
        // 管理员可以手动标记为成功或失败
        if(StringUtils.isNotBlank(tongzhijilu.getZuizhongzhuangtai())) {
            entity.setZuizhongzhuangtai(tongzhijilu.getZuizhongzhuangtai());
        }
        
        tongzhijiluService.updateById(entity);
        return R.ok("处理成功");
    }

    /**
     * 重试发送通知
     */
    @RequestMapping("/retry/{id}")
    @Transactional
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id){
        boolean success = tongzhijiluService.retrySend(id);
        if(success) {
            return R.ok("重试发送成功");
        } else {
            return R.error("重试发送失败，请检查重试次数或手动处理");
        }
    }

    /**
     * 批量重试发送通知
     */
    @RequestMapping("/retryBatch")
    @Transactional
    @SysLog("批量重试发送通知")
    public R retryBatch(@RequestBody Long[] ids){
        int successCount = tongzhijiluService.retryBatch(ids);
        return R.ok("成功重试" + successCount + "条记录");
    }

    /**
     * 获取发送失败的通知列表
     */
    @RequestMapping("/failList")
    public R failList(@RequestParam Map<String, Object> params, HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("jieshouzhuangtai", "发送失败");
        
        PageUtils page = tongzhijiluService.queryPage(params);
        return R.ok().put("data", page);
    }

    /**
     * 获取统计信息
     */
    @RequestMapping("/statistics")
    public R statistics(HttpServletRequest request){
        // 总通知数
        int totalCount = tongzhijiluService.selectCount(null);
        
        // 发送成功数
        EntityWrapper<TongzhijiluEntity> successEw = new EntityWrapper<>();
        successEw.eq("jieshouzhuangtai", "发送成功");
        int successCount = tongzhijiluService.selectCount(successEw);
        
        // 发送失败数
        EntityWrapper<TongzhijiluEntity> failEw = new EntityWrapper<>();
        failEw.eq("jieshouzhuangtai", "发送失败");
        int failCount = tongzhijiluService.selectCount(failEw);
        
        // 待发送数
        EntityWrapper<TongzhijiluEntity> pendingEw = new EntityWrapper<>();
        pendingEw.eq("jieshouzhuangtai", "待发送");
        int pendingCount = tongzhijiluService.selectCount(pendingEw);
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("pendingCount", pendingCount);
        result.put("successRate", totalCount > 0 ? String.format("%.2f%%", (successCount * 100.0 / totalCount)) : "0.00%");
        
        return R.ok().put("data", result);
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
     * 总数量
     */
    @RequestMapping("/count")
    public R count(@RequestParam Map<String, Object> params,TongzhijiluEntity tongzhijilu, HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        int count = tongzhijiluService.selectCount(MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", count);
    }



}
