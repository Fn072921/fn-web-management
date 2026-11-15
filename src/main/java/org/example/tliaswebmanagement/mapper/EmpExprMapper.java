package org.example.tliaswebmanagement.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.tliaswebmanagement.pojo.EmpExpr;

import java.util.List;

@Mapper
public interface EmpExprMapper {

    /**
     * 批量插入员工工作经历信息
     */
    void insertBatch(List<EmpExpr> exprList);

    /**
     * 批量删除员工工作经历信息
     */
    void deleteByIds(List<Integer> empIds);
}
