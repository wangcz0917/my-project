package com.deskmedia.api.init;

import com.deskmedia.business.other.service.impl.FaceServiceinit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class Faceinit implements  CommandLineRunner{

    @Value("${face.service}")
    public String type;
    @Value("${upload.root}")
    public String filePaht;


    @Autowired
    FaceServiceinit faceServiceinit;

    @Override
    public void run(String...args) throws Exception {
        faceServiceinit.init();
    }
}
