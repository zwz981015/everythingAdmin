package com.everything.system.model.monitor;

import lombok.Data;

@Data
public class Jvm {
    private String version;
    private String home;
    private long maxMemory;
    private long totalMemory;
    private long freeMemory;
    private long usedMemory;
    private double usageRate;
    private String startTime;
    private String runTime;
}
