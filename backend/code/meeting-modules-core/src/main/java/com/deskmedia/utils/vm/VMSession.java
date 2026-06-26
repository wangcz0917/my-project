package com.deskmedia.utils.vm;

import com.vmware.vim25.mo.ServiceInstance;

import java.net.URL;

/**
 * @author Jun -> 2019-4-10.
 */
public class VMSession {

    private static ServiceInstance serviceInstance = null;

    private static final String IP = "192.168.10.169";
    private static final String USERNAME = "vsphere.local\\administrator";
    private static final String PASSWORD = "Admin123.";

    private static final String MANAGER_IP = "192.168.10.168";
    private static final String MANAGER_USERNAME = "root";
    private static final String MANAGER_PASSWORD = "admin123.";

    public synchronized static ServiceInstance getInstance() throws Exception {
        return getInstance(IP, USERNAME, PASSWORD);
    }

    public synchronized static ServiceInstance getManagerInstance() throws Exception {
        return getInstance(MANAGER_IP, MANAGER_USERNAME, MANAGER_PASSWORD);
    }

    public synchronized static ServiceInstance getInstance(String ip, String username, String password) throws Exception {

        //if (serviceInstance == null) {
            serviceInstance = new ServiceInstance(new URL("https", ip, "/sdk"), username, password, true);
        //}
        return serviceInstance;
    }

    public static void destroy(ServiceInstance si) {
        si.getServerConnection().logout();
    }
}