package com.deskmedia.core.service;

import com.deskmedia.exception.EsUpdateConflictException;
import com.deskmedia.utils.ElasticSearchConstKit;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.apache.http.StatusLine;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;

import java.text.MessageFormat;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
public class EsBaseService {

    protected static ThreadLocal<AtomicInteger> updateConflictRepetitionTimeThreadLocal = ThreadLocal.withInitial(AtomicInteger::new);

    private static final ReentrantLock updateConflictRepetitionLock = new ReentrantLock(true);
    private static final int updateConflictRepetitionLockTimeout = 5;

    /**
     * 执行提供的更新方法，自动捕获更新方法中的更新冲突以乐观锁方式消除冲突
     * @param runnable
     * @return void
     * @author chenjc
     * @date 24/7/2024 14:06
     */
    protected void updateForSeqNoPrimaryTerm(Runnable runnable){
        try{
            runnable.run();
            //更新成功，清空线程局部变量
            updateConflictRepetitionTimeThreadLocal.remove();
        }catch (Exception exception){
            Throwable cause = exception.getCause();
            if(cause instanceof ResponseException){
                Response response = ((ResponseException) cause).getResponse();
                StatusLine statusLine = response.getStatusLine();
                //更新冲突，触发重试机制
                if(statusLine.getStatusCode() == HttpStatus.SC_CONFLICT){
                    AtomicInteger updateConflictRepetitionTime = updateConflictRepetitionTimeThreadLocal.get();
                    //递增更新次数
                    updateConflictRepetitionTime.incrementAndGet();

                    if(updateConflictRepetitionTime.get() > ElasticSearchConstKit.UPDATE_CONFLICT_REPETITION_TIME){
                        throw new EsUpdateConflictException(MessageFormat.format("更新冲突，且超过最大尝试次数，最大尝试次数={0}", ElasticSearchConstKit.UPDATE_CONFLICT_REPETITION_TIME));
                    }

                    if(updateConflictRepetitionTime.get() <= ElasticSearchConstKit.UPDATE_CONFLICT_REPETITION_TIME){
                        //在重试前等待一段时间
                        try {
                            //避免多个线程同时重新更新，对sleep方法添加锁
                            updateConflictRepetitionLock.tryLock(updateConflictRepetitionLockTimeout, TimeUnit.MINUTES);
                            {
                                Thread.sleep(ElasticSearchConstKit.UPDATE_CONFLICT_REPETITION_WAIT_TIME);
                                updateConflictRepetitionLock.unlock();
                            }

                        } catch (InterruptedException ex) {
                            throw new RuntimeException(ex);
                        }
                        log.info("更新冲突，尝试重新更新，当前次数={}，最大次数={}", updateConflictRepetitionTime, ElasticSearchConstKit.UPDATE_CONFLICT_REPETITION_TIME);

                        updateForSeqNoPrimaryTerm(runnable);
                        return;
                    }


                }
            }
            throw exception;
        }

    }



}
