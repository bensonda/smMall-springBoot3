package com.sm.common.interceptors;

import cn.hutool.core.text.AntPathMatcher;
import cn.hutool.http.HttpStatus;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.sm.common.exception.BadRequestException;
import com.sm.common.exception.UnauthorizedException;
import com.sm.config.AuthProperties;
import com.sm.utils.JwtTool;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;


import java.util.List;

public class AuthGlobalFilter implements HandlerInterceptor {
    private final AuthProperties authProperties;
    private final JwtTool jwtTool;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    public AuthGlobalFilter(AuthProperties authProperties, JwtTool jwtTool) {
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
        response.setHeader("user-info",userInfo);
        return true;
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
