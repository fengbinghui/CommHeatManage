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
@TableName("resident_history")
public class ResidentHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long residentId;
    private String changedBy;
    private String changeSummary;
    private String proposedData;
    private String status; // PENDING, APPROVED, REJECTED
    private String approvedBy;
    private LocalDateTime approvedAt;
    private LocalDateTime changedAt;
}