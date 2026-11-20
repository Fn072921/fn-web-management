package org.example.tliaswebmanagement.mapper;

import org.apache.ibatis.annotations.*;
import org.example.tliaswebmanagement.pojo.Dept;

import java.util.List;

@Mapper
public interface DeptMapper {
    /**
     * 查询所有部门
     */
    @Select("select * from dept")
    public List<Dept> findAll();

    /**
     *删除部门
     */
    @Delete("delete from dept where id = #{id}")
    public void deleteById(Integer id);

    /**
     *添加部门
     */
    @Insert("insert into dept(name, create_time, update_time) values (#{name}, #{createTime}, #{updateTime})")
    void addDept(Dept dept);

    /**
     *根据ID查询部门
     */
    @Select("select * from dept where id = #{id}")
    Dept findById(Integer id);

    /**
     *修改部门
     */
    @Update("update dept set update_time = #{updateTime}, name = #{name} where id = #{id}")
    void update(Dept dept);

    /**
     * 根据部门ID统计关联的员工人数
     */
    @Select("select count(*) from emp where dept_id = #{deptId}")
    Integer countEmpByDeptId(Integer deptId);
}
