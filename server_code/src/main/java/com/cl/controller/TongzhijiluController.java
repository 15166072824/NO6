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
import com.cl.service.AppointmentNotificationService;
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

    @Autowired
    private AppointmentNotificationService appointmentNotificationService;









    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhijiluEntity tongzhijilu,
                                                                                                                                            HttpServletRequest request){
                    String tableName = request.getSession().getAttribute("tableName").toString();
                                                                        if(tableName.equals("yisheng")) {
                    tongzhijilu.setYishengzhanghao((String)request.getSession().getAttribute("username"));
                                    }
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
     * 标记接收状态为已读
     */
    @RequestMapping("/markRead/{id}")
    @Transactional
    @SysLog("标记通知已读")
    public R markRead(@PathVariable("id") Long id, HttpServletRequest request){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        if(tongzhijilu == null) {
            return R.error("通知记录不存在");
        }
        tongzhijilu.setJieshouzhuangtai(2); // 已读
        tongzhijilu.setJieshoushijian(new Date());
        tongzhijiluService.updateById(tongzhijilu);
        return R.ok();
    }

    /**
     * 重试发送失败的通知
     */
    @RequestMapping("/retry/{id}")
    @Transactional
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id, HttpServletRequest request){
        boolean success = appointmentNotificationService.retryNotification(id);
        if(success) {
            return R.ok("重试成功");
        } else {
            return R.error("重试失败，请检查通知状态或重试次数");
        }
    }

    /**
     * 批量重试发送失败的通知
     */
    @RequestMapping("/retryBatch")
    @Transactional
    @SysLog("批量重试发送通知")
    public R retryBatch(@RequestBody Long[] ids){
        int successCount = 0;
        int failCount = 0;
        for(Long id : ids) {
            boolean success = appointmentNotificationService.retryNotification(id);
            if(success) {
                successCount++;
            } else {
                failCount++;
            }
        }
        return R.ok("批量重试完成，成功：" + successCount + "，失败：" + failCount);
    }

    /**
     * 管理员手动标记通知为已处理
     * 用于处理发送失败且无法自动恢复的通知
     */
    @RequestMapping("/markHandled/{id}")
    @Transactional
    @SysLog("标记通知已处理")
    public R markHandled(@PathVariable("id") Long id, @RequestParam(required = false) String beizhu, HttpServletRequest request){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        if(tongzhijilu == null) {
            return R.error("通知记录不存在");
        }
        // 只有发送失败的通知才能标记为已处理
        if(tongzhijilu.getFasongzhuangtai() != 2) {
            return R.error("只有发送失败的通知才能标记为已处理");
        }
        // 标记为已处理状态（状态码3）
        tongzhijilu.setFasongzhuangtai(3);
        String shibaiyuanyin = "管理员手动处理";
        if(beizhu != null && !beizhu.isEmpty()) {
            shibaiyuanyin += "：" + beizhu;
        }
        tongzhijilu.setShibaiyuanyin(shibaiyuanyin);
        tongzhijiluService.updateById(tongzhijilu);
        return R.ok("通知已标记为已处理");
    }

    /**
     * 批量标记通知为已处理
     */
    @RequestMapping("/markHandledBatch")
    @Transactional
    @SysLog("批量标记通知已处理")
    public R markHandledBatch(@RequestBody Long[] ids, @RequestParam(required = false) String beizhu){
        int count = 0;
        for(Long id : ids) {
            TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
            if(tongzhijilu != null && tongzhijilu.getFasongzhuangtai() == 2) {
                tongzhijilu.setFasongzhuangtai(3);
                String shibaiyuanyin = "管理员手动处理";
                if(beizhu != null && !beizhu.isEmpty()) {
                    shibaiyuanyin += "：" + beizhu;
                }
                tongzhijilu.setShibaiyuanyin(shibaiyuanyin);
                tongzhijiluService.updateById(tongzhijilu);
                count++;
            }
        }
        return R.ok("成功标记" + count + "条通知为已处理");
    }

    /**
     * 获取用户的未读通知数量
     */
    @RequestMapping("/unreadCount")
    public R unreadCount(HttpServletRequest request){
        String tableName = request.getSession().getAttribute("tableName").toString();
        String username = (String)request.getSession().getAttribute("username");
        
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("zhanghao", username);
        ew.eq("fasongzhuangtai", 1); // 发送成功
        ew.andNew().eq("jieshouzhuangtai", 0).or().eq("jieshouzhuangtai", 1); // 未接收或已接收但未读
        
        int count = tongzhijiluService.selectCount(ew);
        return R.ok().put("data", count);
    }

    /**
     * 获取通知统计信息
     */
    @RequestMapping("/statistics")
    public R statistics(HttpServletRequest request){
        // 发送状态统计
        List<Map<String, Object>> statusStats = new ArrayList<>();
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<>();
        
        // 发送成功
        int successCount = tongzhijiluService.selectCount(ew.clone().eq("fasongzhuangtai", 1));
        Map<String, Object> success = new HashMap<>();
        success.put("name", "发送成功");
        success.put("value", successCount);
        statusStats.add(success);
        
        // 发送失败
        int failCount = tongzhijiluService.selectCount(ew.clone().eq("fasongzhuangtai", 2));
        Map<String, Object> fail = new HashMap<>();
        fail.put("name", "发送失败");
        fail.put("value", failCount);
        statusStats.add(fail);
        
        // 已处理（管理员手动处理）
        int handledCount = tongzhijiluService.selectCount(ew.clone().eq("fasongzhuangtai", 3));
        Map<String, Object> handled = new HashMap<>();
        handled.put("name", "已处理");
        handled.put("value", handledCount);
        statusStats.add(handled);
        
        // 接收状态统计
        List<Map<String, Object>> receiveStats = new ArrayList<>();
        
        // 未接收
        int unreceivedCount = tongzhijiluService.selectCount(ew.clone().eq("jieshouzhuangtai", 0));
        Map<String, Object> unreceived = new HashMap<>();
        unreceived.put("name", "未接收");
        unreceived.put("value", unreceivedCount);
        receiveStats.add(unreceived);
        
        // 已接收
        int receivedCount = tongzhijiluService.selectCount(ew.clone().eq("jieshouzhuangtai", 1));
        Map<String, Object> received = new HashMap<>();
        received.put("name", "已接收");
        received.put("value", receivedCount);
        receiveStats.add(received);
        
        // 已读
        int readCount = tongzhijiluService.selectCount(ew.clone().eq("jieshouzhuangtai", 2));
        Map<String, Object> read = new HashMap<>();
        read.put("name", "已读");
        read.put("value", readCount);
        receiveStats.add(read);
        
        Map<String, Object> result = new HashMap<>();
        result.put("statusStats", statusStats);
        result.put("receiveStats", receiveStats);
        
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
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yisheng")) {
            tongzhijilu.setYishengzhanghao((String)request.getSession().getAttribute("username"));
        }
        if(tableName.equals("yonghu")) {
            tongzhijilu.setZhanghao((String)request.getSession().getAttribute("username"));
        }
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        int count = tongzhijiluService.selectCount(MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", count);
    }



}
