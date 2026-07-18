package com.smartfinances.finance;

import com.smartfinances.finance.dto.TargetMetaRequest;
import com.smartfinances.finance.dto.TargetMetaResponse;
import com.smartfinances.security.UserPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/target-metas")
public class TargetMetaController {

    private final TargetMetaService targetMetaService;

    public TargetMetaController(TargetMetaService targetMetaService) {
        this.targetMetaService = targetMetaService;
    }

    @GetMapping
    public List<TargetMetaResponse> list(@AuthenticationPrincipal UserPrincipal principal) {
        return targetMetaService.list(principal);
    }

    @GetMapping("/{id}")
    public TargetMetaResponse get(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        return targetMetaService.get(principal, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TargetMetaResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody TargetMetaRequest request) {
        return targetMetaService.create(principal, request);
    }

    @PutMapping("/{id}")
    public TargetMetaResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody TargetMetaRequest request) {
        return targetMetaService.update(principal, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        targetMetaService.delete(principal, id);
    }
}
