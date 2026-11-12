package org.example.tliaswebmanagement.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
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
}
