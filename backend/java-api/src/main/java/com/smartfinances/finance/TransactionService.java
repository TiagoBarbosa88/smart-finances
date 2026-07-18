package com.smartfinances.finance;

import com.smartfinances.domain.Transaction;
import com.smartfinances.domain.repository.TransactionRepository;
import com.smartfinances.finance.dto.TransactionRequest;
import com.smartfinances.finance.dto.TransactionResponse;
import com.smartfinances.security.UserPrincipal;
import com.smartfinances.security.WorkspaceAuthorizationService;
import com.smartfinances.shared.ApiException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WorkspaceAuthorizationService authorizationService;

    public TransactionService(
            TransactionRepository transactionRepository,
            WorkspaceAuthorizationService authorizationService) {
        this.transactionRepository = transactionRepository;
        this.authorizationService = authorizationService;
    }

    public List<TransactionResponse> list(UserPrincipal principal) {
        authorizationService.requirePrincipal(principal);
        List<Transaction> transactions;
        if (principal.isAdmin()) {
            transactions = transactionRepository.findByUserIdInOrderByDataDesc(
                    authorizationService.workspaceMemberIds(principal));
        } else {
            transactions = transactionRepository.findByUserIdOrderByDataDesc(principal.getId());
        }
        return transactions.stream().map(this::toResponse).toList();
    }

    public TransactionResponse get(UserPrincipal principal, Long id) {
        Transaction transaction = findOwnedOrAccessible(principal, id);
        return toResponse(transaction);
    }

    @Transactional
    public TransactionResponse create(UserPrincipal principal, TransactionRequest request) {
        authorizationService.requireCanWriteFinance(principal, principal.getId());
        Transaction transaction = new Transaction();
        transaction.setUserId(principal.getId());
        applyRequest(transaction, request, principal);
        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse createForUser(String userId, TransactionRequest request, String criadoPor) {
        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        applyRequest(transaction, request, criadoPor);
        return toResponse(transactionRepository.save(transaction));
    }

    public List<TransactionResponse> listForUserBetween(String userId, String from, String to) {
        LocalDate fromDate = LocalDate.parse(from);
        LocalDate toDate = LocalDate.parse(to);
        return transactionRepository
                .findByUserIdAndDataBetweenOrderByDataDesc(userId, fromDate, toDate)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TransactionResponse update(UserPrincipal principal, Long id, TransactionRequest request) {
        Transaction transaction = findOwnedOrAccessible(principal, id);
        authorizationService.requireCanWriteFinance(principal, transaction.getUserId());
        applyRequest(transaction, request, principal);
        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public void delete(UserPrincipal principal, Long id) {
        Transaction transaction = findOwnedOrAccessible(principal, id);
        authorizationService.requireCanWriteFinance(principal, transaction.getUserId());
        transactionRepository.delete(transaction);
    }

    private Transaction findOwnedOrAccessible(UserPrincipal principal, Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Transação não encontrada", 404));
        authorizationService.requireCanReadFinance(principal, transaction.getUserId());
        return transaction;
    }

    private void applyRequest(Transaction transaction, TransactionRequest request, UserPrincipal principal) {
        applyRequest(transaction, request, principal.getFullName());
    }

    private void applyRequest(Transaction transaction, TransactionRequest request, String defaultCriadoPor) {
        transaction.setData(request.getData() != null ? request.getData() : LocalDate.now());
        transaction.setDescricao(request.getDescricao());
        transaction.setCategoria(request.getCategoria());
        transaction.setValor(request.getValor());
        transaction.setStatus(request.getStatus());
        transaction.setCriadoPor(
                request.getCriadoPor() != null && !request.getCriadoPor().isBlank()
                        ? request.getCriadoPor()
                        : defaultCriadoPor);
    }

    private TransactionResponse toResponse(Transaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setUserId(transaction.getUserId());
        response.setData(transaction.getData());
        response.setDescricao(transaction.getDescricao());
        response.setCategoria(transaction.getCategoria());
        response.setValor(transaction.getValor());
        response.setStatus(transaction.getStatus());
        response.setCriadoPor(transaction.getCriadoPor());
        response.setCreatedAt(transaction.getCreatedAt());
        response.setUpdatedAt(transaction.getUpdatedAt());
        return response;
    }
}
