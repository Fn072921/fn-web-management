package org.example.tliaswebmanagement.exception;

/**
 * 自定义异常：班级下关联有学生，不允许删除
 */
public class ClazzHasStudentsException extends RuntimeException {

    public ClazzHasStudentsException(String message) {
        super(message);
    }
}
