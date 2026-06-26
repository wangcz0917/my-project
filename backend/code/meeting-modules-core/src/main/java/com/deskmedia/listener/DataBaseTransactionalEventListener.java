package com.deskmedia.listener;

import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import com.deskmedia.listener.handle.DataBaseTransferElasticSearchHandle;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class DataBaseTransactionalEventListener {

    @Autowired
    private DataBaseTransferElasticSearchHandle dataBaseTransferElasticSearchHandle;

    @Value("${upload.root}")
    private String uploadRoot;

    /**
     * 监听数据库事务提交，并将关注的数据同步到es库中
     * @param event
     * @return void
     * @author chenjc
     * @date 2024/2/22 15:10
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void syncEsData(final DatabaseAfterTransactionEvent event) {
        Class dataClass = event.getDataClass();
        DatabaseAfterTransactionEvent.Action action = event.getAction();
        dataBaseTransferElasticSearchHandle.syncEsData(event);
    }

}
