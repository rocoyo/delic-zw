package com.delic.web.exception;

import com.delic.common.constant.HttpStatus;
import com.delic.common.core.domain.AjaxCustomerResult;
import com.delic.common.exception.ServiceException;
import com.delic.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.servlet.http.HttpServletRequest;


@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    @ExceptionHandler(AccessDeniedException.class)
    public AjaxCustomerResult handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("requestURI'{}',Permission verification failure'{}'", requestURI, e.getMessage());
        return AjaxCustomerResult.error(HttpStatus.FORBIDDEN, "认证失败，无法访问系统资源");
    }


    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public AjaxCustomerResult handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e,
                                                          HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("requestURI'{}',nonsupport'{}'request", requestURI, e.getMethod());
        return AjaxCustomerResult.error(e.getMessage());
    }

    @ExceptionHandler(ServiceException.class)
    public AjaxCustomerResult handleServiceException(ServiceException e, HttpServletRequest request) {
        log.error(e.getMessage());
        Integer code = e.getCode();
        return StringUtils.isNotNull(code) ? AjaxCustomerResult.error(code, e.getMessage()) : AjaxCustomerResult.error(e.getMessage());
    }


    @ExceptionHandler(MissingPathVariableException.class)
    public AjaxCustomerResult handleMissingPathVariableException(MissingPathVariableException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("The required path variable is missing from the request path'{}',System exception occurs.", requestURI);

        return AjaxCustomerResult.error("认证失败，无法访问系统资源");
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public AjaxCustomerResult handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("The request parameter type does not match'{}',System exception occurs.", requestURI);
        return AjaxCustomerResult.error("请求参数错误");
    }


    @ExceptionHandler(RuntimeException.class)
    public AjaxCustomerResult handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("requestURI'{}',Unknown exception occurs: {}", requestURI, e.getMessage());
        return AjaxCustomerResult.error(e.getMessage());
    }


    @ExceptionHandler(Exception.class)
    public AjaxCustomerResult handleException(Exception e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("requestURI'{}',System exception occurs : {}", requestURI, e.getMessage());
        return AjaxCustomerResult.error(e.getMessage());
    }

    @ExceptionHandler(BindException.class)
    public AjaxCustomerResult handleBindException(BindException e) {
        log.error(e.getMessage());
        String message = e.getAllErrors().get(0).getDefaultMessage();
        return AjaxCustomerResult.error(message);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldError().getDefaultMessage();
        return AjaxCustomerResult.error(message);
    }
}
