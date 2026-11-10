package com.commheatmanage.service;

import com.commheatmanage.entity.Resident;

import java.util.List;

public interface ResidentService {
    Resident addResident(Resident resident);

    Resident updateResident(Long id, Resident updated);

    Resident getResident(Long id);

    List<Resident> searchResidents(String name, String idCard, String address);

    List<com.commheatmanage.entity.ResidentHistory> getResidentHistory(Long residentId);

    void approveHistory(Long historyId, String approvedBy);

    Resident updateResidentStatus(Long residentId, String status, String reason, String updatedBy);
}
