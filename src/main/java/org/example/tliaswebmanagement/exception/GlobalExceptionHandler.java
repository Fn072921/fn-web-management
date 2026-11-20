package org.example.tliaswebmanagement.exception;

import org.example.tliaswebmanagement.pojo.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    //处理自定义业务异常：班级下有学生不能删除
    @ExceptionHandler(ClazzHasStudentsException.class)
    public Result handleClazzHasStudentsException(ClazzHasStudentsException e) {
        return Result.error(e.getMessage());
    }

    //处理自定义业务异常：部门下有员工不能删除
    @ExceptionHandler(DeptHasEmpException.class)
    public Result handleDeptHasEmpException(DeptHasEmpException e) {
        return Result.error(e.getMessage());
    }

    //处理异常
    @ExceptionHandler
    public Result ex(Exception e) {
        //打印堆栈中的异常信息
        e.printStackTrace();
        //捕获到异常之后，响应一个标准的Result
        return Result.error("对不起,操作失败,请联系管理员");
    }
}
