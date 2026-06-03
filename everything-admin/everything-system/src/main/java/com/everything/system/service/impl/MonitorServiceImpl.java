package com.everything.system.service.impl;

import com.everything.system.model.monitor.*;
import com.everything.system.service.MonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

@Slf4j
@Service
public class MonitorServiceImpl implements MonitorService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final SystemInfo systemInfo;

    private volatile Server cachedServer;
    private volatile long[] prevTicks;

    public MonitorServiceImpl(RedisTemplate<String, Object> redisTemplate, SystemInfo systemInfo) {
        this.redisTemplate = redisTemplate;
        this.systemInfo = systemInfo;
    }

    @Override
    public Server getServerInfo() {
        if (cachedServer == null) {
            refreshServerInfo();
        }
        return cachedServer;
    }

    @Scheduled(fixedDelay = 60000, initialDelay = 0)
    public void refreshServerInfo() {
        try {
            Server server = new Server();
            HardwareAbstractionLayer hal = systemInfo.getHardware();

            server.setCpu(getCpuInfo(hal.getProcessor()));
            server.setMem(getMemInfo(hal.getMemory()));
            server.setJvm(getJvmInfo());
            server.setSys(getSysInfo());
            server.setDisks(getDiskInfo(systemInfo.getOperatingSystem()));

            cachedServer = server;
        } catch (Exception e) {
            log.error("获取服务器信息失败", e);
        }
    }

    private Cpu getCpuInfo(CentralProcessor processor) {
        Cpu cpu = new Cpu();
        cpu.setCoreCount(processor.getLogicalProcessorCount());

        long[] currentTicks = processor.getSystemCpuLoadTicks();
        long[] prev = prevTicks;
        prevTicks = currentTicks;

        if (prev == null) {
            return cpu;
        }

        long user = currentTicks[CentralProcessor.TickType.USER.getIndex()] - prev[CentralProcessor.TickType.USER.getIndex()];
        long sys = currentTicks[CentralProcessor.TickType.SYSTEM.getIndex()] - prev[CentralProcessor.TickType.SYSTEM.getIndex()];
        long idle = currentTicks[CentralProcessor.TickType.IDLE.getIndex()] - prev[CentralProcessor.TickType.IDLE.getIndex()];
        long total = user + sys + idle;

        cpu.setUserRate(total > 0 ? Math.round(user * 100.0 / total * 100.0) / 100.0 : 0);
        cpu.setSysRate(total > 0 ? Math.round(sys * 100.0 / total * 100.0) / 100.0 : 0);
        cpu.setIdleRate(total > 0 ? Math.round(idle * 100.0 / total * 100.0) / 100.0 : 0);
        cpu.setUsedRate(Math.round((cpu.getUserRate() + cpu.getSysRate()) * 100.0) / 100.0);

        return cpu;
    }

    private Mem getMemInfo(GlobalMemory memory) {
        Mem mem = new Mem();
        mem.setTotal(memory.getTotal());
        mem.setFree(memory.getAvailable());
        mem.setUsed(memory.getTotal() - memory.getAvailable());
        mem.setUsageRate(Math.round(mem.getUsed() * 100.0 / mem.getTotal() * 100.0) / 100.0);
        return mem;
    }

    private Jvm getJvmInfo() {
        Jvm jvm = new Jvm();
        Properties props = System.getProperties();
        jvm.setVersion(props.getProperty("java.version"));
        jvm.setHome(props.getProperty("java.home"));

        Runtime runtime = Runtime.getRuntime();
        jvm.setMaxMemory(runtime.maxMemory());
        jvm.setTotalMemory(runtime.totalMemory());
        jvm.setFreeMemory(runtime.freeMemory());
        jvm.setUsedMemory(runtime.totalMemory() - runtime.freeMemory());
        jvm.setUsageRate(Math.round(jvm.getUsedMemory() * 100.0 / jvm.getMaxMemory() * 100.0) / 100.0);

        RuntimeMXBean mxBean = ManagementFactory.getRuntimeMXBean();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        jvm.setStartTime(sdf.format(new Date(mxBean.getStartTime())));
        long runMs = mxBean.getUptime();
        long days = runMs / 86400000;
        long hours = (runMs % 86400000) / 3600000;
        long minutes = (runMs % 3600000) / 60000;
        jvm.setRunTime(days + "天" + hours + "小时" + minutes + "分钟");

        return jvm;
    }

    private Sys getSysInfo() {
        Sys sys = new Sys();
        Properties props = System.getProperties();
        sys.setOsName(props.getProperty("os.name"));
        sys.setOsArch(props.getProperty("os.arch"));
        try {
            sys.setHostname(InetAddress.getLocalHost().getHostName());
            sys.setServerIp(InetAddress.getLocalHost().getHostAddress());
        } catch (Exception e) {
            sys.setHostname("unknown");
            sys.setServerIp("unknown");
        }
        return sys;
    }

    private List<Disk> getDiskInfo(OperatingSystem os) {
        List<Disk> disks = new ArrayList<>();
        FileSystem fs = os.getFileSystem();
        for (OSFileStore store : fs.getFileStores()) {
            Disk disk = new Disk();
            disk.setMount(store.getMount());
            disk.setType(store.getType());
            disk.setTotal(store.getTotalSpace());
            disk.setFree(store.getFreeSpace());
            disk.setUsed(store.getTotalSpace() - store.getFreeSpace());
            disk.setUsageRate(store.getTotalSpace() > 0
                ? Math.round(disk.getUsed() * 100.0 / store.getTotalSpace() * 100.0) / 100.0
                : 0);
            disks.add(disk);
        }
        return disks;
    }
}
