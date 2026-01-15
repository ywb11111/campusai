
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

@RequiredArgsConstructor
@Component
@Slf4j
public class NoticeTools {
    @Autowired
    private VectorStore vectorStore;

    @Tool(description = "获取所有公告")
    public List<Document> getAllNotices() {
        // 使用过滤器表达式查询所有类型为"CAMPUSAI_NOTICE"的公告
        SearchRequest searchRequest = SearchRequest.builder()
                .build();
        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        log.info("查询所有公告结果：{}", documents);
        return documents;
    }

    @Tool(description = "获取相关公告列表")
    public List<Document> getRelatedNotices(@ToolParam(description = "公告查询条件") String query) {
        // 使用过滤器表达式查询类型为"CAMPUSAI_NOTICE"且内容相关的公告
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)  // 使用查询内容进行相似性搜索
                .build();
        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        log.info("查询条件:{} 相关公告查询结果：{}", query, documents);
        return documents;
    }
}
