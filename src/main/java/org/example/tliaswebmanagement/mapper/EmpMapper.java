package org.example.tliaswebmanagement.mapper;

import org.apache.ibatis.annotations.*;
import org.example.tliaswebmanagement.pojo.Emp;
import org.example.tliaswebmanagement.pojo.EmpQueryParam;

import java.util.List;
import java.util.Map;

@Mapper
public interface EmpMapper {

    /**
     * 查询所有的员工及其对应的部门名称
     */
    //@Select("select e.*, d.name dept_name from emp e left join dept d on e.dept_id = d.id")

    /**
     * 根据查询条件查询员工
     */
    public List<Emp> list(EmpQueryParam empQueryParam);

    /**
     * 添加员工
     */
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into emp(username, name, gender, phone, job, salary, image, entry_date, dept_id, create_time, update_time)" +
            "values (#{username},#{name},#{gender},#{phone},#{job},#{salary},#{image},#{entryDate},#{deptId},#{createTime},#{updateTime})")
    void insert(Emp emp);

    /**
     * 删除员工
     */
    void deleteByIds(List<Integer> ids);

    /**
     * 根据ID查询
     */
    Emp getById(Integer id);

    /**
     * 修改员工
     */
    void updateById(Emp emp);

    /**
     * 统计各个职位的员工人数
     */
    List<Map<String, Object>> countEmpJobData();

    /**
     * 统计员工性别信息
     */
    List<Map> countEmpGenderData();

    /**
     * 查询全部员工信息
     */
    @Select("select * from emp")
    List<Emp> findAll();

    /**
     * 根据用户名和密码查询员工信息
     */
    @Select("select * from emp where username = #{username} and password = #{password}")
    Emp getUsernameAndPassword(Emp emp);
}
