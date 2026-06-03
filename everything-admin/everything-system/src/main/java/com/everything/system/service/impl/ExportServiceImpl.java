package com.everything.system.service.impl;

import com.alibaba.excel.EasyExcel;
import com.everything.system.service.ExportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * 通用导出服务实现
 */
@Slf4j
@Service
public class ExportServiceImpl implements ExportService {

    @Override
    public byte[] exportToExcel(List<?> data, Class<?> headClass, String sheetName) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        EasyExcel.write(outputStream)
                .head(headClass)
                .sheet(sheetName)
                .doWrite(data);
        return outputStream.toByteArray();
    }
}
