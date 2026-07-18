package com.smartfinances.whatsapp;

import com.smartfinances.finance.dto.TransactionResponse;
import com.smartfinances.whatsapp.dto.InternalTransactionRequest;
import com.smartfinances.whatsapp.dto.WhatsappLinkResponse;
import com.smartfinances.whatsapp.dto.WhatsappLinkUpsertRequest;
import com.smartfinances.whatsapp.dto.WhatsappMessageLogRequest;
import com.smartfinances.whatsapp.dto.WhatsappSessionRequest;
import com.smartfinances.whatsapp.dto.WhatsappSessionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/internal/whatsapp")
public class InternalWhatsappController {

    private final WhatsappService whatsappService;

    public InternalWhatsappController(WhatsappService whatsappService) {
        this.whatsappService = whatsappService;
    }

    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@Valid @RequestBody InternalTransactionRequest request) {
        return whatsappService.createTransaction(request);
    }

    @GetMapping("/sessions/{phone}")
    public ResponseEntity<WhatsappSessionResponse> getSession(@PathVariable String phone) {
        WhatsappSessionResponse session = whatsappService.getSession(phone);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(session);
    }

    @PutMapping("/sessions/{phone}")
    public WhatsappSessionResponse upsertSession(
            @PathVariable String phone,
            @Valid @RequestBody WhatsappSessionRequest request) {
        return whatsappService.upsertSession(phone, request);
    }

    @DeleteMapping("/sessions/{phone}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSession(@PathVariable String phone) {
        whatsappService.deleteSession(phone);
    }

    @GetMapping("/links")
    public ResponseEntity<WhatsappLinkResponse> getLink(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String code) {
        WhatsappLinkResponse link = null;
        if (code != null && !code.isBlank()) {
            link = whatsappService.getLinkByCode(code);
        } else if (phone != null && !phone.isBlank()) {
            link = whatsappService.getLinkByPhone(phone);
        } else if (userId != null && !userId.isBlank()) {
            link = whatsappService.getLinkByUser(userId);
        }
        if (link == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(link);
    }

    @DeleteMapping("/links")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLink(@RequestParam String userId) {
        whatsappService.deleteLinkByUser(userId);
    }

    @GetMapping("/profiles/{userId}")
    public ResponseEntity<java.util.Map<String, String>> getProfile(@PathVariable String userId) {
        return whatsappService.getProfileSummary(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/transactions")
    public java.util.List<TransactionResponse> listTransactions(
            @RequestParam String userId,
            @RequestParam String from,
            @RequestParam String to) {
        return whatsappService.listTransactions(userId, from, to);
    }

    @PutMapping("/links")
    public WhatsappLinkResponse upsertLink(@Valid @RequestBody WhatsappLinkUpsertRequest request) {
        return whatsappService.upsertLink(request);
    }

    @PostMapping("/message-log")
    @ResponseStatus(HttpStatus.CREATED)
    public void logMessage(@Valid @RequestBody WhatsappMessageLogRequest request) {
        whatsappService.logMessage(request);
    }
}
