package org.example.tliaswebmanagement.service;

import org.example.tliaswebmanagement.pojo.EmpQueryParam;
import org.example.tliaswebmanagement.pojo.PageResult;

/**
 * 员工管理
 */
public interface EmpService {
    /**
     * 分页查询
     */
    PageResult page(EmpQueryParam empQueryParam);
}
