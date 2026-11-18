package org.example.tliaswebmanagement.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.tliaswebmanagement.pojo.Student;
import org.example.tliaswebmanagement.pojo.StudentQueryParam;

import java.util.List;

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
}
