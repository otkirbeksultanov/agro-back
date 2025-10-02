package com.internal.agro.service.implementations;

import com.internal.agro.dto.ExcelProductRow;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.UnitType;
import com.internal.agro.exception.BusinessException;
import com.internal.agro.factory.ProductFactory;
import com.internal.agro.mapper.ExcelProductRowMapper;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.service.ExcelImportService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelImportServiceImpl implements ExcelImportService {

    private final ExcelProductRowMapper rowMapper;
    private final ProductFactory productFactory;
    private final ProductRepository productRepository;
    private final SecurityUtils securityUtils;

    public List<Product> importFromExcel(MultipartFile file) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);

            List<Product> products = new ArrayList<>();
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                ExcelProductRow dto = rowMapper.mapRow(row);
                Product product = productFactory.fromExcelRow(dto, farmer);
                products.add(product);
            }
            return productRepository.saveAll(products);
        } catch (IOException e) {
            throw new BusinessException("Ошибка чтения Excel: " + e.getMessage());
        }
    }

}
