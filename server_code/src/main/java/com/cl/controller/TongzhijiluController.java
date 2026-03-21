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
    public R page(@RequestParam Map<String, Object> params,TongzhijiluEntity tongzhijilu,
                                                                                                                                                                                HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
                                                                                                                                                                                                        
        
        
        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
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
	@IgnoreAuth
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
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除通知记录")
    public R delete(@RequestBody Long[] ids){
        tongzhijiluService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
	/**
	 * 获取通知类型列表
	 */
    @RequestMapping("/typeList")
    public R typeList(){
    	List<Map<String, Object>> list = new ArrayList<>();
    	list.add(createTypeMap(1, "预约成功通知"));
    	list.add(createTypeMap(2, "就诊前24小时提醒"));
    	list.add(createTypeMap(3, "就诊前1小时提醒"));
    	list.add(createTypeMap(4, "就诊开始提醒"));
        return R.ok().put("data", list);
    }
    
    private Map<String, Object> createTypeMap(Integer value, String label) {
    	Map<String, Object> map = new HashMap<>();
    	map.put("value", value);
    	map.put("label", label);
    	return map;
    }
    
    /**
     * 获取发送状态列表
     */
    @RequestMapping("/sendStatusList")
    public R sendStatusList(){
    	List<Map<String, Object>> list = new ArrayList<>();
    	list.add(createStatusMap(0, "待发送"));
    	list.add(createStatusMap(1, "发送成功"));
    	list.add(createStatusMap(2, "发送失败"));
        return R.ok().put("data", list);
    }
    
    private Map<String, Object> createStatusMap(Integer value, String label) {
    	Map<String, Object> map = new HashMap<>();
    	map.put("value", value);
    	map.put("label", label);
    	return map;
    }
    
    /**
     * 获取接收状态列表
     */
    @RequestMapping("/receiveStatusList")
    public R receiveStatusList(){
    	List<Map<String, Object>> list = new ArrayList<>();
    	list.add(createReceiveMap(0, "未接收"));
    	list.add(createReceiveMap(1, "已接收"));
    	list.add(createReceiveMap(2, "已读"));
        return R.ok().put("data", list);
    }
    
    private Map<String, Object> createReceiveMap(Integer value, String label) {
    	Map<String, Object> map = new HashMap<>();
    	map.put("value", value);
    	map.put("label", label);
    	return map;
    }
    
    /**
     * 重试发送通知
     */
    @RequestMapping("/retry/{id}")
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id){
        boolean success = tongzhijiluService.retrySendNotification(id);
        if (success) {
        	return R.ok("重试发送成功");
        } else {
        	return R.error("重试发送失败");
        }
    }
    
    /**
     * 批量重试发送
     */
    @RequestMapping("/retryBatch")
    @SysLog("批量重试发送通知")
    public R retryBatch(@RequestBody Long[] ids){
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
        return R.ok("批量重试完成，成功：" + successCount + "，失败：" + failCount);
    }
    
    /**
     * 标记为已读
     */
    @RequestMapping("/markRead/{id}")
    @SysLog("标记通知为已读")
    public R markRead(@PathVariable("id") Long id){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        if (tongzhijilu == null) {
            return R.error("通知记录不存在");
        }
        tongzhijilu.setJieshouzhuangtai(2); // 已读
        tongzhijilu.setJieshoushijian(new Date());
        tongzhijiluService.updateById(tongzhijilu);
        return R.ok("标记已读成功");
    }
    
    /**
     * 获取统计信息
     */
    @RequestMapping("/statistics")
    public R statistics(){
        // 统计各状态数量
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        
        // 待发送
        wrapper.eq("fasongzhuangtai", 0);
        int pendingCount = tongzhijiluService.selectCount(wrapper);
        
        // 发送成功
        wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 1);
        int successCount = tongzhijiluService.selectCount(wrapper);
        
        // 发送失败
        wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 2);
        int failCount = tongzhijiluService.selectCount(wrapper);
        
        // 需要重试（失败且重试次数小于3）
        wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 2);
        wrapper.lt("chongshicishu", 3);
        int retryCount = tongzhijiluService.selectCount(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("pendingCount", pendingCount);
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("retryCount", retryCount);
        
        return R.ok().put("data", result);
    }
    







}
