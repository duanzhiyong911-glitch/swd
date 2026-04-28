package com.swd.ljdw.base.core.annotation;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.service.CommonFunctionVersionChecker;
import com.swd.ljdw.base.core.service.FunctionVersionChecker;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.util.Objects;
import java.util.Optional;

@Aspect
@Component
@Slf4j
public class FunctionVersionAspect implements Ordered {

    @Autowired
    private HttpServletRequest httpRequest;


    @Pointcut("@annotation(com.swd.ljdw.base.core.annotation.FunctionVersionCheck)")
    public void pointCut() {}


    @Before("pointCut() && @annotation(arg)")
    public void before(JoinPoint joinPoint ,FunctionVersionCheck arg) {
        //获取请求的token信息
        TokenUser user = null;
        String uri = null;
        try {
            String userInfo = httpRequest.getHeader("userInfo");
            if (StringUtils.isNotBlank(userInfo)) {
                userInfo = URLDecoder.decode(userInfo, CharsetUtil.UTF_8);
                user = Optional.ofNullable(userInfo).map(val -> JSON.parseObject(val, TokenUser.class)).orElse(null);
            } else {
                user = (TokenUser) httpRequest.getAttribute("userInfo");
            }
            // 请求的接口路径
            uri = httpRequest.getRequestURI();
        } catch (Exception e) {
            log.error("FunctionVersionAspect before error!!!",e);
            throw new BaseException(DetailedErrorType.TOKEN_ERROR);
        }
        if (Objects.isNull(user)|| StringUtils.isBlank(uri)){
            log.error("FunctionVersionAspect before user:[{}],uri:[{}]", user, uri);
            throw new BaseException(DetailedErrorType.TOKEN_ERROR);
        }
        if (arg.urlMatch()){
            FunctionVersionChecker checker = FunctionVersionChecker.checkers.get(uri);
            checker.check(joinPoint, user, arg, uri);
        } else {
            CommonFunctionVersionChecker checker = CommonFunctionVersionChecker.checkers.get(arg.commonHandler());
            checker.check(joinPoint, user, arg, uri);
        }
    }


    @Override
    public int getOrder() {
        return 200;
    }
}
