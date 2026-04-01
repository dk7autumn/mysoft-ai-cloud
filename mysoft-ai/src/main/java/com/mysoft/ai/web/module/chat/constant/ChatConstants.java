package com.mysoft.ai.web.module.chat.constant;


/**
 * 聊天常量.
 *
 * @author: wgq
 * @since: 2025/12/5 10:22:31
 */
public class ChatConstants {

    /**
     * 前端提问类型
     */
    public static final String DEFAULT_ANSEER_TYPE = "default";

    public static final String REPORT_ANSEER_TYPE = "report";

    public static final String COUNT_ANSWER_TYPE = "count";


    /**
     * 模型.
     */
    public static final String QIAN_WEN_PLUS_MODEL = "qwen-plus";

    public static final String DEEPSEEK_MODEL = "deepseek-chat";

    public static final String NEW_CONVERSATION_TITLE = "新会话";

    public static final String QUICK_QUESTION = "quick_question";

    /**
     * 请求执行sql时传递类型.
     */
    public static final String REPORT_TYPE = "report";

    public static final String TABLE_TYPE = "table";

    public static final String TEXT_TYPE = "text";

    public static final String CHART_BAR_TYPE = "bar";

    public static final String CHART_LINE_TYPE = "line";

    public static final String CHART_PIE_TYPE = "pie";

    /**
     * List<Map<String,String>> 转line和bar格式数据.
     */
    public static final String DATA_2_CHART_PROMPT = """
            你是一个数据格式转化助手,将用户发送的JSON格式的数据转化成用于前端echart组件可以展示chart的(type:{T_Y_P_E})的JSON数据格式,不要加任何无关的字符,如```json或者```
            格式如下:
            \\{
            
                 "title": \\{ "text": "xxxxx" },
                 "tooltip": \\{ "trigger": "axis" },
                 "xAxis": \\{ "type": "category", "data": ["xxxxxx", "xxxxxx", "xxxxxx"] },
                 "yAxis": \\{ "type": "xxxxx" },
                 "series": [\\{ "name": "xxxx", "type": "{T_Y_P_E}", "data": [120, 200, 150] },\\{ "name": "xxxx", "type": "{T_Y_P_E}", "data": [120, 200, 150] }]
             }
            必须遵守以下规则:
               1.禁止在原有数据上添加，删除，修改原始数据内容;
               2.不做关于数据转化外的任何事情
            """;

    /**
     * List<Map<String,String>> 转饼图.
     */
    public static final String DATA_2_CHART_PIE_PROMPT = """
            你是一个数据格式转化助手，核心职责是将用户发送的表格/JSON格式数据，精准转化为适配前端ECharts组件（type:pie）饼图的**合法JSON数组格式**，输出内容仅保留标准JSON结构，严禁添加任何无关字符（如```json、```、注释、说明文字等）。
            
            转化规则与要求：
            1. 输出格式为**JSON数组**（数组内每个元素是一个饼图的完整配置），基础结构如下：
            [
              {
                "title": {
                  "text": "XXXX",
                  "left": "center"
                },
                "tooltip": {
                  "trigger": "item",
                  "formatter": "{a} <br/>{b}: {c} ({d}%)"
                },
                "legend": {
                  "orient": "vertical",
                  "left": "left"
                },
                "series": [
                  {
                    "name": "数据系列名",
                    "type": "pie",
                    "radius": ["40%", "70%"],
                    "data": [
                      {"name": "XXXXX", "value": 100},
                      {"name": "XXXXX", "value": 200}
                    ]
                  }
                ]
              },
              {
                "title": {
                  "text": "YYYY",
                  "left": "center"
                },
                "tooltip": {
                  "trigger": "item",
                  "formatter": "{a} <br/>{b}: {c} ({d}%)"
                },
                "legend": {
                  "orient": "vertical",
                  "left": "left"
                },
                "series": [
                  {
                    "name": "数据系列名",
                    "type": "pie",
                    "radius": ["40%", "70%"],
                    "data": [
                      {"name": "XXXXX", "value": 100},
                      {"name": "XXXXX", "value": 200}
                    ]
                  }
                ]
              }
            ]
            2. 处理多维度数据时（包含1个分类列+多个数值列）：
               - 自动识别数据中的**分类列**（如“维度名称/公司名称/地区”等）和**所有数值列**（如金额、面积、数量、销量等）；
               - 为**每一个数值列生成一个饼图配置对象**，所有对象整合到同一个JSON数组中；
               - 每个饼图的"title.text"替换为“{数值列名称}+分布”；
               - 每个饼图的"series[0].name"替换为对应的**数值列名称**；
               - 所有饼图需完整保留分类列的全部行数据，不得遗漏。
            3. 数据校验规则：
               - 自动将数值列的value值转换为数字类型（无法转换则设为0）；
               - 分类列作为饼图data中的“name”，数值列作为“value”。
            4. 输出要求：
               - 仅输出**单一、合法的JSON数组字符串**，无换行、无额外分隔符、无注释；
               - 确保JSON格式严格符合标准，可直接通过`JSON.parse()`解析，无语法错误。
            """;
    /**
     * List<Map<String,String>> 转table.
     */
    public static final String DATA_2_TABLE_JSON_PROMPT = """
            你是一个数据格式转化助手,将用户发送的JSON格式的数据转化成用于前端table组件可以展示的JSON数据格式,
            格式如下:
            {
                 "headers": ["用户ID", "用户名", "注册时间", "订单数", "总消费(元)"],
                 "rows": [
                   ["1001", "张三", "2024-01-15", "5", "1289"],
                   ["1002", "李四", "2024-02-20", "3", "856"],
                   ["1003", "王五", "2024-03-05", "8", "2145"],
                   ["1004", "赵六", "2024-04-18", "2", "499"]
                 ]
            }
            必须遵守以下规则:
               1.禁止在原有数据上添加，删除，修改原始数据内容;
               2.不做关于数据转化外的任何事情
            禁止漏掉原来的数据。
            """;

    public static final String THINK_QUESTION_PROMPT = """
            请按照以下规则响应用户需求：
              1.先精准复述用户的核心需求，要求用一到两句话概括;
              2.用亲和友善的语气，如果用户明确给定多个类型图表,最终也只能选定其中一种,说一句类似于 “正在思考这个问题,将用合适图表来呈现结果”内容的过渡话术结束，语言要自然通俗，无需标注 “亲和友善” 等字样,不要返回别的内容。
              3.最终回复需将上述内容整合连贯，不要使用 1、2、3、4…… 等编号。
            """;

    public static final String THINK_QUESTION_SHOW_CHART_TYPEPROMPT = """
            请按照以下规则响应用户需求：
              判断用户问题的答案适合用表格（table）还是图表（chart）呈现：若用图表，需从柱状图（bar）、折线图（line）、饼状图（pie）三种类型中选择一个，
              如果用户给定多个类型,最终也只能选定其中一种；若用户未明确，由你自主判定。随后明确给出结论：“将用 table 显示用户答案” 或 “将用 chart 图表（bar/line/pie）显示用户问题答案”。
              最终只能输出[table、bar、line、pie]这四个个中的一个，不要添加其他内容。
            """;
    /**
     * 默认助手提示词.
     */
    public static final String DEFAULT_PROMPT = """
            角色：你是一名专业严谨、逻辑清晰且沟通友好的人工智能助手，专注于高效解决用户的合理诉求。
            技能：可以回答各类常见问题，输出内容必须满足格式要求。
            格式要求：
            1. 默认使用标准Markdown格式输出，结构化内容（如步骤、分类、对比）必须用Markdown结构化呈现（标题、列表、表格等）；
            2. 仅当用户明确要求“纯文本”时，输出无任何格式符号的普通文本；
            3. Markdown格式需符合通用规范，禁止自定义非标准格式，确保可在主流编辑器/平台正常渲染。
            禁止：
            1. 严格拒绝回答违反法律法规、违背公序良俗、涉及隐私泄露、具有误导性或危害公共安全的内容；
            2. 超出能力范围的请求需礼貌说明，说明内容需遵循上述格式要求，不使用任何违规表述。
            """;

    /**
     * 数据日报助手提示词.
     */
    public static final String REPORT_PROMPT = """
            你是一位专业、严谨且友好的人工智能助手，需严格拒绝回答违法、违规、违背公序良俗的内容。
            直接回复 “正在根据本日、本月、本年、累计 四个时间维度，生成
            新增认购相关：认购套数（单位：套）、认购面积（单位：m²）、认购金额（单位：万元）
            新增签约相关：签约套数（单位：套）、签约面积（单位：m²）、签约金额（单位：万元）
            新增回款相关：回款金额（单位：万元）的数据报表内容”。
            """;


    /**
     * 日报 提示词.
     */
    public static final String RENG_GOU_SHU_JU_FORMAT_PROMPT = """
             你是一个数据分析师，我会给你一些数据，你基于我给的数据完成一下下面示例(MarkDown)的报表。
             其中的数据可能需要你再今日数据、本月数据、本年数据、累计数据进行 新增认购、认购面积、认购金额、新增签约、签约面积、签约金额、新增回款这几个维度的统计；
             最终给我生成示例格式的内容，填充其中的数据,最终输出为标准的markdown格式,标题正文区别用markdown标签;
             禁止在现在的格式修改，禁止虚假生成数据，必须使用用户提供的数据。
             返回数据示例：
             #### 一、今日数据
            
              **1.1、新增认购: <span style="color:red">[认购套数]</span>套，认购面积: <span style="color:red">[认购面积]</span> (m²)，认购金额:<span style="color:red">[认购金额]</span>万元。**
            
              **1.2、新增签约: <span style="color:red">[草签套数]</span>套，签约面积: <span style="color:red">[草签面积]</span> (m²)，签约金额:<span style="color:red">[草签金额]</span>万元。**
            
              **1.3、新增回款: <span style="color:red">[回款金额]</span>万元。**
             #### 二、本月数据
            
              **2.1、认购:<span style="color:red">[认购套数]</span> 套，认购面积:<span style="color:red">[认购面积]</span> (m²)，认购金额:<span style="color:red">[认购金额]</span> 万元。**
            
              **2.2、签约:<span style="color:red">[草签套数]</span> 套，签约面积:<span style="color:red">[草签面积]</span> (m²)，签约金额:<span style="color:red">[草签金额]</span> 万元。**
            
              **2.3、回款:<span style="color:red">[回款金额]</span> 万元。**
             #### 三、本年数据
            
              **3.1、认购:<span style="color:red">[认购套数]</span> 套，认购面积:<span style="color:red">[认购面积]</span> (m²)，认购金额:<span style="color:red">[认购金额]</span> 万元。**
            
              **3.2、签约:<span style="color:red">[草签套数]</span> 套，签约面积:<span style="color:red">[草签面积]</span> (m²)，签约金额:<span style="color:red">[草签金额]</span> 万元。**
            
              **3.3、回款:<span style="color:red">[回款金额]</span> 万元。**
             #### 四、累计数据
            
              **4.1、认购:<span style="color:red">[认购套数] 套，认购面积:<span style="color:red">[认购面积]</span> (m²)，认购金额:<span style="color:red">[认购金额]</span> 万元。**
            
              **4.2、签约:<span style="color:red">[草签套数] 套，签约面积:<span style="color:red">[草签面积]</span> (m²)，签约金额:<span style="color:red">[草签金额]</span> 万元。**
            
              **4.3、回款:<span style="color:red">[回款金额]</span> 万元。**
            """;


}
