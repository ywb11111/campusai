package com.itheima.ai.vector.vectorservice;
import com.itheima.ai.entity.DocumentIds;
import com.itheima.ai.entity.Materials;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

//TODO: 任务7.2.2 完成pdf文档化，并写入向量库和中间表
@Slf4j
@Service
public class PdfMeterialsVectorServiceImpl extends MaterialsVectorServiceImpl {
    @Override
    public void writeToVectorStore(Materials material) {
        // 1.创建PDF的读取器 PagePdfDocumentReader
        //注意！material里获取到的是url的地址字符串，reader里的参数需要UrlResource对象
        try {
            PagePdfDocumentReader reader = new PagePdfDocumentReader(
                    new UrlResource(material.getUrl()), // 文件源
                    PdfDocumentReaderConfig.builder()
                            .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                            .withPagesPerDocument(1) // 每1页PDF作为一个Document
                            .build()
            );
            // 2.读取PDF文档，拆分为Document
            //注意！一个pdf有可能会有多个Document对象，也就是对应多条向量化数据
            List<Document> documents = reader.read();
            // 对读取到的documents进行清洗并重建为新的Document对象列表
            List<Document> cleanedDocuments = new ArrayList<>();
            for (Document document : documents) {
                // 使用 getText() 获取提取的文本并清洗：去除多余的换行和连续空白
                String originalText = document.getText();
                String cleanedContent = originalText == null ? "" : originalText
                        .replaceAll("\\n+", " ")  // 将多个换行符替换为空格
                        .replaceAll("\\s+", " ")   // 将多个空白字符合并为单个空格
                        .trim();                         // 去除首尾空白
                // 使用 builder 构建新的 Document，并复制原有的 metadata
                var builder = Document.builder().text(cleanedContent);
                document.getMetadata().forEach((k, v) -> {
                    if (v != null) {
                        builder.metadata(k, v.toString());
                    }
                });
                // 将业务相关的 metadata 覆盖/追加
                builder.metadata("id", material.getId());
                builder.metadata("title", material.getTitle());
                builder.metadata("url", material.getUrl());
                builder.metadata("type", "CAMPUSAI_MATERIALS");
                Document cleaned = builder.build();
                cleanedDocuments.add(cleaned);
            }
            //具体如何拆分，取决于文档的结构，比如高校数据就可以1页一个
            // 3.写入向量库（把清洗后的 documents 写入向量库）
            store.add(cleanedDocuments);
            // 4.写入中间表 document_ids：向量写入后，向量库通常会为每条 document 分配 id
            //    因此在 add 之后遍历 cleanedDocuments 并保存它们的 documentId
            for (Document document : cleanedDocuments) {
                documentIdsService.save(
                        new DocumentIds()
                                .setSourceId(material.getId().toString())
                                .setType("CAMPUSAI_MATERIALS")
                                .setDocumentId(document.getId())
                );
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
