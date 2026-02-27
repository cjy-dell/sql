package org.example.sql.service;

import org.example.sql.model.District;
import org.springframework.stereotype.Service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 地区服务类
 * 用于读取和管理地区编码数据
 */
@Service
public class DistrictService {
    
    private List<District> allDistricts;
    private Map<String, District> adcodeMap;
    private Map<String, List<District>> provinceCityMap;
    private Map<String, List<District>> cityDistrictMap;
    
    /**
     * 初始化地区数据
     * 从Excel文件中读取地区编码数据
     */
    public void initDistrictData() {
        try {
            String excelFilePath = "AMap_adcode_citycode.xlsx";
            allDistricts = readExcelFile(excelFilePath);
            buildDistrictMaps();
            System.out.println("地区数据初始化完成，共加载 " + allDistricts.size() + " 条记录");
        } catch (Exception e) {
            System.err.println("初始化地区数据失败:");
            e.printStackTrace();
            allDistricts = new ArrayList<>();
            adcodeMap = new HashMap<>();
            provinceCityMap = new HashMap<>();
            cityDistrictMap = new HashMap<>();
        }
    }
    
    /**
     * 读取Excel文件中的地区编码数据
     */
    private List<District> readExcelFile(String filePath) throws IOException {
        List<District> districts = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            // 跳过表头行
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;
                
                District district = new District();
                
                // 读取各列数据
                if (row.getCell(0) != null) {
                    district.setName(row.getCell(0).getStringCellValue());
                }
                
                if (row.getCell(1) != null) {
                    Cell cell = row.getCell(1);
                    if (cell.getCellType() == CellType.STRING) {
                        district.setAdcode(cell.getStringCellValue());
                    } else if (cell.getCellType() == CellType.NUMERIC) {
                        district.setAdcode(String.valueOf((int) cell.getNumericCellValue()));
                    }
                }
                
                if (row.getCell(2) != null) {
                    district.setCitycode(row.getCell(2).getStringCellValue());
                }
                
                // 计算地区级别和父级编码
                String adcode = district.getAdcode();
                if (adcode != null) {
                    if (adcode.length() == 2) {
                        district.setLevel("province");
                        district.setParentAdcode("0");
                    } else if (adcode.length() == 4) {
                        district.setLevel("city");
                        district.setParentAdcode(adcode.substring(0, 2));
                    } else if (adcode.length() == 6) {
                        district.setLevel("district");
                        district.setParentAdcode(adcode.substring(0, 4));
                    }
                }
                
                districts.add(district);
            }
        }
        
        return districts;
    }
    
    /**
     * 构建地区数据映射
     */
    private void buildDistrictMaps() {
        adcodeMap = new HashMap<>();
        provinceCityMap = new HashMap<>();
        cityDistrictMap = new HashMap<>();
        
        for (District district : allDistricts) {
            // 构建adcode到地区的映射
            adcodeMap.put(district.getAdcode(), district);
            
            // 构建省份到城市的映射
            if ("province".equals(district.getLevel())) {
                provinceCityMap.put(district.getAdcode(), new ArrayList<>());
            } else if ("city".equals(district.getLevel())) {
                String parentAdcode = district.getParentAdcode();
                if (!provinceCityMap.containsKey(parentAdcode)) {
                    provinceCityMap.put(parentAdcode, new ArrayList<>());
                }
                provinceCityMap.get(parentAdcode).add(district);
            }
            
            // 构建城市到区县的映射
            if ("district".equals(district.getLevel())) {
                String parentAdcode = district.getParentAdcode();
                if (!cityDistrictMap.containsKey(parentAdcode)) {
                    cityDistrictMap.put(parentAdcode, new ArrayList<>());
                }
                cityDistrictMap.get(parentAdcode).add(district);
            }
        }
    }
    
    /**
     * 获取所有省份列表
     */
    public List<District> getProvinces() {
        List<District> provinces = new ArrayList<>();
        for (District district : allDistricts) {
            if ("province".equals(district.getLevel())) {
                provinces.add(district);
            }
        }
        return provinces;
    }
    
    /**
     * 根据省份编码获取城市列表
     */
    public List<District> getCitiesByProvince(String provinceAdcode) {
        return provinceCityMap.getOrDefault(provinceAdcode, new ArrayList<>());
    }
    
    /**
     * 根据城市编码获取区县列表
     */
    public List<District> getDistrictsByCity(String cityAdcode) {
        return cityDistrictMap.getOrDefault(cityAdcode, new ArrayList<>());
    }
    
    /**
     * 根据adcode获取地区信息
     */
    public District getDistrictByAdcode(String adcode) {
        return adcodeMap.get(adcode);
    }
    
    /**
     * 根据地区名称搜索地区
     */
    public List<District> searchDistrictsByName(String keyword) {
        List<District> results = new ArrayList<>();
        for (District district : allDistricts) {
            if (district.getName() != null && district.getName().contains(keyword)) {
                results.add(district);
            }
        }
        return results;
    }
    
    /**
     * 获取地区总数
     */
    public int getDistrictCount() {
        return allDistricts.size();
    }
}
