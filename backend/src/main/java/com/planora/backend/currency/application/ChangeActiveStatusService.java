package com.planora.backend.currency.application;

import com.planora.backend.currency.domain.Currency;
import com.planora.backend.currency.repository.CurrencyRepository;
import org.springframework.stereotype.Service;

@Service
public class ChangeActiveStatusService implements ChangeActiveStatusUSeCase{
    private final CurrencyRepository currencyRepository;

    public ChangeActiveStatusService(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    @Override
    public void execute(short id, boolean active) {
        Currency currency = currencyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Currency not found"));

        if (currency.active() == active) {
            return;
        }

        currencyRepository.changeStatus(id, active);
    }
}
