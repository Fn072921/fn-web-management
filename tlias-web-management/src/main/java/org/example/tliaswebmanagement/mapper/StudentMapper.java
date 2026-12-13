package org.example.tliaswebmanagement.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.tliaswebmanagement.pojo.Student;
import org.example.tliaswebmanagement.pojo.StudentQueryParam;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {

    /**
     * 学员列表数据的条件分页查询
     */
    List<Student> list(StudentQueryParam studentQueryParam);

    /**
     * 批量删除学员信息
     */
    void deleteByIds(List<Integer> ids);

    /**
     * 添加学员信息
     */
    @Insert("insert into student(name, no, gender, phone,id_card, is_college, address, degree, graduation_date,clazz_id, create_time, update_time) VALUES " +
            "(#{name},#{no},#{gender},#{phone},#{idCard},#{isCollege},#{address},#{degree},#{graduationDate},#{clazzId},#{createTime},#{updateTime})")
    void insert(Student stu);

    /**
     * 根据主键ID查询学员的信息
     */
    @Select("select * from student where id = #{id}")
    Student findById(Integer id);

    /**
     * 修改学员的数据信息
     */
    void update(Student stu);

    /**
     * 违纪处理
     * 修改学员的数据信息
     */
    @Update("update student set violation_count = violation_count + 1 , violation_score = violation_score + #{score} , update_time = now() where id = #{id}")
    void updateScore(Integer id, Integer score);

    /**
     * 统计每一个班级的人数
     */
    @Select("select c.name cname , count(s.id) scount from clazz c  left join student s on s.clazz_id = c.id group by c.name order by count(s.id) desc ")
    List<Map<String, Object>> countStuClazzData();

    /**
     * 统计学员的学历信息
     */
    List<Map> getStudentDegreeData();
}
