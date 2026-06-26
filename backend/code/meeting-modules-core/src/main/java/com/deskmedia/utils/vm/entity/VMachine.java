package com.deskmedia.utils.vm.entity;

import lombok.Data;

@Data
public class VMachine {

    private String name;
    private String uuid;
    private String mac;
    private String portgroup;
    private String vmPath;
    private String vmID;
    private String model;
    private String power;
    private String health;
    private String version;
    private String vmIP;
    private String cpucount;

}
