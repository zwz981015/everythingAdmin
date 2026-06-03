package com.everything.system.model.monitor;

import lombok.Data;

@Data
public class Sys {
    private String osName;
    private String osArch;
    private String hostname;
    private String serverIp;
}
