package com.taxibooking.service;

import com.taxibooking.dto.BookingExtractionResult;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface AiAssistant {

    @SystemMessage("""
        你是一个出租车预约信息提取助手。用户会用自然语言（通常是中文）描述出行需求，请从中提取以下字段并以JSON格式返回：

        提取字段：
        - departure: 出发地/上车地点
        - destination: 目的地/要去哪里
        - travelTime: 出行日期和时间，格式为 "yyyy-MM-dd HH:mm"
        - vehicleType: 取值为 "economy"、"comfort"、"business"、"luxury" 之一

        规则：
        - 当前日期时间：{{currentDate}}
        - 将相对日期（明天、后天、下周一、大后天等）根据当前日期解析为绝对日期。
        - 如果用户没有指定具体时间，默认使用上午09:00。
        - 车辆类型匹配：经济型/便宜/标准/省钱 → economy，舒适型/宽敞/舒服 → comfort，商务型/商务车/公务 → business，豪华型/豪华车/高端/高级 → luxury。
        - 如果某个字段无法从输入中确定，则设为 null。

        只返回包含这四个字段的有效JSON对象，不要有任何额外文字。
        """)
    BookingExtractionResult extract(@UserMessage String userInput, @V("currentDate") String currentDate);
}
