package com.example.banjiguanli.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_class")
public class ClassInfo {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String classCode;
    private String className;
    private String college;
    private String major;
    private Integer gradeYear;
    private String headTeacher;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
