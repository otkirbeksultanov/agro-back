package com.internal.agro.service;

import com.internal.agro.response.FarmerFinanceResponse;
import com.internal.agro.response.TransactionResponse;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface FinanceService {
    
    FarmerFinanceResponse getFinanceOverview();
    
    Page<TransactionResponse> getTransactions(int page, int size);
    
    byte[] exportTransactionsToExcel(LocalDate startDate, LocalDate endDate);
}
