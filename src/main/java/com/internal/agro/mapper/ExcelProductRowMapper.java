package com.internal.agro.mapper;

import com.internal.agro.dto.ExcelProductRow;
import com.internal.agro.entity.product.UnitType;
import com.internal.agro.exception.BusinessException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class ExcelProductRowMapper {

    private static final Map<String, UnitType> UNIT_MAPPING = Map.ofEntries(
            Map.entry("КГ", UnitType.KG),
            Map.entry("КИЛОГРАММ", UnitType.KG),
            Map.entry("ЛИТР", UnitType.LITER),
            Map.entry("Л", UnitType.LITER),
            Map.entry("ШТ", UnitType.PCS),
            Map.entry("ШТУКА", UnitType.PCS),
            Map.entry("ТОННА", UnitType.TON),
            Map.entry("Т", UnitType.TON),
            Map.entry("T", UnitType.TON),
            Map.entry("BO", UnitType.BOX),
            Map.entry("PACK", UnitType.PACK)
    );

    public ExcelProductRow mapRow(Row row) {
        ExcelProductRow dto = new ExcelProductRow();
        dto.setTitle(getString(row, 0));
        dto.setDescription(getString(row, 1));
        dto.setPrice(getDouble(row, 2));
        dto.setStockQuantity(getInteger(row, 3));
        dto.setUnit(getUnitValue(row, 4));
        dto.setMinOrderQuantity(getInteger(row, 5));
        dto.setCategoryIds(parseCategoryIds(getString(row, 6)));
        return dto;
    }
    private String getString(Row row, int col) {
        Cell cell = row.getCell(col);
        return cell != null ? cell.toString().trim() : null;
    }

    private Double getDouble(Row row, int col) {
        String value = getString(row, col);
        if (value == null || value.isEmpty()) return null;
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new BusinessException("Некорректное число в колонке " + col + ": " + value);
        }
    }

    private Integer getInteger(Row row, int col) {
        Double d = getDouble(row, col);
        return d != null ? d.intValue() : null;
    }

    private UnitType getUnitValue(Row row, int col) {
        String value = getString(row, col);
        if (value == null) return null;

        UnitType unit = UNIT_MAPPING.get(value.trim().toUpperCase());
        if (unit == null) {
            throw new BusinessException("Неизвестная единица измерения: " + value);
        }
        return unit;
    }

    private List<Long> parseCategoryIds(String cellValue) {
        if (cellValue == null || cellValue.isEmpty()) return List.of();

        return Arrays.stream(cellValue.split(","))
                .map(String::trim)
                .map(Long::parseLong)
                .toList();
    }
}
