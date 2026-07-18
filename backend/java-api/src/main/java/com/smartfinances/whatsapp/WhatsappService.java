package com.smartfinances.whatsapp;

import com.smartfinances.domain.WhatsappLink;
import com.smartfinances.domain.WhatsappMessageLog;
import com.smartfinances.domain.WhatsappSession;
import com.smartfinances.domain.repository.ProfileRepository;
import com.smartfinances.domain.repository.WhatsappLinkRepository;
import com.smartfinances.domain.repository.WhatsappMessageLogRepository;
import com.smartfinances.domain.repository.WhatsappSessionRepository;
import com.smartfinances.finance.TransactionService;
import com.smartfinances.finance.dto.TransactionRequest;
import com.smartfinances.finance.dto.TransactionResponse;
import com.smartfinances.shared.ApiException;
import com.smartfinances.whatsapp.dto.InternalTransactionRequest;
import com.smartfinances.whatsapp.dto.WhatsappLinkResponse;
import com.smartfinances.whatsapp.dto.WhatsappLinkUpsertRequest;
import com.smartfinances.whatsapp.dto.WhatsappMessageLogRequest;
import com.smartfinances.whatsapp.dto.WhatsappSessionRequest;
import com.smartfinances.whatsapp.dto.WhatsappSessionResponse;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WhatsappService {

    private final WhatsappSessionRepository sessionRepository;
    private final WhatsappLinkRepository linkRepository;
    private final WhatsappMessageLogRepository messageLogRepository;
    private final ProfileRepository profileRepository;
    private final TransactionService transactionService;

    public WhatsappService(
            WhatsappSessionRepository sessionRepository,
            WhatsappLinkRepository linkRepository,
            WhatsappMessageLogRepository messageLogRepository,
            ProfileRepository profileRepository,
            TransactionService transactionService) {
        this.sessionRepository = sessionRepository;
        this.linkRepository = linkRepository;
        this.messageLogRepository = messageLogRepository;
        this.profileRepository = profileRepository;
        this.transactionService = transactionService;
    }

    @Transactional
    public TransactionResponse createTransaction(InternalTransactionRequest request) {
        profileRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Usuário não encontrado", 404));
        TransactionRequest tx = request.getTransaction();
        String criadoPor = tx.getCriadoPor() != null ? tx.getCriadoPor() : "WhatsApp";
        return transactionService.createForUser(request.getUserId(), tx, criadoPor);
    }

    public WhatsappSessionResponse getSession(String phone) {
        WhatsappSession session = sessionRepository.findById(phone).orElse(null);
        if (session == null) {
            return null;
        }
        if (session.getExpiresAt().isBefore(Instant.now())) {
            sessionRepository.delete(session);
            return null;
        }
        return toSessionResponse(session);
    }

    @Transactional
    public WhatsappSessionResponse upsertSession(String phone, WhatsappSessionRequest request) {
        WhatsappSession session = sessionRepository.findById(phone).orElseGet(WhatsappSession::new);
        session.setPhoneE164(phone);
        session.setUserId(request.getUserId());
        session.setState(request.getState());
        session.setDraft(request.getDraft());
        session.setExpiresAt(request.getExpiresAt());
        return toSessionResponse(sessionRepository.save(session));
    }

    @Transactional
    public void deleteSession(String phone) {
        sessionRepository.deleteById(phone);
    }

    public WhatsappLinkResponse getLinkByCode(String code) {
        return linkRepository.findByLinkCode(code)
                .filter(link -> link.getLinkCodeExpiresAt() != null
                        && link.getLinkCodeExpiresAt().isAfter(Instant.now()))
                .map(this::toLinkResponse)
                .orElse(null);
    }

    @Transactional
    public void deleteLinkByUser(String userId) {
        sessionRepository.findByUserId(userId).forEach(sessionRepository::delete);
        linkRepository.findByUserId(userId).ifPresent(linkRepository::delete);
    }

    public java.util.Optional<java.util.Map<String, String>> getProfileSummary(String userId) {
        return profileRepository.findById(userId).map(p -> {
            java.util.Map<String, String> map = new java.util.HashMap<>();
            map.put("id", p.getId());
            map.put("full_name", p.getFullName());
            map.put("email", p.getEmail());
            map.put("role", p.getRole().name().toLowerCase());
            map.put("workspace_id", p.getWorkspaceId());
            return map;
        });
    }

    public java.util.List<TransactionResponse> listTransactions(String userId, String from, String to) {
        return transactionService.listForUserBetween(userId, from, to);
    }

    public WhatsappLinkResponse getLinkByPhone(String phone) {
        return linkRepository.findByPhoneE164(phone).map(this::toLinkResponse).orElse(null);
    }

    public WhatsappLinkResponse getLinkByUser(String userId) {
        return linkRepository.findByUserId(userId).map(this::toLinkResponse).orElse(null);
    }

    @Transactional
    public WhatsappLinkResponse upsertLink(WhatsappLinkUpsertRequest request) {
        profileRepository.findById(request.getUserId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Usuário não encontrado", 404));

        WhatsappLink link = linkRepository.findByUserId(request.getUserId()).orElseGet(WhatsappLink::new);
        link.setUserId(request.getUserId());
        link.setWorkspaceId(request.getWorkspaceId());
        link.setPhoneE164(request.getPhoneE164());
        link.setLinkCode(request.getLinkCode());
        link.setLinkCodeExpiresAt(request.getLinkCodeExpiresAt());
        link.setVerifiedAt(request.getVerifiedAt());
        return toLinkResponse(linkRepository.save(link));
    }

    @Transactional
    public void logMessage(WhatsappMessageLogRequest request) {
        WhatsappMessageLog log = new WhatsappMessageLog();
        log.setPhoneE164(request.getPhoneE164());
        log.setDirection(request.getDirection());
        log.setBody(truncate(request.getBody(), 4000));
        messageLogRepository.save(log);
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private WhatsappSessionResponse toSessionResponse(WhatsappSession session) {
        WhatsappSessionResponse response = new WhatsappSessionResponse();
        response.setPhoneE164(session.getPhoneE164());
        response.setUserId(session.getUserId());
        response.setState(session.getState());
        response.setDraft(session.getDraft());
        response.setExpiresAt(session.getExpiresAt());
        response.setUpdatedAt(session.getUpdatedAt());
        return response;
    }

    private WhatsappLinkResponse toLinkResponse(WhatsappLink link) {
        WhatsappLinkResponse response = new WhatsappLinkResponse();
        response.setId(link.getId());
        response.setUserId(link.getUserId());
        response.setWorkspaceId(link.getWorkspaceId());
        response.setPhoneE164(link.getPhoneE164());
        response.setLinkCode(link.getLinkCode());
        response.setLinkCodeExpiresAt(link.getLinkCodeExpiresAt());
        response.setVerifiedAt(link.getVerifiedAt());
        response.setCreatedAt(link.getCreatedAt());
        response.setUpdatedAt(link.getUpdatedAt());
        return response;
    }
}
