package org.example.tliaswebmanagement.service;

import org.example.tliaswebmanagement.pojo.PageResult;

/**
 * 员工管理
 */
public interface EmpService {
    /**
     * 分页查询
     * @param page 页码
     * @param pageSize 每页记录数
     */
    PageResult page(Integer page, Integer pageSize);
}
