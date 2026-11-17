package org.example.tliaswebmanagement.service;

import org.example.tliaswebmanagement.pojo.ClazzQueryParam;
import org.example.tliaswebmanagement.pojo.PageResult;

public interface ClazzService {

    /**
     * 班级列表数据的条件分页查询
     */
    PageResult page(ClazzQueryParam clazzQueryParam);

    /**
     * 删除班级信息
     */
    void delete(Integer id);
}
