package org.example.tliaswebmanagement.service;


import org.example.tliaswebmanagement.pojo.JobOption;


public interface ReportService {

    /**
     * 统计各个职位的员工人数
     */
    JobOption getEmpJobData();
}
