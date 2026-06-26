package com.deskmedia.api.file;


import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ResultBean;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/test")
public class TestApi {


    class TestFile{


        private String name;

        private MultipartFile file;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public MultipartFile getFile() {
            return file;
        }

        public void setFile(MultipartFile file) {
            this.file = file;
        }
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 上传文件资料
     *
     * @Author:chenjiacheng
     * @Date:2018/10/18 10:24
     */
    @PostMapping("/uploadMeetingDatum")
    public ResultBean uploadMeetingDatum( List<TestFile> fileList) {



        return new ResultBean(1);
    }


}
