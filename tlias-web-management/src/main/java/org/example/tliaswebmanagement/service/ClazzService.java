package org.example.tliaswebmanagement.service;

import org.example.tliaswebmanagement.pojo.Clazz;
import org.example.tliaswebmanagement.pojo.ClazzQueryParam;
import org.example.tliaswebmanagement.pojo.PageResult;

import java.util.List;

public interface ClazzService {

    /**
     * 班级列表数据的条件分页查询
     */
    PageResult page(ClazzQueryParam clazzQueryParam);

    /**
     * 删除班级信息
     */
    void delete(Integer id);

    /**
     * 查询所有班级信息
     */
    List<Clazz> list();

    /**
     * 添加班级信息
     */
    void addClazz(Clazz clazz);

    /**
     * 根据主键ID查询班级的信息
     */
    Clazz findById(Integer id);

    /**
     * 修改班级的数据信息
     */
    void update(Clazz clazz);
}
