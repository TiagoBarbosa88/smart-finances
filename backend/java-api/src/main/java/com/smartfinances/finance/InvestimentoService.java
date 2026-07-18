package com.smartfinances.finance;

import com.smartfinances.domain.Investimento;
import com.smartfinances.domain.repository.InvestimentoRepository;
import com.smartfinances.finance.dto.InvestimentoRequest;
import com.smartfinances.finance.dto.InvestimentoResponse;
import com.smartfinances.security.UserPrincipal;
import com.smartfinances.security.WorkspaceAuthorizationService;
import com.smartfinances.shared.ApiException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvestimentoService {

    private final InvestimentoRepository investimentoRepository;
    private final WorkspaceAuthorizationService authorizationService;

    public InvestimentoService(
            InvestimentoRepository investimentoRepository,
            WorkspaceAuthorizationService authorizationService) {
        this.investimentoRepository = investimentoRepository;
        this.authorizationService = authorizationService;
    }

    public List<InvestimentoResponse> list(UserPrincipal principal) {
        authorizationService.requirePrincipal(principal);
        authorizationService.requireCanReadFinance(principal, principal.getId());
        return investimentoRepository.findByUserIdOrderByDataDesc(principal.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    public InvestimentoResponse get(UserPrincipal principal, Long id) {
        return toResponse(findOwned(principal, id));
    }

    @Transactional
    public InvestimentoResponse create(UserPrincipal principal, InvestimentoRequest request) {
        authorizationService.requireCanWriteFinance(principal, principal.getId());
        Investimento investimento = new Investimento();
        investimento.setUserId(principal.getId());
        applyRequest(investimento, request, principal.getFullName());
        return toResponse(investimentoRepository.save(investimento));
    }

    @Transactional
    public InvestimentoResponse update(UserPrincipal principal, Long id, InvestimentoRequest request) {
        Investimento investimento = findOwned(principal, id);
        authorizationService.requireCanWriteFinance(principal, investimento.getUserId());
        applyRequest(investimento, request, principal.getFullName());
        return toResponse(investimentoRepository.save(investimento));
    }

    @Transactional
    public void delete(UserPrincipal principal, Long id) {
        Investimento investimento = findOwned(principal, id);
        authorizationService.requireCanWriteFinance(principal, investimento.getUserId());
        investimentoRepository.delete(investimento);
    }

    private Investimento findOwned(UserPrincipal principal, Long id) {
        Investimento investimento = investimentoRepository.findByIdAndUserId(id, principal.getId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Investimento não encontrado", 404));
        authorizationService.requireCanReadFinance(principal, investimento.getUserId());
        return investimento;
    }

    private void applyRequest(Investimento investimento, InvestimentoRequest request, String defaultCriadoPor) {
        investimento.setOperacao(request.getOperacao());
        investimento.setTipo(request.getTipo());
        investimento.setTicker(request.getTicker());
        investimento.setSetor(request.getSetor() != null ? request.getSetor() : "");
        investimento.setData(request.getData());
        investimento.setQuantidade(request.getQuantidade());
        investimento.setPreco(request.getPreco());
        investimento.setOutrosCustos(request.getOutrosCustos() != null ? request.getOutrosCustos() : BigDecimal.ZERO);
        investimento.setValorTotal(request.getValorTotal());
        investimento.setScore(request.getScore());
        investimento.setCriadoPor(
                request.getCriadoPor() != null && !request.getCriadoPor().isBlank()
                        ? request.getCriadoPor()
                        : defaultCriadoPor);
    }

    private InvestimentoResponse toResponse(Investimento investimento) {
        InvestimentoResponse response = new InvestimentoResponse();
        response.setId(investimento.getId());
        response.setUserId(investimento.getUserId());
        response.setOperacao(investimento.getOperacao());
        response.setTipo(investimento.getTipo());
        response.setTicker(investimento.getTicker());
        response.setSetor(investimento.getSetor());
        response.setData(investimento.getData());
        response.setQuantidade(investimento.getQuantidade());
        response.setPreco(investimento.getPreco());
        response.setOutrosCustos(investimento.getOutrosCustos());
        response.setValorTotal(investimento.getValorTotal());
        response.setScore(investimento.getScore());
        response.setCriadoPor(investimento.getCriadoPor());
        response.setCreatedAt(investimento.getCreatedAt());
        return response;
    }
}
