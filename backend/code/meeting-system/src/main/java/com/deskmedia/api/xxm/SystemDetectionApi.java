package com.deskmedia.api.xxm;

import com.deskmedia.business.node.entity.NodeRunning;
import com.deskmedia.business.node.service.NodeRunningService;
import com.deskmedia.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author huangqiang
 * @since 2019-09-19
 */
@RestController
@RequestMapping("system")
public class SystemDetectionApi {
    @Autowired
    private NodeRunningService nodeRunningService;

    @GetMapping("/list")
    public Result list() {
        List<NodeRunning> nodeRunnings = nodeRunningService.list();
        Map<String, List<NodeRunning>> collect = nodeRunnings.stream().collect(Collectors.groupingBy(NodeRunning::getMacId));
        List<List<NodeRunning>> list = new ArrayList<>(collect.values());
        List<NodeRunning> rs = new ArrayList<>();
        for (List<NodeRunning> nodes : list) {
            NodeRunning node = getNewestRecord(nodes);
            Integer state = node.getState();
            node.setStateType(state == 1 ? "正常" : "停止");
            rs.add(node);
        }
        return Result.ok(rs);
    }

    private NodeRunning getNewestRecord(List<NodeRunning> nodes) {
        NodeRunning rs = nodes.get(0);
        long maxTime = rs.getUpdateTime().getTime();
        for (NodeRunning node : nodes) {
            long time = node.getUpdateTime().getTime();
            if (time > maxTime) {
                maxTime = time;
                rs = node;
            }
        }
        return rs;
    }

}
