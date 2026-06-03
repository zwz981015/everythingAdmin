package com.everything.system.model.monitor;

import lombok.Data;

@Data
public class Cpu {
    private int coreCount;
    private double usedRate;
    private double sysRate;
    private double userRate;
    private double idleRate;
}
