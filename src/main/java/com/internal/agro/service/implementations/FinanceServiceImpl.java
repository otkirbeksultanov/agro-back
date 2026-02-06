package com.internal.agro.service.implementations;

import com.internal.agro.entity.TransactionLog;
import com.internal.agro.entity.farmer.FarmerBalance;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.order.OrderStatus;
import com.internal.agro.repository.FarmerBalanceRepository;
import com.internal.agro.repository.SubOrderRepository;
import com.internal.agro.repository.TransactionLogRepository;
import com.internal.agro.response.FarmerFinanceResponse;
import com.internal.agro.response.TransactionResponse;
import com.internal.agro.service.FinanceService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {
    
    private final SecurityUtils securityUtils;
    private final FarmerBalanceRepository farmerBalanceRepository;
    private final TransactionLogRepository transactionLogRepository;
    private final SubOrderRepository subOrderRepository;
    
    private static final Map<String, String> TYPE_LABELS = Map.of(
        "PAYMENT_TO_FARMER", "Выплата за заказ",
        "CUSTOMER_DEPOSIT", "Депозит клиента",
        "WITHDRAWAL", "Снятие средств",
        "REFUND", "Возврат"
    );
    
    @Override
    @Transactional(readOnly = true)
    public FarmerFinanceResponse getFinanceOverview() {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        
        // Current balance
        Double currentBalance = farmerBalanceRepository.findByFarmer(farmer)
                .map(FarmerBalance::getBalance)
                .orElse(0.0);
        
        // Total earnings and commission
        Double totalEarnings = transactionLogRepository.sumAmountByFarmer(farmer);
        Double totalCommission = transactionLogRepository.sumCommissionByFarmer(farmer);
        Long totalTransactions = transactionLogRepository.countByFarmer(farmer);
        
        // Pending amount (orders in progress)
        Double pendingAmount = calculatePendingAmount(farmer);
        
        // This month earnings
        LocalDateTime thisMonthStart = YearMonth.now().atDay(1).atStartOfDay();
        LocalDateTime thisMonthEnd = YearMonth.now().atEndOfMonth().atTime(23, 59, 59);
        Double thisMonthEarnings = transactionLogRepository.sumAmountByFarmerAndPeriod(farmer, thisMonthStart, thisMonthEnd);
        
        // Last month earnings
        LocalDateTime lastMonthStart = YearMonth.now().minusMonths(1).atDay(1).atStartOfDay();
        LocalDateTime lastMonthEnd = YearMonth.now().minusMonths(1).atEndOfMonth().atTime(23, 59, 59);
        Double lastMonthEarnings = transactionLogRepository.sumAmountByFarmerAndPeriod(farmer, lastMonthStart, lastMonthEnd);
        
        // Earnings change
        double earningsChange = 0.0;
        if (lastMonthEarnings != null && lastMonthEarnings > 0) {
            earningsChange = ((thisMonthEarnings - lastMonthEarnings) / lastMonthEarnings) * 100;
        }
        
        // Monthly chart for last 6 months
        List<FarmerFinanceResponse.MonthlyEarning> monthlyChart = buildMonthlyChart(farmer);
        
        return FarmerFinanceResponse.builder()
                .currentBalance(currentBalance != null ? currentBalance : 0.0)
                .totalEarnings(totalEarnings != null ? totalEarnings : 0.0)
                .totalCommission(totalCommission != null ? totalCommission : 0.0)
                .pendingAmount(pendingAmount)
                .totalTransactions(totalTransactions != null ? totalTransactions : 0L)
                .thisMonthEarnings(thisMonthEarnings != null ? thisMonthEarnings : 0.0)
                .lastMonthEarnings(lastMonthEarnings != null ? lastMonthEarnings : 0.0)
                .earningsChange(earningsChange)
                .monthlyChart(monthlyChart)
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(int page, int size) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        
        return transactionLogRepository.findByFarmerOrderByCreatedAtDesc(farmer, PageRequest.of(page, size))
                .map(this::mapToResponse);
    }
    
    @Override
    public byte[] exportTransactionsToExcel(LocalDate startDate, LocalDate endDate) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        
        List<TransactionLog> transactions = transactionLogRepository
                .findByFarmerAndCreatedAtBetweenOrderByCreatedAtDesc(farmer, start, end);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Transactions");
            
            // Header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            // Date style
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("dd.MM.yyyy HH:mm"));
            
            // Currency style
            CellStyle currencyStyle = workbook.createCellStyle();
            currencyStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00 ₸"));
            
            // Header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Дата", "Тип", "Сумма", "Комиссия", "№ Заказа"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Data rows
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
            int rowNum = 1;
            for (TransactionLog tx : transactions) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(tx.getId());
                row.createCell(1).setCellValue(tx.getCreatedAt().format(formatter));
                row.createCell(2).setCellValue(TYPE_LABELS.getOrDefault(tx.getType(), tx.getType()));
                
                Cell amountCell = row.createCell(3);
                amountCell.setCellValue(tx.getAmount() != null ? tx.getAmount() : 0);
                amountCell.setCellStyle(currencyStyle);
                
                Cell commissionCell = row.createCell(4);
                commissionCell.setCellValue(tx.getCommission() != null ? tx.getCommission() : 0);
                commissionCell.setCellStyle(currencyStyle);
                
                row.createCell(5).setCellValue(tx.getOrderId() != null ? tx.getOrderId().toString() : "-");
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
            
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при создании Excel файла", e);
        }
    }
    
    private Double calculatePendingAmount(FarmerProfile farmer) {
        // Sum of sub-orders that are in progress (not completed or cancelled)
        return subOrderRepository.findAllByFarmer(farmer).stream()
                .filter(so -> so.getStatus() != OrderStatus.COMPLETED && 
                             so.getStatus() != OrderStatus.CANCELLED &&
                             so.getStatus() != OrderStatus.DELIVERED)
                .mapToDouble(so -> so.getTotalAmount() != null ? so.getTotalAmount() * 0.9 : 0) // 90% after commission
                .sum();
    }
    
    private List<FarmerFinanceResponse.MonthlyEarning> buildMonthlyChart(FarmerProfile farmer) {
        List<FarmerFinanceResponse.MonthlyEarning> chart = new ArrayList<>();
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM", new Locale("ru"));
        
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            LocalDateTime start = ym.atDay(1).atStartOfDay();
            LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);
            
            Double earnings = transactionLogRepository.sumAmountByFarmerAndPeriod(farmer, start, end);
            Double commission = transactionLogRepository.sumCommissionByFarmerAndPeriod(farmer, start, end);
            
            chart.add(FarmerFinanceResponse.MonthlyEarning.builder()
                    .month(ym.format(monthFormatter))
                    .earnings(earnings != null ? earnings : 0.0)
                    .commission(commission != null ? commission : 0.0)
                    .build());
        }
        
        return chart;
    }
    
    private TransactionResponse mapToResponse(TransactionLog log) {
        return TransactionResponse.builder()
                .id(log.getId())
                .amount(log.getAmount())
                .commission(log.getCommission())
                .type(log.getType())
                .orderId(log.getOrderId())
                .createdAt(log.getCreatedAt())
                .typeLabel(TYPE_LABELS.getOrDefault(log.getType(), log.getType()))
                .build();
    }
}
