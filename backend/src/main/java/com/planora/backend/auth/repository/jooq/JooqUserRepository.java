package com.planora.backend.auth.repository.jooq;

import com.planora.backend.auth.domain.User;
import com.planora.backend.auth.repository.UserRepository;
import com.planora.persistence.jooq.tables.records.AppUserRecord;
import jakarta.annotation.Nullable;
import org.jooq.DSLContext;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.planora.persistence.jooq.tables.AppUser.APP_USER;

@Repository
public class JooqUserRepository implements UserRepository {

    private final DSLContext dsl;

    public JooqUserRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public User save(User user) {
        dsl.insertInto(APP_USER)
            .set(APP_USER.ID, user.getId())
            .set(APP_USER.USERNAME, user.getUsername())
            .set(APP_USER.EMAIL, user.getEmail())
            .set(APP_USER.PASSWORD_HASH, user.getPasswordHash())
            .set(APP_USER.FIRST_NAME, user.getFirstName())
            .set(APP_USER.LAST_NAME, user.getLastName())
            .set(APP_USER.PRIMARY_CURRENCY_ID, user.getPrimaryCurrencyId())
            .set(APP_USER.EMAIL_VERIFIED_AT, user.getEmailVerifiedAt() == null
            ? null : OffsetDateTime.ofInstant(user.getEmailVerifiedAt(), ZoneOffset.UTC))
            .set(APP_USER.PASSWORD_UPDATED_AT, user.getPasswordUpdatedAt() == null
            ? null : OffsetDateTime.ofInstant(user.getPasswordUpdatedAt(), ZoneOffset.UTC))
            .set(APP_USER.CREATED_AT, OffsetDateTime.ofInstant(user.getCreatedAt(), ZoneOffset.UTC))
            .set(APP_USER.UPDATED_AT, OffsetDateTime.ofInstant(user.getUpdatedAt(), ZoneOffset.UTC))
            .set(APP_USER.VERSION, user.getVersion())
            .execute();
        return user;
    }

    @Override
    public User update(User user) {
        int expectedVersion = user.getVersion();
        int nextVersion = Math.incrementExact(expectedVersion);

        int updatedRows = dsl.update(APP_USER)
            .set(APP_USER.USERNAME, user.getUsername())
            .set(APP_USER.EMAIL, user.getEmail())
            .set(APP_USER.PASSWORD_HASH, user.getPasswordHash())
            .set(APP_USER.FIRST_NAME, user.getFirstName())
            .set(APP_USER.LAST_NAME, user.getLastName())
            .set(APP_USER.PRIMARY_CURRENCY_ID, user.getPrimaryCurrencyId())
            .set(APP_USER.EMAIL_VERIFIED_AT, toNullableOffsetDateTime(user.getEmailVerifiedAt()))
            .set(APP_USER.PASSWORD_UPDATED_AT, toNullableOffsetDateTime(user.getPasswordUpdatedAt()))
            .set(APP_USER.UPDATED_AT, toNullableOffsetDateTime(user.getUpdatedAt()))
            .set(APP_USER.VERSION, user.getVersion())
            .where(APP_USER.ID.eq(user.getId()))
            .and(APP_USER.VERSION.eq(expectedVersion))
            .execute();

        if (updatedRows != 1) {
            throw new OptimisticLockingFailureException(
                "User was modified or deleted concurrently"
            );
        }
        user.markVersionPersisted(expectedVersion, nextVersion);

        return user;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return dsl.selectFrom(APP_USER)
            .where(APP_USER.ID.eq(id))
            .fetchOptional()
            .map(this::mapToUser);
    }

    @Override
    public Optional<User> findByIdForUpdate(UUID id) {
        return dsl.selectFrom(APP_USER)
            .where(APP_USER.ID.eq(id))
            .forUpdate()
            .fetchOptional()
            .map(this::mapToUser);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return dsl.selectFrom(APP_USER)
            .where(APP_USER.EMAIL.eq(email))
            .fetchOptional()
            .map(this::mapToUser);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return dsl.selectFrom(APP_USER)
            .where(APP_USER.USERNAME.eq(username))
            .fetchOptional()
            .map(this::mapToUser);
    }

    @Override
    public boolean existsByEmail(String email) {
        return dsl.fetchExists(
            dsl.selectOne()
            .from(APP_USER).where(APP_USER.EMAIL.eq(email))
        );
    }

    @Override
    public boolean existsByUsername(String username) {
        return dsl.fetchExists(
            dsl.selectOne()
                .from(APP_USER).where(APP_USER.USERNAME.eq(username))
        );
    }

    @Override
    public Set<String> findExistingUsernames(Collection<String> usernames) {
        if (usernames.isEmpty()) {
            return Set.of();
        }

        return dsl.select(APP_USER.USERNAME)
            .from(APP_USER)
            .where(APP_USER.USERNAME.in(usernames))
            .fetchSet(APP_USER.USERNAME);
    }

    private User mapToUser(AppUserRecord record) {
        return User.restore(
            record.getId(),
            record.getUsername(),
            record.getEmail(),
            record.getPasswordHash(),
            record.getFirstName(),
            record.getLastName(),
            record.getPrimaryCurrencyId(),
            record.getEmailVerifiedAt() == null
            ? null : record.getEmailVerifiedAt().toInstant(),
            record.getPasswordUpdatedAt() == null
            ? null : record.getPasswordUpdatedAt().toInstant(),
            record.getCreatedAt().toInstant(),
            record.getUpdatedAt().toInstant(),
            record.getVersion()
        );
    }
    private static OffsetDateTime toOffsetDateTime(Instant instant) {
        return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    private static OffsetDateTime toNullableOffsetDateTime(
        @Nullable Instant instant) {

        return instant == null ? null : toOffsetDateTime(instant);
    }

}
