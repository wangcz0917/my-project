package com.deskmedia.api.timing;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.other.entity.TimingNode;
import com.deskmedia.business.other.entity.TimingTask;
import com.deskmedia.business.other.service.impl.TimingTaskService;
import com.deskmedia.exception.OtherException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author: zhangs
 * @date: 2020/1/13 09:55
 */
@RestController
@RequestMapping("/admin/timingTask")
public class TimingTaskApi extends BaseApi {

    @Autowired
    private TimingTaskService timingTaskService;

    @GetMapping("/list")
    public ResultBean list(String search, Integer sysPage, Integer sysRows) {
        IPage<TimingTask> page = new Page<>(sysPage, sysRows);
        IPage<TimingTask> list = timingTaskService.selectList(page, search);
        return new ResultBean(list);
    }

    @PostMapping("/add")
    public ResultBean add(@RequestBody TimingTask timingTask) {
        int res = timingTaskService.addTimingTask(timingTask);
        if (res > 0) {
            return new ResultBean();
        } else {
            throw new OtherException("添加失败");
        }
    }

    @PostMapping("/update")
    public ResultBean update(@RequestBody TimingTask timingTask) {
        int res = timingTaskService.updateTimingTask(timingTask);
        if (res > 0) {
            return new ResultBean();
        } else {
            throw new OtherException("更新失败");
        }
    }

    @PostMapping("/dels")
    public ResultBean dels(@RequestBody List<String> ids) {
        int res = timingTaskService.dels(ids);
        if (res > 0) {
            return new ResultBean();
        } else {
            throw new OtherException("删除失败");
        }
    }

    @PostMapping("/updateStatus")
    public ResultBean updateStatus(@RequestBody JSONObject params) {
        int res = timingTaskService.updateStatus(params.getString("id"), params.getInteger("status"));
        if (res > 0) {
            return new ResultBean();
        } else {
            throw new OtherException("修改失败");
        }
    }

    @GetMapping("/getNodes")
    public ResultBean getNodes(String id) {
        List<TimingNode> list = timingTaskService.getNodes(id);
        return new ResultBean(list);
    }
}
