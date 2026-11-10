package com.commheatmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("health_report")
public class HealthReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long residentId;
    private String title;
    private String content;
    private String reportType;
    private String generatedBy;
    private LocalDateTime generatedAt;
    private Boolean viewed;
    private LocalDateTime viewedAt;
    private String viewedBy;
    private Boolean archived;
    private LocalDateTime archivedAt;
    private String archivedBy;
}