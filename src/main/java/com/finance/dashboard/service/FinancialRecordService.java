package com.finance.dashboard.service;

import com.finance.dashboard.dto.request.FinancialRecordRequest;
import com.finance.dashboard.dto.response.FinancialRecordResponse;
import com.finance.dashboard.enums.Role;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.model.FinancialRecord;
import com.finance.dashboard.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;

    @Transactional
    public FinancialRecordResponse createRecord(Long userId, FinancialRecordRequest request) {
        FinancialRecord record = new FinancialRecord();
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());
        record.setUserId(userId);
        record.setIsDeleted(false);

        return toResponse(recordRepository.save(record));
    }

    public Page<FinancialRecordResponse> getUserRecords(Long userId, Pageable pageable) {
        return recordRepository.findByUserIdAndIsDeletedFalse(userId, pageable)
                .map(this::toResponse);
    }

    public Page<FinancialRecordResponse> getRecordsWithFilters(Long userId, TransactionType type,
                                                               String category, LocalDate startDate,
                                                               LocalDate endDate, Pageable pageable) {
        return recordRepository.findWithFilters(userId, type, category, startDate, endDate, pageable)
                .map(this::toResponse);
    }

    public Page<FinancialRecordResponse> searchRecords(Long userId, String keyword, Pageable pageable) {
        return recordRepository.searchByKeyword(userId, keyword, pageable)
                .map(this::toResponse);
    }

    public FinancialRecordResponse getRecordById(Long id, Long userId, Role userRole) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (userRole != Role.ADMIN && !record.getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        if (record.getIsDeleted()) {
            throw new RuntimeException("Record not found");
        }

        return toResponse(record);
    }

    @Transactional
    public FinancialRecordResponse updateRecord(Long id, Long userId, Role userRole, FinancialRecordRequest request) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (userRole != Role.ADMIN && !record.getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());

        return toResponse(recordRepository.save(record));
    }

    @Transactional
    public void softDeleteRecord(Long id, Long userId, Role userRole) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (userRole != Role.ADMIN && !record.getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        record.setIsDeleted(true);
        recordRepository.save(record);
    }

    private FinancialRecordResponse toResponse(FinancialRecord record) {
        return FinancialRecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .description(record.getDescription())
                .userId(record.getUserId())
                .build();
    }
}