package com.everything.system.model.monitor;

import lombok.Data;

@Data
public class Mem {
    private long total;
    private long used;
    private long free;
    private double usageRate;
}
