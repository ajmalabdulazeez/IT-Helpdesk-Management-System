package com.example.helpdesk.service;



import com.example.helpdesk.model.Technician;
import com.example.helpdesk.model.Ticket;
import com.example.helpdesk.repository.TechnicianRepository;
import com.example.helpdesk.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

    @Service
    public class ChatService {

        @Value("${anthropic.api.key}")
        private String apiKey;

        @Value("${anthropic.model}")
        private String model;

        @Autowired
        private TicketRepository ticketRepository;

        @Autowired
        private TechnicianRepository technicianRepository;

        @Autowired
        private TicketService ticketService;

        private final RestClient client = RestClient.create("https://api.anthropic.com");

        private static final String SYSTEM =
                "You are the assistant for an IT helpdesk system. "
                        + "Use the tools to look up real data and never invent ticket details. "
                        + "Keep answers short and friendly.";

        @SuppressWarnings("unchecked")
        public String chat(List<Map<String, String>> history) {

            List<Map<String, Object>> messages = new ArrayList<>();
            for (Map<String, String> m : history) {
                messages.add(Map.of("role", m.get("role"), "content", m.get("content")));
            }

            for (int i = 0; i < 5; i++) {

                Map<String, Object> response = callApi(messages);
                List<Map<String, Object>> content =
                        (List<Map<String, Object>>) response.get("content");

                if (!"tool_use".equals(response.get("stop_reason"))) {
                    StringBuilder text = new StringBuilder();
                    for (Map<String, Object> block : content) {
                        if ("text".equals(block.get("type"))) {
                            text.append(block.get("text"));
                        }
                    }
                    return text.toString();
                }

                messages.add(Map.of("role", "assistant", "content", content));

                List<Map<String, Object>> results = new ArrayList<>();
                for (Map<String, Object> block : content) {
                    if ("tool_use".equals(block.get("type"))) {
                        String output = runTool(
                                (String) block.get("name"),
                                (Map<String, Object>) block.get("input"));

                        Map<String, Object> result = new HashMap<>();
                        result.put("type", "tool_result");
                        result.put("tool_use_id", block.get("id"));
                        result.put("content", output);
                        results.add(result);
                    }
                }
                messages.add(Map.of("role", "user", "content", results));
            }

            return "Sorry, I could not finish that request.";
        }

        @SuppressWarnings("unchecked")
        private Map<String, Object> callApi(List<Map<String, Object>> messages) {

            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("max_tokens", 1024);
            body.put("system", SYSTEM);
            body.put("tools", tools());
            body.put("messages", messages);

            return client.post()
                    .uri("/v1/messages")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("content-type", "application/json")
                    .body(body)
                    .retrieve()
                    .body(Map.class);
        }

        // ---------- Tool definitions ----------

        private List<Map<String, Object>> tools() {
            List<Map<String, Object>> list = new ArrayList<>();

            list.add(tool("get_ticket",
                    "Get the title, status and technician of one ticket by its id.",
                    Map.of("ticket_id", Map.of("type", "integer", "description", "The ticket id")),
                    List.of("ticket_id")));

            list.add(tool("count_tickets_by_status",
                    "Count tickets with a status: OPEN, IN_PROGRESS, RESOLVED or CLOSED.",
                    Map.of("status", Map.of("type", "string", "description", "Ticket status")),
                    List.of("status")));

            list.add(tool("list_available_technicians",
                    "List technicians whose availability is AVAILABLE.",
                    Map.of(),
                    List.of()));

            list.add(tool("create_ticket",
                    "Create a new ticket for an employee.",
                    Map.of(
                            "title", Map.of("type", "string", "description", "Short title"),
                            "description", Map.of("type", "string", "description", "Problem details"),
                            "user_id", Map.of("type", "integer", "description", "Employee id")),
                    List.of("title", "description", "user_id")));

            return list;
        }

        private Map<String, Object> tool(String name, String description,
                                         Map<String, Object> properties, List<String> required) {
            Map<String, Object> schema = new HashMap<>();
            schema.put("type", "object");
            schema.put("properties", properties);
            schema.put("required", required);

            Map<String, Object> t = new HashMap<>();
            t.put("name", name);
            t.put("description", description);
            t.put("input_schema", schema);
            return t;
        }

        // ---------- Tool implementations (these hit your database) ----------

        private String runTool(String name, Map<String, Object> input) {
            try {
                return switch (name) {
                    case "get_ticket" -> getTicket(input);
                    case "count_tickets_by_status" -> countByStatus(input);
                    case "list_available_technicians" -> availableTechnicians();
                    case "create_ticket" -> createTicket(input);
                    default -> "Unknown tool: " + name;
                };
            } catch (Exception e) {
                return "Tool error: " + e.getMessage();
            }
        }

        private String getTicket(Map<String, Object> input) {
            Long id = ((Number) input.get("ticket_id")).longValue();
            Ticket t = ticketRepository.findById(id).orElse(null);
            if (t == null) return "No ticket found with id " + id;
            return "Ticket " + t.getTicketId() + ": " + t.getTitle()
                    + ", status " + t.getStatus()
                    + ", technician id " + t.getTechnicianId();
        }

        private String countByStatus(Map<String, Object> input) {
            String status = String.valueOf(input.get("status")).toUpperCase();
            return status + " tickets: " + ticketRepository.countByStatus(status);
        }

        private String availableTechnicians() {
            StringBuilder sb = new StringBuilder();
            for (Technician t : technicianRepository.findAll()) {
                if ("AVAILABLE".equals(t.getAvailabilityStatus())) {
                    sb.append(t.getName()).append(" (").append(t.getSpecialization()).append("); ");
                }
            }
            return sb.length() == 0 ? "No technicians are available." : sb.toString();
        }

        private String createTicket(Map<String, Object> input) {
            Ticket t = new Ticket();
            t.setTitle(String.valueOf(input.get("title")));
            t.setDescription(String.valueOf(input.get("description")));
            t.setUserId(((Number) input.get("user_id")).longValue());
            Ticket saved = ticketService.create(t);
            return "Created ticket " + saved.getTicketId() + " with status OPEN.";
        }

}
