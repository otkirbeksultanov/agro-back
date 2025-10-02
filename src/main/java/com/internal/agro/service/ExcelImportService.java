package com.internal.agro.service;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ExcelImportService {
    List<Product> importFromExcel(MultipartFile file);
}
