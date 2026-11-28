package com.planora.backend.currency.repository.jooq;

import com.planora.backend.currency.domain.Currency;
import com.planora.backend.currency.repository.CurrencyRepository;
import com.planora.persistence.jooq.tables.records.CurrencyRecord;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static com.planora.persistence.jooq.tables.Currency.CURRENCY;

@Repository
public class JooqCurrencyRepository implements CurrencyRepository {

    private final DSLContext dsl;

    public JooqCurrencyRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Currency> findById(int id) {
        CurrencyRecord currencyRecord = dsl.selectFrom(CURRENCY)
            .where(CURRENCY.ID.eq((short) id))
            .fetchOne();

        return Optional.ofNullable(currencyRecord)
            .map(this::mapToCurrency);
    }

    @Override
    public List<Currency> findActive() {
        return dsl.selectFrom(CURRENCY)
            .where(CURRENCY.ACTIVE.eq(true))
            .orderBy(CURRENCY.CODE.asc())
            .fetch(this::mapToCurrency);
    }

    @Override
    public boolean existsById(Short id) {
        return dsl.fetchExists(
            dsl.selectOne()
                .from(CURRENCY)
                .where(CURRENCY.ID.eq(id))
        );
    }

    @Override
    public void changeStatus(Short id, Boolean active) {
        dsl.update(CURRENCY)
            .set(CURRENCY.ACTIVE, active)
            .where(CURRENCY.ID.eq(id))
            .execute();
    }

    private Currency mapToCurrency(CurrencyRecord currencyRecord) {
        return new Currency(
            currencyRecord.getId(),
            currencyRecord.getCode(),
            currencyRecord.getName(),
            currencyRecord.getSymbol(),
            currencyRecord.getDecimalPlaces(),
            currencyRecord.getActive()
        );

    }

}
