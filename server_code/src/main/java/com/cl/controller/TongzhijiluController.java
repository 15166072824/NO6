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
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.view.TongzhijiluView;

import com.cl.service.TongzhijiluService;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

@RestController
@RequestMapping("/tongzhijilu")
public class TongzhijiluController {
    @Autowired
    private TongzhijiluService tongzhijiluService;
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhijiluEntity tongzhijilu,
                                                                                    HttpServletRequest request){
                    String tableName = request.getSession().getAttribute("tableName").toString();
                                                                        if(tableName.equals("yonghu")) {
                    tongzhijilu.setZhanghao((String)request.getSession().getAttribute("username"));
                                    }
                                                                                            EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
                                                                                                                                                                                                        
        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhijiluEntity tongzhijilu,
		HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

		PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

	@RequestMapping("/lists")
    public R list( TongzhijiluEntity tongzhijilu){
       	EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
      	ew.allEq(MPUtil.allEQMapPre( tongzhijilu, "tongzhijilu")); 
        return R.ok().put("data", tongzhijiluService.selectListView(ew));
    }

	@RequestMapping("/query")
    public R query(TongzhijiluEntity tongzhijilu){
        EntityWrapper< TongzhijiluEntity> ew = new EntityWrapper< TongzhijiluEntity>();
 		ew.allEq(MPUtil.allEQMapPre( tongzhijilu, "tongzhijilu")); 
		TongzhijiluView tongzhijiluView =  tongzhijiluService.selectView(ew);
		return R.ok("查询通知记录成功").put("data", tongzhijiluView);
    }
	
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
		tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }

	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
		tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }
    
    @RequestMapping("/save")
    @SysLog("新增通知记录")
    public R save(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
    	tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }
    
    @SysLog("新增通知记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
    	tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知记录")
    public R update(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
        tongzhijiluService.updateById(tongzhijilu);
        return R.ok();
    }
    
    @RequestMapping("/retry/{id}")
    @Transactional
    @SysLog("重试发送通知")
    public R retry(@PathVariable("id") Long id, HttpServletRequest request){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        if(tongzhijilu != null) {
            tongzhijilu.setChongshicishu(tongzhijilu.getChongshicishu() + 1);
            tongzhijilu.setZuijinchongshishijian(new Date());
            tongzhijilu.setSongzhuangtai("发送中");
            tongzhijiluService.updateById(tongzhijilu);
            
            Wrapper<JiuzhentongzhiEntity> notificationWrapper = new EntityWrapper<>();
            notificationWrapper.eq("tongzhibianhao", tongzhijilu.getTongzhibianhao());
            JiuzhentongzhiEntity jiuzhentongzhi = jiuzhentongzhiService.selectOne(notificationWrapper);
            
            if (jiuzhentongzhi != null) {
                jiuzhentongzhi.setChongshicishu(jiuzhentongzhi.getChongshicishu() + 1);
                jiuzhentongzhi.setSongzhuangtai("发送中");
                jiuzhentongzhiService.updateById(jiuzhentongzhi);
            }
            
            boolean sendSuccess = false;
            String errorMessage = null;
            
            try {
                sendSuccess = sendNotification(tongzhijilu);
            } catch (Exception e) {
                errorMessage = e.getMessage();
            }
            
            if (sendSuccess) {
                tongzhijilu.setSongzhuangtai("发送成功");
                if (jiuzhentongzhi != null) {
                    jiuzhentongzhi.setSongzhuangtai("发送成功");
                    jiuzhentongzhiService.updateById(jiuzhentongzhi);
                }
            } else {
                tongzhijilu.setSongzhuangtai("发送失败");
                tongzhijilu.setCuowuxinxi(errorMessage != null ? errorMessage : "重试发送失败");
                if (jiuzhentongzhi != null) {
                    jiuzhentongzhi.setSongzhuangtai("发送失败");
                    jiuzhentongzhi.setCuowuxinxi(errorMessage != null ? errorMessage : "重试发送失败");
                    jiuzhentongzhiService.updateById(jiuzhentongzhi);
                }
                tongzhijiluService.updateById(tongzhijilu);
                return R.error("重试发送失败：" + (errorMessage != null ? errorMessage : "重试发送失败"));
            }
            
            tongzhijiluService.updateById(tongzhijilu);
        }
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除通知记录")
    public R delete(@RequestBody Long[] ids){
        tongzhijiluService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    private boolean sendNotification(TongzhijiluEntity tongzhijilu) {
        try {
            if (tongzhijilu.getShouji() == null || tongzhijilu.getShouji().isEmpty()) {
                throw new Exception("手机号码为空，无法发送通知");
            }
            return true;
        } catch (Exception e) {
            throw new RuntimeException("发送通知异常：" + e.getMessage(), e);
        }
    }
}
