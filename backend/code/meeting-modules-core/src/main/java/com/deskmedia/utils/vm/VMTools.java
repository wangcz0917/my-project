package com.deskmedia.utils.vm;

import com.deskmedia.utils.vm.entity.VMachine;
import com.vmware.vim25.*;
import com.vmware.vim25.mo.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Jun
 */
public class VMTools {

    private static final String SUCCESS = "success";
    private static final String FAIL = "fail";

    /**
     * 克隆
     *
     * @param oriName    :
     * @param targetName :
     * @return :
     */
    public static String cloneVM(String oriName, String targetName) {
        ServiceInstance session = null;
        try {

            session = VMSession.getInstance();
            ManagedEntity mes = new InventoryNavigator(session.getRootFolder()).searchManagedEntity("VirtualMachine", oriName);
            if (mes != null) {
                VirtualMachine vm = (VirtualMachine) mes;
                VirtualMachineCloneSpec cloneSpec = new VirtualMachineCloneSpec();
                cloneSpec.setLocation(new VirtualMachineRelocateSpec());
                cloneSpec.setPowerOn(false);
                cloneSpec.setTemplate(false);

                Task task = vm.cloneVM_Task((Folder) vm.getParent(), targetName, cloneSpec);
                System.out.println("Launching the VM clone task. " + "Please wait ...");

                String status = task.waitForTask();
                if (Task.SUCCESS.equals(status)) {
                    System.out.println("VM got cloned successfully.");
                    return SUCCESS;
                }
            }
        } catch (Exception e) {
            return FAIL;
        } finally {
            if (session != null) {
                session.getServerConnection().logout();
            }
        }
        return FAIL;
    }

    /**
     * 关机
     *
     * @param name : 虚拟机名
     * @return :
     */
    public static String shutdown(String name) {
        ServiceInstance session = null;
        try {
            session = VMSession.getManagerInstance();

            ManagedEntity mes = new InventoryNavigator(session.getRootFolder()).searchManagedEntity("VirtualMachine", name);
            if (mes != null) {
                VirtualMachine vm = (VirtualMachine) mes;
                //虚拟机重新加载
                //vm.reload()
                //重启
                //vm.rebootGuest()
                //虚拟机关机
                vm.shutdownGuest();
                //虚拟机待机
                //vm.standbyGuest()
                //开机
                //Task task = vm.powerOnVM_Task(null)
            } else {
                return FAIL;
            }

            session.getServerConnection().logout();

        } catch (Exception e) {
            e.printStackTrace();
            return FAIL;
        } finally {
            if (session != null) {
                session.getServerConnection().logout();
            }
        }
        return SUCCESS;
    }

    /**
     * 开机
     *
     * @param name : 虚拟机名
     * @return :
     */
    public static String powerOn(String name) {
        ServiceInstance session = null;
        try {
            Task task = null;
            session = VMSession.getManagerInstance();

            ManagedEntity mes = new InventoryNavigator(session.getRootFolder()).searchManagedEntity("VirtualMachine", name);
            if (mes != null) {
                VirtualMachine vm = (VirtualMachine) mes;
                task = vm.powerOnVM_Task(null);
            }
            assert task != null;
            String status = task.waitForTask();
            if (Task.SUCCESS.equals(status)) {
                return SUCCESS;
            }
            return FAIL;
        } catch (Exception e) {
            e.printStackTrace();
            return FAIL;
        } finally {
            if (session != null) {
                session.getServerConnection().logout();
            }
        }
    }

    /**
     * 重启
     *
     * @param name : 虚拟机名
     * @return :
     */
    public static String reboot(String name) {
        ServiceInstance session = null;
        try {

            session = VMSession.getManagerInstance();

            ManagedEntity mes = new InventoryNavigator(session.getRootFolder()).searchManagedEntity("VirtualMachine", name);
            if (mes != null) {
                VirtualMachine vm = (VirtualMachine) mes;
                vm.rebootGuest();
            }
            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            return FAIL;
        } finally {
            if (session != null) {
                session.getServerConnection().logout();
            }
        }
    }

    /**
     * 获取所有虚拟机
     *
     * @return :
     */
    public static List<VMachine> getAllVMachine() {
        ServiceInstance session = null;
        try {
            List<VMachine> vms = new ArrayList<>();
            ManagedEntity[] mes;
            session = VMSession.getInstance();
            mes = new InventoryNavigator(session.getRootFolder()).searchManagedEntities("HostSystem");
            for (ManagedEntity me : mes) {
                HostSystem hs = (HostSystem) me;
                vms.addAll(getAllVM(hs));
            }
            return vms;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (session != null) {
                session.getServerConnection().logout();
            }
        }
    }

    /**
     * 获取所有虚拟机(内部)
     *
     * @param hs :
     * @return :
     * @throws Exception :
     */
    private static List<VMachine> getAllVM(HostSystem hs) throws Exception {

        VirtualMachine[] vms = hs.getVms();
        List<VMachine> machines = new ArrayList<>();

        for (VirtualMachine vm : vms) {
            VirtualMachineConfigInfo config = vm.getConfig();
            VirtualMachineSummary summary = vm.getSummary();
            VMachine vmachine = new VMachine();
            vmachine.setName(vm.getName());
            vmachine.setUuid(config.getUuid());
            VirtualEthernetCard vec = getMac(config.getHardware());
            assert vec != null;
            vmachine.setMac(vec.getMacAddress().toUpperCase());
            vmachine.setPortgroup(vec.getDeviceInfo().getSummary());
            vmachine.setVmPath(config.getFiles().getVmPathName());
            vmachine.setVmID(vm.getMOR().get_value());
            vmachine.setModel(config.getGuestFullName());
            vmachine.setPower(summary.getRuntime().getPowerState().name());
            vmachine.setHealth(vm.getOverallStatus().name());
            vmachine.setVersion(config.getVersion());
            vmachine.setVmIP(summary.getGuest().getIpAddress());
            vmachine.setCpucount(String.valueOf(vm.getSummary().getConfig().numCpu));
            machines.add(vmachine);
        }
        return machines;
    }

    /**
     * 删除虚拟机
     * @param name :
     * @return :
     */
    public static String deleteVm(String name) {
        ServiceInstance session = null;
        try {

            session = VMSession.getInstance();

            ManagedEntity mes = new InventoryNavigator(session.getRootFolder()).searchManagedEntity("VirtualMachine", name);
            Task task = null;
            if (mes != null) {
                VirtualMachine vm = (VirtualMachine) mes;
                task = vm.destroy_Task();
            }
            assert task != null;
            if (Task.SUCCESS.equals(task.waitForTask())) {
                return SUCCESS;
            }
        } catch (Exception e) {
            e.printStackTrace();
            //return FAIL;
        } finally {
            if (session != null) {
                session.getServerConnection().logout();
            }
        }
        return FAIL;
    }

    private static VirtualEthernetCard getMac(VirtualHardware hardware) {

        VirtualDevice[] devices = hardware.getDevice();
        for (VirtualDevice device : devices) {
            if (device instanceof VirtualEthernetCard) {
                return ((VirtualEthernetCard) device);
            }
        }
        return null;
    }

}
