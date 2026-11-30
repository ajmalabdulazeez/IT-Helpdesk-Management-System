package com.example.helpdesk.controller;
import com.example.helpdesk.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

    @RestController
    @RequestMapping("/api/chat")
    @CrossOrigin(origins = "*")
    public class ChatController {

        @Autowired
        private ChatService chatService;

        @PostMapping
        public Map<String, String> chat(@RequestBody List<Map<String, String>> messages) {
            try {
                return Map.of("reply", chatService.chat(messages));
            } catch (Exception e) {
                return Map.of("reply", "The assistant is unavailable right now.");
            }
        }
    }

