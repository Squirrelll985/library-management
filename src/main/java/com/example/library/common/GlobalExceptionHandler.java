package com.example.library.common;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * 统一异常处理：业务异常回到提示页，其余异常记录日志后给出通用提示。
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusiness(BusinessException e, HttpServletRequest request) {
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("message", e.getMessage());
        mv.addObject("backUrl", request.getHeader("Referer") == null ? "/" : request.getHeader("Referer"));
        return mv;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleOther(Exception e, HttpServletRequest request) {
        log.error("请求 {} 处理失败", request.getRequestURI(), e);
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("message", "系统开小差了，请稍后重试");
        mv.addObject("backUrl", "/");
        return mv;
    }
}
