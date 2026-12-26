package com.sky.handler;

import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        log.error("异常信息：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    @ExceptionHandler
    public Result exceptionHandler(SQLIntegrityConstraintViolationException ex) {
        String message = ex.getMessage();
        log.error("数据库约束异常：{}", message);

        if (message != null && message.contains("Duplicate entry")) {
            Matcher m = Pattern.compile("Duplicate entry '(.+?)' for key").matcher(message);
            if (m.find()) {
                return Result.error("用户名「" + m.group(1) + "」已存在");
            }
            return Result.error("用户名已存在");
        }
        return Result.error("数据保存失败，请检查输入");
    }
   /* @ExceptionHandler
    public Result exceptionHandler(SQLIntegrityConstraintViolationException sqlIntegrityConstraintViolationException){
        log.error("异常信息：{}", sqlIntegrityConstraintViolationException.getMessage());
        return Result.error(sqlIntegrityConstraintViolationException.getMessage());
    }*/
}
