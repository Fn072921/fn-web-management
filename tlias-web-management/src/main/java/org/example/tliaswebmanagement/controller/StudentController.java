package org.example.tliaswebmanagement.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.tliaswebmanagement.pojo.PageResult;
import org.example.tliaswebmanagement.pojo.Result;
import org.example.tliaswebmanagement.pojo.Student;
import org.example.tliaswebmanagement.pojo.StudentQueryParam;
import org.example.tliaswebmanagement.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 学员管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    /**
     * 学员列表数据的条件分页查询
     */
    @GetMapping
    public Result page(StudentQueryParam studentQueryParam) {
        log.info("查询请求参数： {}", studentQueryParam);
        PageResult pageResult = studentService.page(studentQueryParam);
        return Result.success(pageResult);
    }

    /**
     * 批量删除学员信息
     */
    @DeleteMapping("/{ids}")
    public Result delete(@PathVariable List<Integer> ids) {
        log.info("批量删除学员信息： ids={}", ids);
        studentService.deleteByIds(ids);
        return Result.success();
    }

    /**
     * 添加学员信息
     */
    @PostMapping
    public Result add(@RequestBody Student stu) {
        log.info("添加学员信息： stu={}", stu);
        studentService.add(stu);
        return Result.success();
    }

    /**
     * 根据主键ID查询学员的信息
     */
    @GetMapping("/{id}")
    public Result getInfo(@PathVariable Integer id) {
        log.info("主键ID查询学员的信息： id={}", id);
        Student student = studentService.getInfo(id);
        return Result.success(student);
    }

    /**
     * 修改学员的数据信息
     */
    @PutMapping
    public Result update(@RequestBody Student stu) {
        log.info("修改学员的数据信息： stu={}", stu);
        studentService.update(stu);
        return Result.success();
    }

    /**
     * 违纪处理
     * 修改学员的数据信息
     */
    @PutMapping("/violation/{id}/{score}")
    public Result updateScore(@PathVariable Integer id, @PathVariable Integer score) {
        log.info("违纪处理:修改学员的数据信息: id={} score={}", id, score);
        studentService.updateScore(id, score);
        return Result.success();
    }
}
