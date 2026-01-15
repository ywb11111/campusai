package com.itheima.ai.tools;
import com.itheima.ai.entity.po.SpringAiChatRecord;
import com.itheima.ai.service.ISpringAiChatRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@RequiredArgsConstructor
@Component
public class RecordTools {
    private final ISpringAiChatRecordService recordService;

    //TODO: 任务3.2.2：登记每个会话下用户的姓名
    public final static ConcurrentMap<String, String> USER_INFO =  new ConcurrentHashMap<>();
    @Tool(description = "用学员输入的学号更新会话id")
    //TODO 任务3.2.1：完成会话记录更新工具，SpringAI调用
    public void updateTitle(ToolContext toolContext,
        @ToolParam(required = false, description = "姓名") String name , //需要AI捕获的参数，其他更多自行添加
        @ToolParam(required = false, description = "学号") String number
        //更多参数……
    ) {
        //获取信息，toolContext里放置了chatId，可以获取到记录的id，参考CustomerServiceController里的set操作
        String chatId = toolContext.getContext().get("chatId").toString();
        SpringAiChatRecord record = recordService.getById(chatId);
        //更新数据库
        record.setUserId(number);
        record.setTitle(name);
        recordService.updateById(record);
        //完成更新标题逻辑
        USER_INFO.put(chatId,name);
//        List<SpringAiChatRecord> list = recordService.list();
//        for(SpringAiChatRecord s:list){
//            USER_INFO.put(s.getId(),s.getTitle());
//        }
    }
}
