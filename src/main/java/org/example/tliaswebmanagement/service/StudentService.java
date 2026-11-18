package org.example.tliaswebmanagement.service;

import org.example.tliaswebmanagement.pojo.PageResult;
import org.example.tliaswebmanagement.pojo.StudentQueryParam;

public interface StudentService {

    /**
     * 学员列表数据的条件分页查询
     */
    PageResult page(StudentQueryParam studentQueryParam);
}
