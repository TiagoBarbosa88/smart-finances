package com.smartfinances.finance;

import com.smartfinances.domain.Ativo;
import com.smartfinances.domain.repository.AtivoRepository;
import com.smartfinances.finance.dto.AtivoRequest;
import com.smartfinances.finance.dto.AtivoResponse;
import com.smartfinances.security.UserPrincipal;
import com.smartfinances.security.WorkspaceAuthorizationService;
import com.smartfinances.shared.ApiException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtivoService {

    private final AtivoRepository ativoRepository;
    private final WorkspaceAuthorizationService authorizationService;

    public AtivoService(AtivoRepository ativoRepository, WorkspaceAuthorizationService authorizationService) {
        this.ativoRepository = ativoRepository;
        this.authorizationService = authorizationService;
    }

    public List<AtivoResponse> list(UserPrincipal principal) {
        authorizationService.requirePrincipal(principal);
        authorizationService.requireCanReadFinance(principal, principal.getId());
        return ativoRepository.findByUserId(principal.getId()).stream().map(this::toResponse).toList();
    }

    public AtivoResponse get(UserPrincipal principal, Long id) {
        Ativo ativo = findOwned(principal, id);
        return toResponse(ativo);
    }

    @Transactional
    public AtivoResponse create(UserPrincipal principal, AtivoRequest request) {
        authorizationService.requireCanWriteFinance(principal, principal.getId());
        ativoRepository.findByUserIdAndTicker(principal.getId(), request.getTicker()).ifPresent(existing -> {
            throw new ApiException("CONFLICT", "Ticker já cadastrado", 409);
        });
        Ativo ativo = new Ativo();
        ativo.setUserId(principal.getId());
        applyRequest(ativo, request);
        return toResponse(ativoRepository.save(ativo));
    }

    @Transactional
    public AtivoResponse update(UserPrincipal principal, Long id, AtivoRequest request) {
        Ativo ativo = findOwned(principal, id);
        authorizationService.requireCanWriteFinance(principal, ativo.getUserId());
        applyRequest(ativo, request);
        return toResponse(ativoRepository.save(ativo));
    }

    @Transactional
    public void delete(UserPrincipal principal, Long id) {
        Ativo ativo = findOwned(principal, id);
        authorizationService.requireCanWriteFinance(principal, ativo.getUserId());
        ativoRepository.delete(ativo);
    }

    private Ativo findOwned(UserPrincipal principal, Long id) {
        Ativo ativo = ativoRepository.findByIdAndUserId(id, principal.getId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Ativo não encontrado", 404));
        authorizationService.requireCanReadFinance(principal, ativo.getUserId());
        return ativo;
    }

    private void applyRequest(Ativo ativo, AtivoRequest request) {
        ativo.setTicker(request.getTicker());
        ativo.setTipo(request.getTipo());
        ativo.setSetor(request.getSetor() != null ? request.getSetor() : "");
        ativo.setQtd(request.getQtd());
        ativo.setPrecoMedio(request.getPrecoMedio());
        ativo.setPrecoAtual(request.getPrecoAtual());
        ativo.setRentabilidadePct(request.getRentabilidadePct());
        ativo.setScore(request.getScore());
    }

    private AtivoResponse toResponse(Ativo ativo) {
        AtivoResponse response = new AtivoResponse();
        response.setId(ativo.getId());
        response.setUserId(ativo.getUserId());
        response.setTicker(ativo.getTicker());
        response.setTipo(ativo.getTipo());
        response.setSetor(ativo.getSetor());
        response.setQtd(ativo.getQtd());
        response.setPrecoMedio(ativo.getPrecoMedio());
        response.setPrecoAtual(ativo.getPrecoAtual());
        response.setRentabilidadePct(ativo.getRentabilidadePct());
        response.setScore(ativo.getScore());
        response.setCreatedAt(ativo.getCreatedAt());
        response.setUpdatedAt(ativo.getUpdatedAt());
        return response;
    }
}
