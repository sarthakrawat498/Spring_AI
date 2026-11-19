package com.sarthak.mcpclient.controller;

import com.sarthak.mcpclient.util.ToolUtil;
import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MCPClientController {
    private final ChatClient chatClient;
    private final List<McpSyncClient> mcpSyncClients;

    public MCPClientController(ChatClient.Builder chatClientBuilder, List<McpSyncClient> mcpSyncClients
//                               ToolCallbackProvider toolCallbackProvider
    ){
        this.chatClient= chatClientBuilder
//                .defaultTools(toolCallbackProvider)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
        this.mcpSyncClients = mcpSyncClients;
    }

    @GetMapping("/chat")
    public String chat(@RequestHeader(value = "username", required = false)String username,
                       @RequestParam("message") String message){
        ToolCallback[] toolCallbacks = ToolUtil.selectToolsFor(mcpSyncClients,"helpdesk-mcp-server",null);
        return chatClient
                .prompt()
                .user(message + "My username is " + username)
                .tools(toolCallbacks)
                .call().content();
    }
}
