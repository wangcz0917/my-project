package com.deskmedia.api.vm;

import com.deskmedia.base.ResultBean;
import com.deskmedia.utils.vm.VMTools;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Jun ->2019-4-10 16:34
 */
@RestController
@RequestMapping("vm")
public class VMController {

    /**
     * 获取所有虚拟机
     *
     * @return ：
     */
    @PostMapping("getAllVM")
    public ResultBean getAllVM() {

        return new ResultBean(VMTools.getAllVMachine());

    }

    @PostMapping("operation/{name}/{type}")
    public ResultBean shutdown(@PathVariable String name, @PathVariable Integer type) {
        switch (type) {
            //shutdown
            case 1:
                return new ResultBean(VMTools.shutdown(name));
            //reboot
            case 2:
                return new ResultBean(VMTools.reboot(name));
            //powerOn
            case 3:
                return new ResultBean(VMTools.powerOn(name));
            //del
            case 4:
                return new ResultBean(VMTools.deleteVm(name));
            //clone
            //case 4: return new ResultBean(VMTools.cloneVM(name, targetName))
            default:
                return new ResultBean("fail");
        }

    }

    @PostMapping("clone/{oriName}/{targetName}")
    public ResultBean clone(@PathVariable String oriName, @PathVariable String targetName) {

        return new ResultBean(VMTools.cloneVM(oriName, targetName));
    }

}
