package org.example.tliaswebmanagement.service;

import org.example.tliaswebmanagement.pojo.Emp;
import org.example.tliaswebmanagement.pojo.EmpQueryParam;
import org.example.tliaswebmanagement.pojo.LoginInfo;
import org.example.tliaswebmanagement.pojo.PageResult;

import java.util.List;

/**
 * 员工管理
 */
public interface EmpService {
    /**
     * 分页查询
     */
    PageResult page(EmpQueryParam empQueryParam);

    /**
     * 添加员工
     */
    void save(Emp emp);

    /**
     * 删除员工
     */
    void delete(List<Integer> ids);

    /**
     * 根据ID查询
     */
    Emp getInfo(Integer id);

    /**
     * 修改员工
     */
    void update(Emp emp);

    /**
     * 查询全部员工信息
     */
    List<Emp> list();

    /**
     * 用于员工登录Tlias智能学习辅助系统
     */
    LoginInfo login(Emp emp);
}
