package com.finance.dashboard.service;

import com.finance.dashboard.entity.FinancialRecord;
import com.finance.dashboard.entity.RecordType;
import com.finance.dashboard.repository.FinancialRecordRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    private final FinancialRecordRepository repository;

    public DashboardService(FinancialRecordRepository repository) {
        this.repository = repository;
    }

    public Map<String, Object> summary() {
        BigDecimal income = repository.totalByType(RecordType.INCOME);
        BigDecimal expense = repository.totalByType(RecordType.EXPENSE);
        BigDecimal net = income.subtract(expense);

        Map<String, BigDecimal> categoryTotals = new HashMap<>();
        for (Object[] row : repository.categoryTotals()) {
            categoryTotals.put((String) row[0], (BigDecimal) row[1]);
        }

        List<FinancialRecord> recent = repository.findTop5ByActiveTrueOrderByRecordDateDescIdDesc();
        Map<String, BigDecimal> monthlyTrend = monthlyTrend(recent);

        Map<String, Object> data = new HashMap<>();
        data.put("totalIncome", income);
        data.put("totalExpenses", expense);
        data.put("netBalance", net);
        data.put("categoryTotals", categoryTotals);
        data.put("recentActivity", recent);
        data.put("monthlyTrend", monthlyTrend);
        return data;
    }

    private Map<String, BigDecimal> monthlyTrend(List<FinancialRecord> records) {
        Map<String, BigDecimal> trend = new HashMap<>();
        for (FinancialRecord r : records) {
            String key = YearMonth.from(r.getRecordDate()).toString();
            BigDecimal signedAmount = r.getType() == RecordType.INCOME ? r.getAmount() : r.getAmount().negate();
            trend.put(key, trend.getOrDefault(key, BigDecimal.ZERO).add(signedAmount));
        }
        return trend;
    }
}
