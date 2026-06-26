package com.deskmedia.thread;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.UpdateRequest;
import com.deskmedia.core.EsClient;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enums.EsExtractSuffixEnum;
import com.deskmedia.pojo.EsBasePojo;
import com.deskmedia.pojo.EsMeetingDatumPojo;
import com.deskmedia.utils.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.util.IOUtils;

import java.io.File;
import java.util.Arrays;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

@Slf4j
public class FileExtractThread implements Supplier<EsMeetingDatumPojo> {

    private final EsMeetingDatumPojo esMeetingDatumPojo;
    private final File file;

    private final String uploadRoot;

    public FileExtractThread(EsMeetingDatumPojo esMeetingDatumPojo, File file, String uploadRoot) {
        this.esMeetingDatumPojo = esMeetingDatumPojo;
        this.file = file;
        this.uploadRoot = uploadRoot;
    }

    @Override
    public EsMeetingDatumPojo get(){

        String fileContent = null;
        String suffix = FileUtil.getSuffix(file);
        EsExtractSuffixEnum suffixEnum = EsExtractSuffixEnum.toEnum(suffix);
        //如果文件内容能够被解析则先提取文件内容
        if(Arrays.asList(EsExtractSuffixEnum.values()).contains(suffixEnum)){

            //文件不能太大，否则内存溢出
            if(file.length() > ElasticSearchConstKit.FILE_CONTENT_EXTRACT_MAX_SIZE){
                return esMeetingDatumPojo;
            }

            //读取文件内容前，需要先设置POI相关参数，如最大文件字节等
            {
                //设置最大嵌入文件数量，默认100
                ZipSecureFile.setMaxFileCount(10000);
                //设置最大读取1024MB
                IOUtils.setByteArrayMaxOverride(ElasticSearchConstKit.FILE_CONTENT_EXTRACT_MAX_SIZE);
            }

            File duplicateFile = null;
            try{

                MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = esMeetingDatumPojo.getDatumEncryptConfig();

                //将文件复制一份
                duplicateFile = new File(file.getParent() + "/" + new StringBuffer(file.getName()).insert(file.getName().lastIndexOf("."), "-read-temp").toString());

                FileUtil.copy(file, duplicateFile, true);
                log.info("复制被读取的文件成功，源文件={}，新临时文件{}", file.getPath(), duplicateFile.getPath());

                //读取文件内容前-对文件进行解密
                if(datumEncryptConfig != null && datumEncryptConfig.isEnable()){
                    SM4Utils.decryptFile(SM4Utils.encryptMeetingDatumKey(esMeetingDatumPojo.getMeetingDatumId()).getBytes(), duplicateFile, datumEncryptConfig);
                }
                if(EsExtractSuffixEnum.pdf.equals(suffixEnum)){
                    fileContent = PdfExtractUtil.readPDF(uploadRoot, duplicateFile.getPath(), esMeetingDatumPojo.getFilePassword());
                    if(StrUtil.isNotBlank(fileContent)){
                        fileContent = CharacterUtil.removeSpaces(fileContent);
                    }
                }
                else if(EsExtractSuffixEnum.officeSuffix().contains(suffixEnum)){
                    fileContent = OfficeExtractUtil.readOffice(duplicateFile.getPath());
                }
                log.info("读取文件内容：{}", fileContent);

            }catch (Exception e){
                log.error("读取PDF文件内容失败", e);
            }finally {
                if(duplicateFile != null){
                    FileUtil.del(duplicateFile);
                    log.info("删除临时文件成功：{}", duplicateFile.getPath());
                }
            }
        }
        this.esMeetingDatumPojo.setFileContent(fileContent);
        return esMeetingDatumPojo;
    }




    /**
     * 获取文件内容完成
     * @author chenjc
     * @date 2024/1/30 15:16
     */
    public static class CompleteFuture implements BiConsumer<EsMeetingDatumPojo, Throwable> {

        private final String tenantId;

        public CompleteFuture(String tenantId) {
            this.tenantId = tenantId;
        }

        @SneakyThrows
        @Override
        public void accept(EsMeetingDatumPojo esMeetingDatumPojo, Throwable throwable) {

            if(esMeetingDatumPojo != null && StrUtil.isNotBlank(esMeetingDatumPojo.getFileContent())){

                ElasticsearchClient client = EsClient.client();
                String indexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingDatumPojo.class);

                boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();

                if(indexExists){
                    UpdateRequest.Builder<EsMeetingDatumPojo, EsMeetingDatumPojo> updateBuilder = new UpdateRequest.Builder<>();
                    updateBuilder.index(indexName);
                    updateBuilder.id(esMeetingDatumPojo.getMeetingDatumId());
                    updateBuilder.doc(esMeetingDatumPojo);
                    updateBuilder.upsert(esMeetingDatumPojo);
                    updateBuilder.scriptedUpsert(false);
                    client.update(updateBuilder.build(), EsMeetingDatumPojo.class);
                }

            }

        }

    }
}
