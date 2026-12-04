package com.example.sms.service;

import com.example.sms.mapper.LogMapper;
import com.example.sms.entity.SysLog;
import com.example.sms.common.PageResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogService {

    private final LogMapper logMapper;

    public LogService(LogMapper logMapper) {
        this.logMapper = logMapper;
    }

    public void record(String username, String operation, String method, String params, String ip) {
        SysLog log = new SysLog();
        log.setUsername(username);
        log.setOperation(operation != null && operation.length() > 190 ? operation.substring(0, 190) : operation);
        log.setMethod(method);
        log.setParams(params != null && params.length() > 490 ? params.substring(0, 490) : params);
        log.setIp(ip);
        try {
            logMapper.insert(log);
        } catch (Exception ignored) {
            // 日志写入失败不影响业务流程
        }
    }

    public PageResult<SysLog> page(String keyword, int pageNum, int pageSize) {
        int offset = PageResult.offset(pageNum, pageSize);
        List<SysLog> list = logMapper.list(keyword, offset, pageSize);
        long total = logMapper.count(keyword);
        return new PageResult<SysLog>(list, total, pageNum, pageSize);
    }

    public void clear() {
        logMapper.clear();
    }
}