package org.example.tliaswebmanagement.service;

import org.example.tliaswebmanagement.pojo.Dept;

import java.util.List;

public interface DeptService {
    /**
     * 查询所有部门
     */
    public List<Dept> findAll();

    /**
     * 删除部门
     */
    public void deleteById(Integer id);

    /**
     *添加部门
     */
    void addDept(Dept dept);

    /**
     *根据ID查询部门
     */
    Dept findById(Integer id);

    /**
     *修改部门
     */
    void update(Dept dept);
}
