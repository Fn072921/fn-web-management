package org.example.tliaswebmanagement.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.tliaswebmanagement.pojo.Clazz;
import org.example.tliaswebmanagement.pojo.ClazzQueryParam;
import org.example.tliaswebmanagement.pojo.Result;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ClazzMapper {

    /**
     * 根据查询条件查询员工
     */
    List<Clazz> list(ClazzQueryParam clazzQueryParam);

    /**
     * 删除班级信息
     */
    @Delete("delete from clazz where id = #{id}")
    void deleteById(Integer id);

    /**
     * 根据班级ID统计关联的学生人数
     */
    @Select("select count(*) from student where clazz_id = #{clazzId}")
    Integer countStudentsByClazzId(Integer clazzId);

    /**
     * 查询所有班级信息
     */
    @Select("select * from clazz")
    List<Clazz> findAll();

    /**
     * 添加班级信息
     */
    @Insert("insert into clazz VALUES (null,#{name},#{room},#{beginDate},#{endDate},#{masterId}, #{subject},#{createTime},#{updateTime})")
    void insert(Clazz clazz);

    /**
     * 根据主键ID查询班级的信息
     */
    @Select("select * from clazz where id = #{id}")
    Clazz findById(Integer id);


    /**
     * 修改班级的数据信息
     */
    void update(Clazz clazz);
}
