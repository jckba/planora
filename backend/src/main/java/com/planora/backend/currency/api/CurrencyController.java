package com.planora.backend.currency.api;

import com.planora.backend.currency.api.dto.CurrencyResponse;
import com.planora.backend.currency.api.dto.UpdateStatusCurrency;
import com.planora.backend.currency.application.ChangeActiveStatusUSeCase;
import com.planora.backend.currency.application.GetCurrenciesService;
import com.planora.backend.currency.application.GetCurrenciesUseCase;
import com.planora.backend.currency.application.GetCurrencyByIdUseCase;
import com.planora.backend.currency.domain.Currency;
import jakarta.validation.Valid;
import lombok.Getter;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currencies")
public class CurrencyController {

    private final GetCurrencyByIdUseCase getCurrencyByIdUseCase;
    private final GetCurrenciesUseCase getCurrenciesUseCase;
    private final ChangeActiveStatusUSeCase changeActiveStatusUSeCase;

    public CurrencyController(GetCurrencyByIdUseCase getCurrencyByIdUseCase, GetCurrenciesUseCase getCurrenciesUseCase, ChangeActiveStatusUSeCase changeActiveStatusUSeCase) {
        this.getCurrencyByIdUseCase = getCurrencyByIdUseCase;
        this.getCurrenciesUseCase = getCurrenciesUseCase;
        this.changeActiveStatusUSeCase = changeActiveStatusUSeCase;
    }

    @GetMapping("/{id}")
    public CurrencyResponse getCurrencyById(@PathVariable int id) {
        return toResponse(getCurrencyByIdUseCase.execute(id));
    }

    @GetMapping
    public List<CurrencyResponse> getCurrencies() {
        return getCurrenciesUseCase.execute()
            .stream().map(this::toResponse)
            .toList();
    }

    @PatchMapping("{id}/status")
    public ResponseEntity<Void> changeStatus(@PathVariable short id, @Valid @RequestBody UpdateStatusCurrency updateStatusCurrency) {
        changeActiveStatusUSeCase.execute(id,updateStatusCurrency.active());
        return ResponseEntity.noContent().build();
    }

    private CurrencyResponse toResponse(Currency currency) {
        return new CurrencyResponse(
            currency.id(),
            currency.code(),
            currency.name(),
            currency.symbol(),
            currency.decimalPlaces()
        );
    }
}
