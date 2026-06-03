package com.everything.system.model.monitor;

import lombok.Data;

@Data
public class Disk {
    private String mount;
    private String type;
    private long total;
    private long used;
    private long free;
    private double usageRate;
}
