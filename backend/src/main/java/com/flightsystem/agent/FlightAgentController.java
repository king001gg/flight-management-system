package com.flightsystem.agent;

import com.flightsystem.common.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/agent")
public class FlightAgentController {

    private static final Logger log = LoggerFactory.getLogger(FlightAgentController.class);
    private final FlightAgentService agentService;
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public FlightAgentController(FlightAgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/chat")
    public ApiResponse<Map<String, String>> chat(@RequestBody Map<String, String> body) {
        String message = body.getOrDefault("message", "");
        if (message.isBlank()) {
            return ApiResponse.fail(400, "请输入问题");
        }
        String reply = agentService.chat(message);
        return ApiResponse.ok(Map.of("reply", reply));
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestBody Map<String, String> body) {
        String message = body.getOrDefault("message", "");
        SseEmitter emitter = new SseEmitter(120_000L);

        if (message.isBlank()) {
            sendEvent(emitter, "error", "请输入问题");
            emitter.complete();
            return emitter;
        }

        executor.execute(() -> {
            try {
                sendEvent(emitter, "start", "思考中...");
                String reply = agentService.chat(message);

                for (int i = 0; i < reply.length(); i += 3) {
                    sendEvent(emitter, "token",
                            reply.substring(i, Math.min(i + 3, reply.length())));
                    Thread.sleep(15);
                }
                sendEvent(emitter, "done", "complete");
                emitter.complete();
            } catch (Exception e) {
                log.error("Stream error", e);
                sendEvent(emitter, "error", e.getMessage());
                emitter.complete();
            }
        });

        return emitter;
    }

    @GetMapping("/tools")
    public ApiResponse<Map<String, Object>> getTools() {
        return ApiResponse.ok(Map.of(
            "tools", new String[]{
                "getAllFlights — 获取所有航班", "searchFlights — 搜索航班",
                "getStatistics — 统计数据", "addFlight — 添加航班",
                "updateFlight — 修改航班", "deleteFlight — 删除航班"
            },
            "examples", new String[]{
                "查找从北京出发的航班", "分析当前航班数据",
                "哪家航空公司准点率最高？", "最热门的航线是哪些？"
            }
        ));
    }

    private void sendEvent(SseEmitter emitter, String name, String data) {
        try {
            emitter.send(SseEmitter.event().name(name).data(data));
        } catch (IOException e) {
            log.debug("SSE send failed (client disconnected): {}", e.getMessage());
        }
    }
}
