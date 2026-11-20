package org.example.tliaswebmanagement.exception;

/**
 * 自定义异常：部门下关联有员工，不允许删除
 */
public class DeptHasEmpException extends RuntimeException {
    public DeptHasEmpException(String message) {
        super(message);
    }
}
