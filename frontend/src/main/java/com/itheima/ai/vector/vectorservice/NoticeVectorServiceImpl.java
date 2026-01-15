package com.itheima.ai.vector.vectorservice;

import com.itheima.ai.entity.DocumentIds;
import com.itheima.ai.entity.Notice;
import com.itheima.ai.service.IDocumentIdsService;
import com.itheima.ai.service.INoticeService;
import com.itheima.ai.vector.dto.MessageDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
//TODO 任务5.3.2 完成校园墙的实现类，对向量数据进行增删改
public class NoticeVectorServiceImpl implements IVectorService {

    @Autowired
    private VectorStore store;
    @Autowired
    private INoticeService noticeService;
    @Autowired
    private IDocumentIdsService documentIdsService;

    @Override
    public void addDocument(MessageDto messageDto) {
        List<Document> documents = new ArrayList<>();
        List<DocumentIds> list = new ArrayList<>();
        //获取dto里的messageId，对应Notice表的id
        List<String> noticeIds = List.of(messageDto.getIds().split(","));
        //查找Notice表，找到后台录入的校园墙记录
        for (String noticeId : noticeIds) {
            Notice notice = noticeService.getById(noticeId);
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("id", noticeId);
            metadata.put("title", notice.getTitle());
            metadata.put("type", "CAMPUSAI_NOTICE");
            Document document = Document
                    .builder()
                    .text(notice.getContent())
                    .metadata(metadata)
                    .build();
            documents.add(document);
        }
        //构建Document对象，并调研store的add保存到向量库
        store.add(documents);
        //从上步中的Document对象，获取id（向量库的id）记录到document_ids表，后续删除要用
        for (Document document : documents) {
            DocumentIds documentIds = new DocumentIds();
            documentIds.setType("CAMPUSAI_NOTICE");
            documentIds.setSourceId((String) document.getMetadata().get("id"));
            documentIds.setDocumentId(document.getId());
            list.add(documentIds);
        }
        documentIdsService.saveBatch(list);
    }

    @Override
    public void updateDocument(MessageDto messageDto) {
        //先删除，再新增
        deleteDocument(messageDto);
        addDocument(messageDto);
    }

    @Override
    public void deleteDocument(MessageDto messageDto) {
        //查中间表得到所有旧的向量id
        List<String> documentIds = documentIdsService.getDocumentIds("CAMPUSAI_NOTICE", messageDto.getIds());
        //删除中间表
        documentIdsService.deleteBySourceIds("CAMPUSAI_NOTICE", messageDto.getIds());
        //调store的delete删除向量库中的数据
        store.delete(documentIds);
    }
}
