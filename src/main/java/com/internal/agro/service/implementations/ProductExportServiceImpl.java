package com.internal.agro.service.implementations;

import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.product.Product;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.service.ProductExportService;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductExportServiceImpl implements ProductExportService {
    private final ProductRepository productRepository;

    @Override
    public ByteArrayInputStream exportProductsToExcel() throws IOException {
        List<Product> products = productRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Products");

            Row header = sheet.createRow(0);
            String[] columns = {
                    "ID", "Название", "Краткое описание", "Описание",
                    "Цена", "Финальная цена", "Количество на складе", "Минимальный заказ",
                    "Единица", "Доставка", "Активен", "Статус",
                    "Просмотры", "Заказы", "Ссылка (Slug)", "SKU", "Штрихкод",
                    "Ферма", "Категории", "Рейтинг"
            };

            for (int i = 0; i < columns.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
            }

            int rowIdx = 1;
            for (Product product : products) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(product.getId());
                row.createCell(1).setCellValue(product.getTitle());
                row.createCell(2).setCellValue(safeStr(product.getShortDescription()));
                row.createCell(3).setCellValue(safeStr(product.getDescription()));
                row.createCell(4).setCellValue(safeDouble(product.getPrice()));
                row.createCell(5).setCellValue(safeDouble(product.getFinalPrice()));
                row.createCell(6).setCellValue(safeInt(product.getStockQuantity()));
                row.createCell(7).setCellValue(safeInt(product.getMinOrderQuantity()));
                row.createCell(8).setCellValue(product.getUnit() != null ? product.getUnit().name() : "");
                row.createCell(9).setCellValue(Boolean.TRUE.equals(product.getDeliveryAvailable()) ? "Да" : "Нет");
                row.createCell(10).setCellValue(Boolean.TRUE.equals(product.getIsActive()) ? "Да" : "Нет");
                row.createCell(11).setCellValue(product.getStatus() != null ? product.getStatus().name() : "");
                row.createCell(12).setCellValue(safeInt(product.getViewsCount()));
                row.createCell(13).setCellValue(safeInt(product.getOrdersCount()));
                row.createCell(14).setCellValue(safeStr(product.getSlug()));
                row.createCell(15).setCellValue(safeStr(product.getSku()));
                row.createCell(16).setCellValue(safeStr(product.getBarcode()));
                row.createCell(17).setCellValue(product.getFarmer() != null ? product.getFarmer().getFarmName() : "");
                row.createCell(18).setCellValue(String.join(", ",
                        product.getCategories().stream().map(Category::getName).toList()));
                row.createCell(19).setCellValue(product.getAverageRating());
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }

    private String safeStr(String val) {
        return val == null ? "" : val;
    }

    private double safeDouble(Double val) {
        return val == null ? 0.0 : val;
    }

    private int safeInt(Integer val) {
        return val == null ? 0 : val;
    }
}
