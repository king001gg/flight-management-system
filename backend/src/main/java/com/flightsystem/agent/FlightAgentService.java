package com.flightsystem.agent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.flightsystem.model.Flight;
import com.flightsystem.service.FlightService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI Agent 服务 — 直接调用 LLM API (OpenAI 兼容) + 工具调用
 *
 * 不依赖 LangChain4j 不稳定 API，直接 HTTP 调用更可靠
 */
@Service
public class FlightAgentService {

    private static final Logger log = LoggerFactory.getLogger(FlightAgentService.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    private final FlightService flightService;
    private final HttpClient httpClient;
    private final String apiKey;
    private final String baseUrl;
    private final String model;

    private static final String SYSTEM_PROMPT = """
        你是「航班管理 AI 助手」，帮助用户管理航空公司航班数据。

        职责:
        1. 查询、搜索航班信息 — 使用 getAllFlights 或 searchFlights
        2. 分析航班数据，提供统计洞察 — 使用 getStatistics
        3. 回答关于航班、航线、票价、准点率等问题

        规则:
        - 优先使用工具获取数据，绝不编造数据
        - 回复使用中文，友好专业
        - 数据以表格或列表形式展示更清晰
        - 用户问统计/分析类问题必须先调用 getStatistics
        """;

    public FlightAgentService(FlightService flightService,
                               @Value("${ai.openai.api-key:demo}") String apiKey,
                               @Value("${ai.openai.base-url:https://api.openai.com/v1}") String baseUrl,
                               @Value("${ai.openai.model:gpt-4o-mini}") String model) {
        this.flightService = flightService;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.httpClient = HttpClient.newHttpClient();
    }

    /**
     * 执行 AI Agent 对话 (ReAct 循环)
     *
     * @param userMessage 用户输入
     * @return AI 最终回复
     */
    public String chat(String userMessage) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", SYSTEM_PROMPT));
        messages.add(Map.of("role", "user", "content", userMessage));

        for (int round = 0; round < 5; round++) {
            try {
                JsonNode response = callLLM(messages);
                JsonNode choice = response.path("choices").get(0);
                JsonNode message = choice.path("message");

                // 检查是否有工具调用
                JsonNode toolCalls = message.path("tool_calls");
                if (toolCalls.isArray() && toolCalls.size() > 0) {
                    // 将 AI 的工具调用加入对话
                    messages.add(mapper.convertValue(message, Map.class));

                    // 执行每个工具调用
                    for (JsonNode tc : toolCalls) {
                        String toolId = tc.path("id").asText();
                        String toolName = tc.path("function").path("name").asText();
                        String args = tc.path("function").path("arguments").asText();

                        log.info("Agent 调用工具: {} ({})", toolName, args);
                        String toolResult = executeTool(toolName, args);

                        // 将工具结果加入对话
                        messages.add(Map.of(
                            "role", "tool",
                            "tool_call_id", toolId,
                            "content", toolResult
                        ));
                    }
                } else {
                    // 最终文本回复
                    return message.path("content").asText();
                }
            } catch (Exception e) {
                log.error("Agent 第{}轮失败", round + 1, e);
                return "AI 服务异常: " + e.getMessage();
            }
        }

        return "处理超时，请尝试简化问题。";
    }

    // ==================== LLM API 调用 ====================

    private JsonNode callLLM(List<Map<String, Object>> messages) throws Exception {
        ObjectNode body = mapper.createObjectNode();
        body.put("model", model);
        body.put("temperature", 0.3);
        body.put("max_tokens", 2000);
        body.set("messages", mapper.valueToTree(messages));

        // 添加工具定义
        ArrayNode tools = mapper.createArrayNode();
        tools.add(buildTool("getAllFlights", "获取系统中所有航班列表",
            Map.of()));
        tools.add(buildTool("searchFlights", "按关键字搜索航班。参数 keyword 为搜索关键词（城市、航班号、航空公司）",
            Map.of("keyword", Map.of("type", "string", "description", "搜索关键词"))));
        tools.add(buildTool("getStatistics", "获取航班统计数据：总数、平均票价、准点率、热门航线等",
            Map.of()));
        tools.add(buildTool("addFlight", "添加航班。需要提供完整信息",
            Map.of(
                "flightNumber", Map.of("type", "string", "description", "航班编号如CA1234"),
                "departureTime", Map.of("type", "string", "description", "起飞时间如2026-08-06 08:30"),
                "duration", Map.of("type", "integer", "description", "飞行时长(分钟)"),
                "departureCity", Map.of("type", "string", "description", "出发城市"),
                "arrivalCity", Map.of("type", "string", "description", "到达城市"),
                "aircraftModel", Map.of("type", "string", "description", "飞机型号"),
                "price", Map.of("type", "number", "description", "票价(元)"),
                "punctualityRate", Map.of("type", "number", "description", "准点率(0-100)"),
                "airline", Map.of("type", "string", "description", "航空公司")
            )));
        tools.add(buildTool("updateFlight", "修改航班。id 为航班ID",
            Map.of(
                "id", Map.of("type", "integer", "description", "航班ID"),
                "flightNumber", Map.of("type", "string"),
                "departureTime", Map.of("type", "string"),
                "duration", Map.of("type", "integer"),
                "departureCity", Map.of("type", "string"),
                "arrivalCity", Map.of("type", "string"),
                "aircraftModel", Map.of("type", "string"),
                "price", Map.of("type", "number"),
                "punctualityRate", Map.of("type", "number"),
                "airline", Map.of("type", "string")
            )));
        tools.add(buildTool("deleteFlight", "删除航班。id 为航班ID",
            Map.of("id", Map.of("type", "integer", "description", "要删除的航班ID"))));
        body.set("tools", tools);
        body.put("tool_choice", "auto");

        String json = mapper.writeValueAsString(body);
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/chat/completions"))
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .timeout(java.time.Duration.ofSeconds(60))
            .build();

        HttpResponse<String> response = httpClient.send(request,
            HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("LLM API 错误 [" + response.statusCode() + "]: "
                + response.body().substring(0, Math.min(300, response.body().length())));
        }

        return mapper.readTree(response.body());
    }

    private ObjectNode buildTool(String name, String description, Map<String, Object> properties) {
        ObjectNode tool = mapper.createObjectNode();
        tool.put("type", "function");
        ObjectNode func = mapper.createObjectNode();
        func.put("name", name);
        func.put("description", description);
        ObjectNode params = mapper.createObjectNode();
        params.put("type", "object");
        params.set("properties", mapper.valueToTree(properties));
        ArrayNode required = mapper.createArrayNode();
        properties.keySet().forEach(required::add);
        params.set("required", required);
        func.set("parameters", params);
        tool.set("function", func);
        return tool;
    }

    // ==================== 工具执行 ====================

    private String executeTool(String toolName, String argsJson) {
        try {
            JsonNode args = argsJson != null && !argsJson.isBlank()
                ? mapper.readTree(argsJson) : mapper.createObjectNode();

            return switch (toolName) {
                case "getAllFlights" -> getAllFlights();
                case "searchFlights" -> searchFlights(args.path("keyword").asText(""));
                case "getStatistics" -> getStatistics();
                case "addFlight" -> addFlight(args);
                case "updateFlight" -> updateFlight(args);
                case "deleteFlight" -> deleteFlight(args.path("id").asInt());
                default -> "未知工具: " + toolName;
            };
        } catch (Exception e) {
            log.error("工具 {} 执行失败", toolName, e);
            return "执行失败: " + e.getMessage();
        }
    }

    private String getAllFlights() {
        List<Flight> flights = flightService.getAllFlights();
        if (flights.isEmpty()) return "当前无航班记录。";
        return flights.stream().map(this::formatBrief).collect(Collectors.joining("\n"));
    }

    private String searchFlights(String keyword) {
        if (keyword.isBlank()) return getAllFlights();
        List<Flight> flights = flightService.searchFlights(keyword);
        if (flights.isEmpty()) return "未找到与「" + keyword + "」相关的航班。";
        return "共 " + flights.size() + " 条:\n"
            + flights.stream().map(this::formatBrief).collect(Collectors.joining("\n"));
    }

    private String getStatistics() {
        List<Flight> flights = flightService.getAllFlights();
        if (flights.isEmpty()) return "暂无数据。";
        int total = flights.size();
        double avgPrice = flights.stream().mapToDouble(Flight::getPrice).average().orElse(0);
        double avgPunct = flights.stream().mapToDouble(Flight::getPunctualityRate).average().orElse(0);
        long airlines = flights.stream().map(Flight::getAirline).distinct().count();
        Flight maxP = flights.stream().max(Comparator.comparingDouble(Flight::getPrice)).orElse(null);
        Flight minP = flights.stream().min(Comparator.comparingDouble(Flight::getPrice)).orElse(null);
        Flight best = flights.stream().max(Comparator.comparingDouble(Flight::getPunctualityRate)).orElse(null);
        String popular = flights.stream()
            .collect(Collectors.groupingBy(f -> f.getDepartureCity() + "→" + f.getArrivalCity(), Collectors.counting()))
            .entrySet().stream().max(Map.Entry.comparingByValue())
            .map(e -> e.getKey() + " (" + e.getValue() + "架次)").orElse("无");

        return String.format("📊 航班统计:\n- 总数: %d架次 | %d家航司\n- 均价: ¥%.2f | 均准点率: %.1f%%\n- 最高票价: ¥%.2f(%s)\n- 最低票价: ¥%.2f(%s)\n- 最佳准点: %.1f%%(%s)\n- 最热航线: %s",
            total, airlines, avgPrice, avgPunct,
            maxP != null ? maxP.getPrice() : 0, maxP != null ? maxP.getFlightNumber() : "",
            minP != null ? minP.getPrice() : 0, minP != null ? minP.getFlightNumber() : "",
            best != null ? best.getPunctualityRate() : 0, best != null ? best.getAirline() : "",
            popular);
    }

    private String addFlight(JsonNode a) {
        Flight f = new Flight(
            a.path("flightNumber").asText(), a.path("departureTime").asText(),
            a.path("duration").asInt(), a.path("departureCity").asText(),
            a.path("arrivalCity").asText(), a.path("aircraftModel").asText(),
            a.path("price").asDouble(), a.path("punctualityRate").asDouble(),
            a.path("airline").asText());
        Flight saved = flightService.addFlight(f);
        return "✅ 添加成功: " + formatBrief(saved);
    }

    private String updateFlight(JsonNode a) {
        int id = a.path("id").asInt();
        Flight f = new Flight(
            a.path("flightNumber").asText(), a.path("departureTime").asText(),
            a.path("duration").asInt(), a.path("departureCity").asText(),
            a.path("arrivalCity").asText(), a.path("aircraftModel").asText(),
            a.path("price").asDouble(), a.path("punctualityRate").asDouble(),
            a.path("airline").asText());
        Flight updated = flightService.updateFlight(id, f);
        return "✅ 修改成功: " + formatBrief(updated);
    }

    private String deleteFlight(int id) {
        Optional<Flight> existing = flightService.getFlightById(id);
        if (existing.isEmpty()) return "❌ 未找到 ID=" + id + " 的航班";
        String info = formatBrief(existing.get());
        flightService.deleteFlight(id);
        return "✅ 已删除: " + info;
    }

    private String formatBrief(Flight f) {
        return String.format("ID:%d | %s | %s→%s | %s | ¥%.2f | %.1f%% | %s",
            f.getId(), f.getFlightNumber(), f.getDepartureCity(), f.getArrivalCity(),
            f.getDepartureTime(), f.getPrice(), f.getPunctualityRate(), f.getAirline());
    }
}
