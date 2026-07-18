package com.smartfinances.finance;

import com.smartfinances.domain.TargetMeta;
import com.smartfinances.domain.repository.TargetMetaRepository;
import com.smartfinances.finance.dto.TargetMetaRequest;
import com.smartfinances.finance.dto.TargetMetaResponse;
import com.smartfinances.security.UserPrincipal;
import com.smartfinances.security.WorkspaceAuthorizationService;
import com.smartfinances.shared.ApiException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TargetMetaService {

    private final TargetMetaRepository targetMetaRepository;
    private final WorkspaceAuthorizationService authorizationService;

    public TargetMetaService(
            TargetMetaRepository targetMetaRepository,
            WorkspaceAuthorizationService authorizationService) {
        this.targetMetaRepository = targetMetaRepository;
        this.authorizationService = authorizationService;
    }

    public List<TargetMetaResponse> list(UserPrincipal principal) {
        authorizationService.requirePrincipal(principal);
        authorizationService.requireCanReadFinance(principal, principal.getId());
        return targetMetaRepository.findByUserId(principal.getId()).stream().map(this::toResponse).toList();
    }

    public TargetMetaResponse get(UserPrincipal principal, Long id) {
        return toResponse(findOwned(principal, id));
    }

    @Transactional
    public TargetMetaResponse create(UserPrincipal principal, TargetMetaRequest request) {
        authorizationService.requireCanWriteFinance(principal, principal.getId());
        targetMetaRepository.findByUserIdAndTipo(principal.getId(), request.getTipo()).ifPresent(existing -> {
            throw new ApiException("CONFLICT", "Meta para este tipo já existe", 409);
        });
        TargetMeta meta = new TargetMeta();
        meta.setUserId(principal.getId());
        meta.setTipo(request.getTipo());
        meta.setTargetPercent(request.getTargetPercent());
        return toResponse(targetMetaRepository.save(meta));
    }

    @Transactional
    public TargetMetaResponse update(UserPrincipal principal, Long id, TargetMetaRequest request) {
        TargetMeta meta = findOwned(principal, id);
        authorizationService.requireCanWriteFinance(principal, meta.getUserId());
        meta.setTipo(request.getTipo());
        meta.setTargetPercent(request.getTargetPercent());
        return toResponse(targetMetaRepository.save(meta));
    }

    @Transactional
    public void delete(UserPrincipal principal, Long id) {
        TargetMeta meta = findOwned(principal, id);
        authorizationService.requireCanWriteFinance(principal, meta.getUserId());
        targetMetaRepository.delete(meta);
    }

    private TargetMeta findOwned(UserPrincipal principal, Long id) {
        TargetMeta meta = targetMetaRepository.findByIdAndUserId(id, principal.getId())
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Meta não encontrada", 404));
        authorizationService.requireCanReadFinance(principal, meta.getUserId());
        return meta;
    }

    private TargetMetaResponse toResponse(TargetMeta meta) {
        TargetMetaResponse response = new TargetMetaResponse();
        response.setId(meta.getId());
        response.setUserId(meta.getUserId());
        response.setTipo(meta.getTipo());
        response.setTargetPercent(meta.getTargetPercent());
        response.setUpdatedAt(meta.getUpdatedAt());
        return response;
    }
}
