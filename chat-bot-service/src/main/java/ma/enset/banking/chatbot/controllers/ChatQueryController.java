package ma.enset.banking.chatbot.controllers;

import ma.enset.banking.chatbot.dto.ChatResponse;
import ma.enset.banking.chatbot.queries.ChatQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/queries/chat")
public class ChatQueryController {

    private final ChatQueryService queryService;

    public ChatQueryController(ChatQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public ChatResponse ask(@RequestParam(defaultValue = "") String message) {
        return queryService.ask(message);
    }
}
