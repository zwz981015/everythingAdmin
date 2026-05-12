package com.everything.system.service;

import com.everything.system.model.monitor.*;
import com.everything.system.service.impl.MonitorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MonitorService 系统监控服务测试")
class MonitorServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private SystemInfo systemInfo;

    @Mock
    private HardwareAbstractionLayer hardware;

    @Mock
    private CentralProcessor processor;

    @Mock
    private GlobalMemory memory;

    @Mock
    private OperatingSystem os;

    @Mock
    private FileSystem fileSystem;

    @Mock
    private OSFileStore fileStore;

    private MonitorServiceImpl monitorService;

    @BeforeEach
    void setUp() {
        monitorService = new MonitorServiceImpl(redisTemplate, systemInfo);
    }

    @Test
    @DisplayName("getServerInfo - 返回完整的服务器信息")
    void getServerInfo_returnsCompleteServerInfo() {
        // Given - CPU
        when(systemInfo.getHardware()).thenReturn(hardware);
        when(hardware.getProcessor()).thenReturn(processor);
        when(processor.getLogicalProcessorCount()).thenReturn(8);
        long[] prevTicks = new long[CentralProcessor.TickType.values().length];
        long[] ticks = new long[CentralProcessor.TickType.values().length];
        ticks[CentralProcessor.TickType.USER.getIndex()] = 1000;
        ticks[CentralProcessor.TickType.SYSTEM.getIndex()] = 500;
        ticks[CentralProcessor.TickType.IDLE.getIndex()] = 8500;
        when(processor.getSystemCpuLoadTicks()).thenReturn(prevTicks, ticks);

        // Given - Memory
        when(hardware.getMemory()).thenReturn(memory);
        when(memory.getTotal()).thenReturn(16L * 1024 * 1024 * 1024);
        when(memory.getAvailable()).thenReturn(8L * 1024 * 1024 * 1024);

        // Given - Disk
        when(systemInfo.getOperatingSystem()).thenReturn(os);
        when(os.getFileSystem()).thenReturn(fileSystem);
        when(fileStore.getMount()).thenReturn("/");
        when(fileStore.getType()).thenReturn("APFS");
        when(fileStore.getTotalSpace()).thenReturn(500L * 1024 * 1024 * 1024);
        when(fileStore.getFreeSpace()).thenReturn(200L * 1024 * 1024 * 1024);
        when(fileSystem.getFileStores()).thenReturn(List.of(fileStore));

        // When
        Server server = monitorService.getServerInfo();

        // Then
        assertThat(server).isNotNull();

        // CPU assertions
        assertThat(server.getCpu()).isNotNull();
        assertThat(server.getCpu().getCoreCount()).isEqualTo(8);
        assertThat(server.getCpu().getIdleRate()).isGreaterThan(0.0);

        // Memory assertions
        assertThat(server.getMem()).isNotNull();
        assertThat(server.getMem().getTotal()).isEqualTo(16L * 1024 * 1024 * 1024);
        assertThat(server.getMem().getFree()).isEqualTo(8L * 1024 * 1024 * 1024);
        assertThat(server.getMem().getUsed()).isEqualTo(8L * 1024 * 1024 * 1024);
        assertThat(server.getMem().getUsageRate()).isEqualTo(50.0);

        // JVM assertions
        assertThat(server.getJvm()).isNotNull();
        assertThat(server.getJvm().getVersion()).isNotBlank();
        assertThat(server.getJvm().getHome()).isNotBlank();
        assertThat(server.getJvm().getMaxMemory()).isGreaterThan(0L);

        // Sys assertions
        assertThat(server.getSys()).isNotNull();
        assertThat(server.getSys().getOsName()).isNotBlank();

        // Disk assertions
        assertThat(server.getDisks()).isNotNull();
        assertThat(server.getDisks()).hasSize(1);
        assertThat(server.getDisks().get(0).getMount()).isEqualTo("/");
        assertThat(server.getDisks().get(0).getType()).isEqualTo("APFS");
        assertThat(server.getDisks().get(0).getTotal()).isEqualTo(500L * 1024 * 1024 * 1024);
    }

    @Test
    @DisplayName("getServerInfo - CPU使用率计算正确")
    void getServerInfo_cpuUsageCalculatedCorrectly() {
        // Given
        when(systemInfo.getHardware()).thenReturn(hardware);
        when(hardware.getProcessor()).thenReturn(processor);
        when(processor.getLogicalProcessorCount()).thenReturn(4);
        long[] prevTicks = new long[CentralProcessor.TickType.values().length];
        long[] ticks = new long[CentralProcessor.TickType.values().length];
        ticks[CentralProcessor.TickType.USER.getIndex()] = 2000;
        ticks[CentralProcessor.TickType.SYSTEM.getIndex()] = 1000;
        ticks[CentralProcessor.TickType.IDLE.getIndex()] = 7000;
        when(processor.getSystemCpuLoadTicks()).thenReturn(prevTicks, ticks);

        when(hardware.getMemory()).thenReturn(memory);
        when(memory.getTotal()).thenReturn(8L * 1024 * 1024 * 1024);
        when(memory.getAvailable()).thenReturn(4L * 1024 * 1024 * 1024);

        when(systemInfo.getOperatingSystem()).thenReturn(os);
        when(os.getFileSystem()).thenReturn(fileSystem);
        when(fileSystem.getFileStores()).thenReturn(List.of());

        // When
        Server server = monitorService.getServerInfo();

        // Then - total=10000, user=2000(20%), sys=1000(10%), idle=7000(70%)
        Cpu cpu = server.getCpu();
        assertThat(cpu.getUserRate()).isEqualTo(20.0);
        assertThat(cpu.getSysRate()).isEqualTo(10.0);
        assertThat(cpu.getIdleRate()).isEqualTo(70.0);
        assertThat(cpu.getUsedRate()).isEqualTo(30.0);
    }

    @Test
    @DisplayName("getServerInfo - 内存使用率计算正确")
    void getServerInfo_memUsageCalculatedCorrectly() {
        // Given
        when(systemInfo.getHardware()).thenReturn(hardware);
        when(hardware.getProcessor()).thenReturn(processor);
        when(processor.getLogicalProcessorCount()).thenReturn(1);
        when(processor.getSystemCpuLoadTicks()).thenReturn(
            new long[CentralProcessor.TickType.values().length],
            new long[CentralProcessor.TickType.values().length]
        );

        when(hardware.getMemory()).thenReturn(memory);
        when(memory.getTotal()).thenReturn(1000L);
        when(memory.getAvailable()).thenReturn(250L);

        when(systemInfo.getOperatingSystem()).thenReturn(os);
        when(os.getFileSystem()).thenReturn(fileSystem);
        when(fileSystem.getFileStores()).thenReturn(List.of());

        // When
        Server server = monitorService.getServerInfo();

        // Then - total=1000, free=250, used=750, usage=75%
        Mem mem = server.getMem();
        assertThat(mem.getUsed()).isEqualTo(750L);
        assertThat(mem.getUsageRate()).isEqualTo(75.0);
    }

    @Test
    @DisplayName("getServerInfo - 磁盘使用率计算正确")
    void getServerInfo_diskUsageCalculatedCorrectly() {
        // Given
        when(systemInfo.getHardware()).thenReturn(hardware);
        when(hardware.getProcessor()).thenReturn(processor);
        when(processor.getLogicalProcessorCount()).thenReturn(1);
        when(processor.getSystemCpuLoadTicks()).thenReturn(
            new long[CentralProcessor.TickType.values().length],
            new long[CentralProcessor.TickType.values().length]
        );

        when(hardware.getMemory()).thenReturn(memory);
        when(memory.getTotal()).thenReturn(1000L);
        when(memory.getAvailable()).thenReturn(500L);

        when(systemInfo.getOperatingSystem()).thenReturn(os);
        when(os.getFileSystem()).thenReturn(fileSystem);
        when(fileStore.getMount()).thenReturn("/data");
        when(fileStore.getType()).thenReturn("ext4");
        when(fileStore.getTotalSpace()).thenReturn(1000L);
        when(fileStore.getFreeSpace()).thenReturn(400L);
        when(fileSystem.getFileStores()).thenReturn(List.of(fileStore));

        // When
        Server server = monitorService.getServerInfo();

        // Then - total=1000, free=400, used=600, usage=60%
        Disk disk = server.getDisks().get(0);
        assertThat(disk.getUsed()).isEqualTo(600L);
        assertThat(disk.getUsageRate()).isEqualTo(60.0);
    }

    @Test
    @DisplayName("getServerInfo - 多磁盘全部返回")
    void getServerInfo_multipleDisksReturned() {
        // Given
        when(systemInfo.getHardware()).thenReturn(hardware);
        when(hardware.getProcessor()).thenReturn(processor);
        when(processor.getLogicalProcessorCount()).thenReturn(1);
        when(processor.getSystemCpuLoadTicks()).thenReturn(
            new long[CentralProcessor.TickType.values().length],
            new long[CentralProcessor.TickType.values().length]
        );

        when(hardware.getMemory()).thenReturn(memory);
        when(memory.getTotal()).thenReturn(1000L);
        when(memory.getAvailable()).thenReturn(500L);

        OSFileStore store2 = mock(OSFileStore.class);
        when(store2.getMount()).thenReturn("/data");
        when(store2.getType()).thenReturn("ext4");
        when(store2.getTotalSpace()).thenReturn(2000L);
        when(store2.getFreeSpace()).thenReturn(1000L);

        when(systemInfo.getOperatingSystem()).thenReturn(os);
        when(os.getFileSystem()).thenReturn(fileSystem);
        when(fileStore.getMount()).thenReturn("/");
        when(fileStore.getType()).thenReturn("APFS");
        when(fileStore.getTotalSpace()).thenReturn(500L);
        when(fileStore.getFreeSpace()).thenReturn(200L);
        when(fileSystem.getFileStores()).thenReturn(List.of(fileStore, store2));

        // When
        Server server = monitorService.getServerInfo();

        // Then
        assertThat(server.getDisks()).hasSize(2);
        assertThat(server.getDisks().get(0).getMount()).isEqualTo("/");
        assertThat(server.getDisks().get(1).getMount()).isEqualTo("/data");
    }
}
