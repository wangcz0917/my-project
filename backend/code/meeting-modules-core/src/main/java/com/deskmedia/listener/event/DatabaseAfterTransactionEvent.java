package com.deskmedia.listener.event;

import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * 数据库事务提交后事件
 * @author chenjc
 * @date 2024/2/22 15:02
 */
public class DatabaseAfterTransactionEvent extends ApplicationEvent {

    /**
     * 仅用作标记，表示需要那些数据的变化会产生这个事件
     * @author chenjc
     * @date 2024/2/22 15:02
     */
    public interface Mark{
    }

    /**
     * 定义数据变化动作
     * @author chenjc
     * @date 2024/2/23 14:02
     */
    public enum Action{
        CREATE, UPDATE, DELETE
    }


    private final Action action;

    private final Class dataClass;

    public DatabaseAfterTransactionEvent(Action action, Class dataClass, Object source) {
        super(source);
        this.action = action;
        this.dataClass = dataClass;
    }

    public Action getAction() {
        return action;
    }

    public Class getDataClass() {
        return dataClass;
    }
}
