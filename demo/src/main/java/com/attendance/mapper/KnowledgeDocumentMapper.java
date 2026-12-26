package com.attendance.mapper;

import com.attendance.entity.KnowledgeDocument;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface KnowledgeDocumentMapper extends BaseMapper<KnowledgeDocument> {

    /**
     * 根据文件ID查询文档记录
     */
    @Select("SELECT * FROM knowledge_document WHERE file_id = #{fileId}")
    KnowledgeDocument selectByFileId(String fileId);

    /**
     * 查询某个用户上传的所有文档
     */
    @Select("SELECT * FROM knowledge_document WHERE user_id = #{userId} ORDER BY upload_time DESC")
    List<KnowledgeDocument> selectByUserId(Long userId);
}