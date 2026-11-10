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
@TableName("proof_document")
public class ProofDocument {
	@TableId(type = IdType.AUTO)
	private Long id;
	private Long residentId;
	private String filename;
	private String path;
	private String uploadedBy;
	private String status; // PENDING, APPROVED, REJECTED
	private LocalDateTime uploadedAt;
}