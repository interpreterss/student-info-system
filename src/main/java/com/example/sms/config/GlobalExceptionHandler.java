package com.example.sms.config;

import com.example.sms.common.BusinessException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusiness(BusinessException e) {
        ModelAndView mv = new ModelAndView("error/error");
        mv.addObject("message", e.getMessage());
        mv.addObject("code", "操作失败");
        return mv;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(Exception e, HttpServletRequest request) {
        ModelAndView mv = new ModelAndView("error/error");
        mv.addObject("message", e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        mv.addObject("code", "系统异常：" + request.getRequestURI());
        return mv;
    }
}