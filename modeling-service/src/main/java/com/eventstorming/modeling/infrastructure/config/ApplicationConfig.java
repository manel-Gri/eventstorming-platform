package com.eventstorming.modeling.infrastructure.config;

import com.eventstorming.modeling.application.AuthService;
import com.eventstorming.modeling.application.WorkshopService;
import com.eventstorming.modeling.application.port.Outbox;
import com.eventstorming.modeling.application.port.PasswordHasher;
import com.eventstorming.modeling.application.port.TokenIssuer;
import com.eventstorming.modeling.application.port.UnitOfWork;
import com.eventstorming.modeling.application.port.UserRepository;
import com.eventstorming.modeling.application.port.WorkshopRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Assemble les cas d'utilisation : les couches domain et application ne dépendent pas de Spring. */
@Configuration
public class ApplicationConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    AuthService authService(UserRepository users, PasswordHasher hasher, TokenIssuer tokens, Clock clock) {
        return new AuthService(users, hasher, tokens, clock);
    }

    @Bean
    WorkshopService workshopService(WorkshopRepository workshops, UserRepository users, Outbox outbox,
                                    UnitOfWork unitOfWork, Clock clock) {
        return new WorkshopService(workshops, users, outbox, unitOfWork, clock);
    }
}
