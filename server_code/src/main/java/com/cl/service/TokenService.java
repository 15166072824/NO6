package com.cl.service;

import java.util.Date;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.dao.TokenDao;
import com.cl.entity.TokenEntity;

@Service("tokenService")
public class TokenService extends ServiceImpl<TokenDao, TokenEntity> {

	public TokenEntity queryByToken(String token) {
		TokenEntity tokenEntity = this.selectOne(new com.baomidou.mybatisplus.mapper.EntityWrapper<TokenEntity>().eq("token", token));
		return tokenEntity;
	}
}
