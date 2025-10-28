package com.internal.agro.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;

public interface ProductExportService {
    ByteArrayInputStream exportProductsToExcel() throws IOException;
}
