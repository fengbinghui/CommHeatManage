package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.entity.ResidentHistory;
import com.commheatmanage.mapper.ResidentHistoryMapper;
import com.commheatmanage.mapper.ResidentMapper;
import com.commheatmanage.service.ResidentService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ResidentServiceImpl implements ResidentService {

    private static final Logger logger = LoggerFactory.getLogger(ResidentServiceImpl.class);

    private final ResidentMapper residentMapper;
    private final ResidentHistoryMapper residentHistoryMapper;
    private final com.commheatmanage.service.HealthDataArchiveService healthDataArchiveService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public ResidentServiceImpl(ResidentMapper residentMapper, ResidentHistoryMapper residentHistoryMapper,
            com.commheatmanage.service.HealthDataArchiveService healthDataArchiveService) {
        this.residentMapper = residentMapper;
        this.residentHistoryMapper = residentHistoryMapper;
        this.healthDataArchiveService = healthDataArchiveService;
        this.objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
    }

    @Override
    @Transactional
    public Resident addResident(Resident resident) {
        residentMapper.insert(resident);
        return resident;
    }

    @Override
    @Transactional
    public Resident updateResident(Long id, Resident updated) {
        Resident existing = residentMapper.selectById(id);
        if (existing == null) {
            logger.warn("更新居民信息失败: 居民不存在, residentId={}", id);
            throw new IllegalArgumentException("Resident not found: " + id);
        }
        // Distinguish immediate fields vs fields requiring approval
        // Core fields that require admin approval: name, idCard
        // Immediate fields: gender, age, phone, address, pastHistory, allergyHistory
        java.util.Map<String, Object> coreProposed = new java.util.HashMap<>();
        StringBuilder changeSummary = new StringBuilder();

        // immediate apply flags
        boolean immediateApplied = false;

        if (updated.getName() != null && !updated.getName().equals(existing.getName())) {
            changeSummary.append(String.format("name: %s -> %s; ", existing.getName(), updated.getName()));
            coreProposed.put("name", updated.getName());
        }
        if (updated.getIdCard() != null && !updated.getIdCard().equals(existing.getIdCard())) {
            changeSummary.append(String.format("idCard: %s -> %s; ", existing.getIdCard(), updated.getIdCard()));
            coreProposed.put("idCard", updated.getIdCard());
        }

        // immediate fields - apply directly
        if (updated.getGender() != null && !updated.getGender().equals(existing.getGender())) {
            existing.setGender(updated.getGender());
            changeSummary.append(String.format("gender: %s -> %s; ", existing.getGender(), updated.getGender()));
            immediateApplied = true;
        }
        if (updated.getAge() != null && !updated.getAge().equals(existing.getAge())) {
            existing.setAge(updated.getAge());
            changeSummary.append(String.format("age: %s -> %s; ", existing.getAge(), updated.getAge()));
            immediateApplied = true;
        }
        if (updated.getPhone() != null && !updated.getPhone().equals(existing.getPhone())) {
            existing.setPhone(updated.getPhone());
            changeSummary.append(String.format("phone: %s -> %s; ", existing.getPhone(), updated.getPhone()));
            immediateApplied = true;
        }
        if (updated.getAddress() != null && !updated.getAddress().equals(existing.getAddress())) {
            existing.setAddress(updated.getAddress());
            changeSummary.append(String.format("address: %s -> %s; ", existing.getAddress(), updated.getAddress()));
            immediateApplied = true;
        }
        if (updated.getPastHistory() != null && !updated.getPastHistory().equals(existing.getPastHistory())) {
            existing.setPastHistory(updated.getPastHistory());
            changeSummary.append("pastHistory changed; ");
            immediateApplied = true;
        }
        if (updated.getAllergyHistory() != null && !updated.getAllergyHistory().equals(existing.getAllergyHistory())) {
            existing.setAllergyHistory(updated.getAllergyHistory());
            changeSummary.append("allergyHistory changed; ");
            immediateApplied = true;
        }

        // persist immediate changes if any
        if (immediateApplied) {
            residentMapper.updateById(existing);
            logger.info("Applied immediate changes for resident id={}", existing.getId());
        }

        // if there are core proposed changes, create history record for admin approval
        if (!coreProposed.isEmpty()) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth != null ? auth.getName() : "system";
            ResidentHistory history = new ResidentHistory();
            history.setResidentId(existing.getId());
            history.setChangedBy(username);
            history.setChangeSummary(changeSummary.toString());
            history.setProposedData(convertObjectToJson(coreProposed));
            history.setStatus("PENDING");
            history.setChangedAt(LocalDateTime.now());
            residentHistoryMapper.insert(history);
            logger.info("Created resident history id={} for resident id={} by {}", history.getId(), existing.getId(),
                    username);
            return existing;
        }

        // if no core changes, return updated resident
        if (immediateApplied) {
            return existing;
        }

        // nothing changed
        logger.debug("居民信息未发生变化, residentId={}", id);
        return existing;
    }

    @Override
    public Resident getResident(Long id) {
        return residentMapper.selectById(id);
    }

    @Override
    public List<Resident> searchResidents(String name, String idCard, String address) {
        QueryWrapper<Resident> qw = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            qw.like("name", name);
        }
        if (idCard != null && !idCard.isEmpty()) {
            qw.eq("id_card", idCard);
        }
        if (address != null && !address.isEmpty()) {
            qw.like("address", address);
        }
        return residentMapper.selectList(qw);
    }

    @Override
    public List<ResidentHistory> getResidentHistory(Long residentId) {
        QueryWrapper<ResidentHistory> qw = new QueryWrapper<>();
        qw.eq("resident_id", residentId).orderByDesc("changed_at");
        return residentHistoryMapper.selectList(qw);
    }

    private String convertObjectToJson(java.util.Map<String, Object> obj) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }

    private java.util.Map<String, Object> convertJsonToObject(String json) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(json, java.util.Map.class);
        } catch (Exception e) {
            return new java.util.HashMap<>();
        }
    }

    @Override
    public void approveHistory(Long historyId, String approvedBy) {
        ResidentHistory hist = residentHistoryMapper.selectById(historyId);
        if (hist == null) {
            logger.warn("审批历史记录失败: 记录不存在, historyId={}", historyId);
            throw new IllegalArgumentException("History not found: " + historyId);
        }
        if (!"PENDING".equalsIgnoreCase(hist.getStatus())) {
            logger.warn("审批历史记录失败: 记录已处理, historyId={}, status={}", historyId, hist.getStatus());
            throw new IllegalStateException("History already processed");
        }

        // Apply proposed data to resident
        String json = hist.getProposedData();
        java.util.Map<String, Object> proposed = convertJsonToObject(json);
        Resident resident = residentMapper.selectById(hist.getResidentId());
        if (resident == null) {
            logger.warn("审批历史记录失败: 居民不存在, residentId={}", hist.getResidentId());
            throw new IllegalArgumentException("Resident not found: " + hist.getResidentId());
        }
        if (proposed.containsKey("name"))
            resident.setName((String) proposed.get("name"));
        if (proposed.containsKey("gender"))
            resident.setGender((String) proposed.get("gender"));
        if (proposed.containsKey("age"))
            resident.setAge((Integer) proposed.get("age"));
        if (proposed.containsKey("idCard"))
            resident.setIdCard((String) proposed.get("idCard"));
        if (proposed.containsKey("phone"))
            resident.setPhone((String) proposed.get("phone"));
        if (proposed.containsKey("address"))
            resident.setAddress((String) proposed.get("address"));
        if (proposed.containsKey("pastHistory"))
            resident.setPastHistory((String) proposed.get("pastHistory"));
        if (proposed.containsKey("allergyHistory"))
            resident.setAllergyHistory((String) proposed.get("allergyHistory"));
        residentMapper.updateById(resident);

        // mark history approved
        hist.setStatus("APPROVED");
        hist.setApprovedBy(approvedBy);
        hist.setApprovedAt(LocalDateTime.now());
        residentHistoryMapper.updateById(hist);
        logger.info("历史记录已审批: historyId={}, residentId={}, approvedBy={}", historyId, hist.getResidentId(), approvedBy);

        // archive record using HealthDataArchiveService
        try {
            java.util.Map<String, Object> archiveData = new java.util.HashMap<>();
            archiveData.put("historyId", historyId);
            archiveData.put("residentId", hist.getResidentId());
            archiveData.put("changeSummary", hist.getChangeSummary());
            archiveData.put("proposedData", hist.getProposedData());
            archiveData.put("approvedBy", approvedBy);
            // Add metadata for archive display
            archiveData.put("reportType", "RESIDENT_HISTORY");
            archiveData.put("title", "居民信息变更审批");

            String originalDataJson = objectMapper.writeValueAsString(archiveData);

            healthDataArchiveService.archiveHealthData(
                    "resident_history",
                    historyId,
                    approvedBy,
                    "Approved and applied changes",
                    originalDataJson);
        } catch (Exception e) {
            logger.error("归档审批记录失败: historyId={}", historyId, e);
        }
    }

    @Override
    @Transactional
    public Resident updateResidentStatus(Long residentId, String status, String reason, String updatedBy) {
        Resident resident = residentMapper.selectById(residentId);
        if (resident == null) {
            throw new IllegalArgumentException("Resident not found: " + residentId);
        }

        resident.setStatus(status);
        resident.setStatusReason(reason);
        resident.setStatusUpdatedAt(java.time.LocalDateTime.now());

        residentMapper.updateById(resident);

        logger.info("Resident {} status updated to {} by {}", residentId, status, updatedBy);

        return resident;
    }
}
