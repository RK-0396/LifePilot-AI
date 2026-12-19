package com.lifepilot.service;

import com.lifepilot.config.LifePilotProperties;
import com.lifepilot.entity.User;
import com.lifepilot.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

/**
 * Resolves the user that owns every read and write.
 * <p>
 * The MVP is single-user, so this returns a default user created on first use. When authentication is added,
 * resolve the user from the security context here. Never trust a user id supplied by the LLM.
 */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;
    private final LifePilotProperties properties;
    // The default user must be committed before its id is cached, even when the first caller runs in a
    // read-only transaction, so it is created in its own transaction.
    private final TransactionTemplate newTransaction;
    private volatile UUID cachedUserId;

    public CurrentUserService(UserRepository userRepository, LifePilotProperties properties,
                              PlatformTransactionManager transactionManager) {
        this.userRepository = userRepository;
        this.properties = properties;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public UUID currentUserId() {
        UUID id = cachedUserId;
        if (id == null) {
            synchronized (this) {
                if (cachedUserId == null) {
                    cachedUserId = findOrCreateDefaultUser();
                }
                id = cachedUserId;
            }
        }
        return id;
    }

    private UUID findOrCreateDefaultUser() {
        LifePilotProperties.DefaultUser defaultUser = properties.defaultUser();
        try {
            return newTransaction.execute(status -> userRepository.findByEmail(defaultUser.email())
                    .orElseGet(() -> {
                        User user = new User();
                        user.setName(defaultUser.name());
                        user.setEmail(defaultUser.email());
                        return userRepository.saveAndFlush(user);
                    })
                    .getId());
        } catch (DataIntegrityViolationException ex) {
            // Another instance created the user concurrently.
            return newTransaction.execute(status -> userRepository.findByEmail(defaultUser.email())
                    .orElseThrow(() -> ex)
                    .getId());
        }
    }
}
