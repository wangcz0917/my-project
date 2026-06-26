package com.deskmedia.business.node.service.impl;

import cn.hutool.core.io.FileUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.node.entity.PublicNode;
import com.deskmedia.business.node.mapper.PublicNodeMapper;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.ResourceFileUtils;
import com.deskmedia.utils.ResourceFileUtils;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @ClassName PublicNodeServiceImpl
 * @description:
 * @author:huangjh
 * @date:2019/4/13 16:57
 */
@Slf4j
@Service
public class PublicNodeServiceImpl extends BaseServiceImpl<PublicNodeMapper, PublicNode> implements PublicNodeService {
    @Value("${upload.root}")
    private String filePath;
    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    @Autowired
    private PublicNodeMapper publicNodeMapper;

    @Override
    public IPage<PublicNode> selectList(String search, Integer sysPage, Integer sysRows) {
//        Example example = new Example(PublicNode.class);
//        example.and().andEqualTo("deleted", SysConst.NO_IS_DEL);
//        if (StringUtils.isNotBlank(search)) {
//            example.and().andLike("nodeName", "%" + search + "%");
//        }
        LambdaQueryWrapperX<PublicNode> wrapper = new LambdaQueryWrapperX<>();
        if (StringUtils.isNotBlank(search)) {
            wrapper.like(PublicNode::getNodeName, "%" + search + "%");
        }
        IPage<PublicNode> page = new Page<>(sysPage, sysRows);

        return publicNodeMapper.selectPage(page, wrapper);
    }

    @Override
    public ResultBean addPublicNode(PublicNode publicNode) {
        String resPath = thumbnailsImg(publicNode);
        if (StringUtils.isBlank(resPath)) {
            throw new OtherException("请上传图标");
        }
        publicNode.setPkid(null);
        publicNode.setSmallImg(resPath);
        Integer sort = this.selectNextMaxSort();
        publicNode.setSort(sort);
        boolean res = super.save(publicNode);
        if (res) {
            return new ResultBean();
        } else {
            throw new OtherException("添加失败");
        }
    }

    private String thumbnailsImg(PublicNode publicNode) {
        String smallPath = "";
        try {
            String imgPath = publicNode.getImg();
            if (minioEnabled) {
                fileUtils.downMinioFile(filePath + imgPath);
            }
            File file = new File(filePath + imgPath);

            if (!file.exists()) {
                return "";
            }
            String imgNameSmall = file.getName().substring(0, file.getName().lastIndexOf('.')) + "_small";
            smallPath = imgPath.substring(0, imgPath.lastIndexOf('/')) + "/" + imgNameSmall + imgPath.substring(imgPath.lastIndexOf('.'));
            Thumbnails.of(file.getPath()).size(50, 50).toFile(filePath + smallPath);
            if (minioEnabled) {
                fileUtils.saveFile(new FileInputStream(filePath + smallPath), filePath + smallPath);
            }
            return smallPath;
        } catch (Exception err) {
            return "";
        } finally {
            if (minioEnabled) {
                try {
                    File newFile = FileUtil.newFile(filePath + publicNode.getImg());
                    File file = FileUtil.newFile(filePath + smallPath);
                    if (newFile.isFile() && newFile.exists()) {
                        newFile.delete();
                    }
                    if (file.isFile() && file.exists()) {
                        file.delete();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public ResultBean updatePublicNode(PublicNode publicNode) {
        PublicNode publicNodeEntity = publicNodeMapper.selectById(publicNode.getPkid());
        if (!publicNode.getImg().equals(publicNodeEntity.getImg())) {
            String resPath = thumbnailsImg(publicNode);
            if (StringUtils.isBlank(resPath)) {
                throw new OtherException("文件路径有误");
            }
            publicNode.setSmallImg(resPath);
        }
        int res = publicNodeMapper.updateById(publicNode);
        if (res > 0) {
            return new ResultBean();
        } else {
            throw new OtherException("修改失败");
        }
    }

    @Override
    public ResultBean dels(String ids) {
        String[] idsArr = ids.split(",");
        if (idsArr.length == 0) {
            throw new OtherException("请选择要删除的设备");
        }
        for (String id : idsArr) {
            publicNodeMapper.deleteById(id);
        }
        return new ResultBean();
    }

    @Override
    public List<PublicNode> selectListByCode(Integer code) {
        List<PublicNode> newList = new LinkedList<>();
        /*// 判断参数是否为空
        if (code == null){
            // 为空则返回空的对象
            return newList;
        }

        PublicNode publicNode = new PublicNode();
        publicNode.setDeleted(false);
        List<PublicNode> list = super.queryListByWhere(publicNode);
        list.forEach(item->{
            if((code&(1<<item.getPkid()))>0 ){
                newList.add(item);
            }
        });*/
        return newList;
    }

    @Override
    public List<PublicNode> getAll() {
//        Example example = new Example(PublicNode.class);
//        example.setOrderByClause("sort asc");
//        example.and().andEqualTo("deleted", SysConst.NO_IS_DEL);
        return publicNodeMapper.selectList(new LambdaQueryWrapperX<PublicNode>()
                .orderByAsc(PublicNode::getSort));
    }

    @Override
    public List<PublicNode> queryNodeListByBoarmroomId(String roomId) {
        return publicNodeMapper.queryNodeListByBoarmroomId(roomId);
    }

    @Override
    public List<PublicNode> findListByParam(Map<String, Object> param) {
        return publicNodeMapper.findListByParam(param);
    }


    @Override
    public void initDefaultPublicNodeData(String uploadRoot) {

        String smallFileSuffix = "small";

        long publicNodeCount = super.count();
        if(publicNodeCount == 0){
            log.info("初始化基础数据，会议室基础设备，开始");

            String roomDeviceIconSaveFolder = uploadRoot + FilePathEnum.basic_device_icon_path.getValue();
            List<String> roomDeviceIconFolderList = ResourceFileUtils.copyFilesFromDir("basic/BasicDeviceIcon", new File(roomDeviceIconSaveFolder), false);

            List<PublicNode> publicNodeList = IntStream.range(0, roomDeviceIconFolderList.size()).parallel().filter(fileIndex -> !roomDeviceIconFolderList.get(fileIndex).contains(smallFileSuffix)).mapToObj(fileIndex -> {
                String fileNameWithSuffix = roomDeviceIconFolderList.get(fileIndex);
                String fileName = fileNameWithSuffix.substring(0, fileNameWithSuffix.lastIndexOf("."));

                PublicNode publicNode = new PublicNode();
                publicNode.setNodeName(fileName);
                publicNode.setImg(FilePathEnum.basic_device_icon_path.getValue().concat("/").concat(fileNameWithSuffix));
                publicNode.setSmallImg(FilePathEnum.file_format_ico_path.getValue().concat("/").concat(fileName + "_" + smallFileSuffix + ".png"));
                publicNode.setSort(fileIndex);
                return publicNode;
            }).collect(Collectors.toList());

            super.saveBatch(publicNodeList);

            log.info("初始化基础数据，会议室基础设备，完成");
        }
    }
}
