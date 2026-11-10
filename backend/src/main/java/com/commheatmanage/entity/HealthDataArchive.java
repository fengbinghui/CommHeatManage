package com.commheatmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("health_data_archive")
public class HealthDataArchive {
	@TableId(type = IdType.AUTO)
	private Long id;

	@TableField("table_name")
	private String tableName; // 归档的数据表名

	@TableField("record_id")
	private Long recordId; // 原记录ID

	private String action; // 操作类型 (ARCHIVE/REJECT)

	@TableField("performed_by")
	private String performedBy; // 操作人

	@TableField("performed_at")
	private LocalDateTime performedAt; // 操作时间

	private String reason; // 操作原因

	private String originalData; // 原始数据的JSON表示
}