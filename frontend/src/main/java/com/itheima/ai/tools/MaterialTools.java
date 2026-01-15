package com.itheima.ai.tools;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialTools {
    @Autowired
    private VectorStore vectorStore;
    @Tool(description ="获取相关资料库内容")
    public List<Document> getRandomMaterial(@ToolParam(description = "资料查询条件") String query) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .filterExpression("type == 'CAMPUSAI_MATERIALS'")
                .topK(3)
                .build();
        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        log.info("查询条件:{} 相关资料查询结果：{}", query, documents);
        return documents;
    }
}
