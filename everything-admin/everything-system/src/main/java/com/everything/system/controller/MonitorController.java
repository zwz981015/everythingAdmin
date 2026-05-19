package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.system.model.monitor.Server;
import com.everything.system.service.MonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "系统监控")
@RestController
@RequestMapping("/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;

    @Operation(summary = "获取服务器信息")
    @GetMapping("/server")
    public Result<Server> getServer() {
        Server server = monitorService.getServerInfo();
        return Result.success(server);
    }
}
