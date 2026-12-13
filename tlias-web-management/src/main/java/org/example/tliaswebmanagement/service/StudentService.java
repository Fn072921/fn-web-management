package org.example.tliaswebmanagement.service;

import org.example.tliaswebmanagement.pojo.PageResult;
import org.example.tliaswebmanagement.pojo.Student;
import org.example.tliaswebmanagement.pojo.StudentQueryParam;

import java.util.List;

public interface StudentService {

    /**
     * 学员列表数据的条件分页查询
     */
    PageResult page(StudentQueryParam studentQueryParam);

    /**
     * 批量删除学员信息
     */
    void deleteByIds(List<Integer> ids);

    /**
     * 添加学员信息
     */
    void add(Student stu);

    /**
     * 根据主键ID查询学员的信息
     */
    Student getInfo(Integer id);

    /**
     * 修改学员的数据信息
     */
    void update(Student stu);

    /**
     * 违纪处理
     * 修改学员的数据信息
     */
    void updateScore(Integer id, Integer score);
}
