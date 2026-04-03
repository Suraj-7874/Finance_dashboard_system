package com.finance.dashboard.service;

import com.finance.dashboard.dto.FinancialRecordRequest;
import com.finance.dashboard.entity.FinancialRecord;
import com.finance.dashboard.entity.RecordType;
import com.finance.dashboard.entity.Role;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.exception.ApiException;
import com.finance.dashboard.repository.FinancialRecordRepository;
import com.finance.dashboard.security.RequestContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class FinancialRecordService {
    private final FinancialRecordRepository repository;

    public FinancialRecordService(FinancialRecordRepository repository) {
        this.repository = repository;
    }

    public FinancialRecord create(FinancialRecordRequest req) {
        User actor = currentUser();
        if (actor.getRole() == Role.VIEWER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Viewer cannot create records");
        }
        FinancialRecord r = new FinancialRecord();
        apply(req, r);
        r.setCreatedBy(actor);
        return repository.save(r);
    }

    public List<FinancialRecord> list(RecordType type, String category, LocalDate fromDate, LocalDate toDate) {
        return repository.search(type, category, fromDate, toDate);
    }

    public FinancialRecord update(Long id, FinancialRecordRequest req) {
        User actor = currentUser();
        if (actor.getRole() == Role.VIEWER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Viewer cannot update records");
        }
        FinancialRecord record = getActiveById(id);
        apply(req, record);
        return repository.save(record);
    }

    public void delete(Long id) {
        User actor = currentUser();
        if (actor.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only admin can delete records");
        }
        FinancialRecord record = getActiveById(id);
        record.setActive(false);
        repository.save(record);
    }

    public FinancialRecord getById(Long id) {
        return getActiveById(id);
    }

    private FinancialRecord getActiveById(Long id) {
        FinancialRecord record = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Record not found"));
        if (!Boolean.TRUE.equals(record.getActive())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Record not found");
        }
        return record;
    }

    private User currentUser() {
        User user = RequestContext.getCurrentUser();
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthenticated request");
        }
        return user;
    }

    private void apply(FinancialRecordRequest req, FinancialRecord r) {
        r.setAmount(req.getAmount());
        r.setType(req.getType());
        r.setCategory(req.getCategory());
        r.setRecordDate(req.getRecordDate());
        r.setNotes(req.getNotes());
    }
}
