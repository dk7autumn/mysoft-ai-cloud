package com.mysoft.ai.login.service.impl;


import com.mysoft.ai.login.domain.model.UserLoginModel;
import com.mysoft.ai.login.domain.vo.UserLoginVO;
import com.mysoft.ai.login.service.api.LoginService;
import com.mysoft.ai.platform.module.datasource.SlaveDataSourceService;
import com.mysoft.common.core.util.IdUtils;
import com.mysoft.common.core.util.ObjectUtils;
import com.mysoft.platform.exception.PlatformException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author wgq
 * @since 2026/3/11 14:48
 */
@Service
@Slf4j
@AllArgsConstructor
public class LoginServiceImpl implements LoginService {

    private final SlaveDataSourceService slaveDataSourceService;

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public UserLoginModel login(UserLoginVO loginVO) {
        if (ObjectUtils.isBlank(loginVO.getUserCode()) || ObjectUtils.isBlank(loginVO.getPassword())) {
            throw new PlatformException("用户名和密码不能为空");
        }

//        String sql = " select * from myUser where IsDisabeld = 1 AND UserCode = #{params.userCode}  ";
//        Map<String, Object> params = new HashMap<>();
//        params.put("userCode", loginVO.getUserCode());
//        List<Map<String, Object>> maps = dymaicQueryService.dynamicQuery(2031657518201094146L, sql, params);

        String sql = " select * from myUser where IsDisabeld = 1 AND UserCode = '" + loginVO.getUserCode() + "'  ";
        List<Map<String, Object>> maps = slaveDataSourceService.queryFromSqlServer(sql);
        if (ObjectUtils.isEmpty(maps)) {
            throw new PlatformException("用户不存在");
        }
        Map<String, Object> userMap = maps.get(0);
        UserLoginModel loginModel = new UserLoginModel();
        loginModel.setId((String) userMap.get("UserGUID"));
        loginModel.setUsername((String) userMap.get("UserName"));
        loginModel.setUserCode((String) userMap.get("UserCode"));
        loginModel.setPhone((String) userMap.get("MobilePhone"));
        loginModel.setIsAdmin((Integer) userMap.get("IsAdmin"));
        String password = userMap.get("Password").toString();


        if (!Objects.equals(loginVO.getPassword(), password.toLowerCase())) {
            log.warn("用户{}登录失败：密码错误", loginVO.getUserCode());
            throw new PlatformException("密码错误");
        }
        String accessToken = IdUtils.randomUUID();

        //保存登录信息到Redis
        String tokenKey = "user:token:" + loginModel.getId();

        Object oldToken = redisTemplate.opsForValue().get(tokenKey);
        if (!ObjectUtils.isEmpty(oldToken)) {
            redisTemplate.delete("token:" + oldToken);
        }
        redisTemplate.opsForValue().set(tokenKey, accessToken, 30, TimeUnit.MINUTES);
        redisTemplate.opsForValue().set("token:" + accessToken, loginModel.getId(), 30, TimeUnit.MINUTES);
        loginModel.setToken(accessToken);
        return loginModel;
    }

    @Override
    public void logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (!ObjectUtils.isBlank(token)) {
            Object userId = redisTemplate.opsForValue().get("token:" + token);
            if (!ObjectUtils.isEmpty(userId)) {
                redisTemplate.delete("token:" + token);
                redisTemplate.delete("user:token:" + userId);
            }
        }
    }
}
