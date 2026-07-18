package com.smartfinances.finance;

import com.smartfinances.finance.dto.InvestimentoRequest;
import com.smartfinances.finance.dto.InvestimentoResponse;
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
@RequestMapping("/api/v1/investimentos")
public class InvestimentoController {

    private final InvestimentoService investimentoService;

    public InvestimentoController(InvestimentoService investimentoService) {
        this.investimentoService = investimentoService;
    }

    @GetMapping
    public List<InvestimentoResponse> list(@AuthenticationPrincipal UserPrincipal principal) {
        return investimentoService.list(principal);
    }

    @GetMapping("/{id}")
    public InvestimentoResponse get(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        return investimentoService.get(principal, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvestimentoResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody InvestimentoRequest request) {
        return investimentoService.create(principal, request);
    }

    @PutMapping("/{id}")
    public InvestimentoResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody InvestimentoRequest request) {
        return investimentoService.update(principal, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        investimentoService.delete(principal, id);
    }
}
