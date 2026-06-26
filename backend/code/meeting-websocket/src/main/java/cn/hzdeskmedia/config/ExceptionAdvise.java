package cn.hzdeskmedia.config;


import cn.hzdeskmedia.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * 异常捕获
 *
 * @author Jun@i.js.cn -> 2018/8/11 23:31
 */
@RestControllerAdvice
@Slf4j
public class ExceptionAdvise {

    /**
     * 全局异常捕捉处理
     *
     * @param e : 捕捉到的错误
     * @return : Result
     */
    @ExceptionHandler(Exception.class)
    public Result errorHandler(Exception e) {
        log.error("捕获异常, 方法：{}; 行数：{}; 原因：{}。", e.getStackTrace()[0].getClassName() + "." + e.getStackTrace()[0].getMethodName(), e.getStackTrace()[0].getLineNumber(), e.getMessage());
        return Result.fail(e);
    }

    /**
     * 验证异常捕获
     *
     * @param mane : 验证错误
     * @return : 系统返回
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result bindExceptionHandler(MethodArgumentNotValidException mane) {
        FieldError error = mane.getBindingResult().getFieldError();
        String message = null;
        try {
            assert error != null;
            message = error.getDefaultMessage();
        } catch (Exception e) {
            log.error("", e.getCause());
        }
        //log.error("验证错误，类实例名：{}, 字段：{}，原因：{}。", error.getObjectName(), error.getField(), error.getDefaultMessage())
        return Result.fail(message);
    }

    /**
     * 404异常捕获
     *
     * @param e : 404错误
     * @return : 系统返回
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public Result noHandlerFound(NoHandlerFoundException e) {
        String result = "接口：'" + e.getRequestURL() + "'不存在，请联系管理员！";
        log.error(result);
        return Result.fail(result);
    }

}
