package com.sm.common.interceptors;

import cn.hutool.core.text.AntPathMatcher;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpStatus;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.sm.common.exception.BadRequestException;
import com.sm.common.exception.UnauthorizedException;
import com.sm.common.utils.UserContext;
import com.sm.config.AuthProperties;
import com.sm.utils.JwtTool;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;



public class UserinfoInterceptor implements HandlerInterceptor {

    private final AuthProperties authProperties;
    private final JwtTool jwtTool;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    public UserinfoInterceptor(AuthProperties authProperties, JwtTool jwtTool) {
        this.authProperties = authProperties;
        this.jwtTool = jwtTool;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if(isExclude(request.getRequestURI())){
            return true;
        }
        String token =null;
        token=request.getHeader("authorization");
        if (StringUtils.isBlank(token)){
            throw new BadRequestException("缺少认证信息");
        }
        Long userId = null;
        try {
            userId=jwtTool.parseToken(token);
        }catch (UnauthorizedException e){
            response.setStatus(HttpStatus.HTTP_UNAUTHORIZED);
            return false;
        }
        String userInfo = userId.toString();
        if(StrUtil.isNotBlank(userInfo)){
            UserContext.setUser(Long.valueOf(userInfo));
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserContext.removeUser();
    }

    private boolean isExclude(String path){
        for (String pathPattern : authProperties.getExcludePaths()){
            if(antPathMatcher.match(pathPattern,path)){
                return true;
            }
        }
        return false;

    }

}
