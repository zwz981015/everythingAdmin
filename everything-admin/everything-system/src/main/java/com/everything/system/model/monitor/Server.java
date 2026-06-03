package com.everything.system.model.monitor;

import lombok.Data;
import java.util.List;

@Data
public class Server {
    private Cpu cpu;
    private Mem mem;
    private Jvm jvm;
    private Sys sys;
    private List<Disk> disks;
}
