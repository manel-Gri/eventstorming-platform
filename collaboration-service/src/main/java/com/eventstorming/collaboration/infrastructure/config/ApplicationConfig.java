package com.eventstorming.collaboration.infrastructure.config;

import com.eventstorming.collaboration.application.ActivityService;
import com.eventstorming.collaboration.application.ExportService;
import com.eventstorming.collaboration.application.NotificationService;
import com.eventstorming.collaboration.application.port.ActivityRepository;
import com.eventstorming.collaboration.application.port.ExportRepository;
import com.eventstorming.collaboration.application.port.JsonExporter;
import com.eventstorming.collaboration.application.port.NotificationRepository;
import com.eventstorming.collaboration.application.port.UnitOfWork;
import com.eventstorming.collaboration.application.port.WorkshopAccess;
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
    ActivityService activityService(ActivityRepository repository, WorkshopAccess access, UnitOfWork unitOfWork,
                                    Clock clock) {
        return new ActivityService(repository, access, unitOfWork, clock);
    }

    @Bean
    ExportService exportService(ExportRepository exports, NotificationRepository notifications, JsonExporter json,
                                WorkshopAccess access, UnitOfWork unitOfWork, Clock clock) {
        return new ExportService(exports, notifications, json, access, unitOfWork, clock);
    }

    @Bean
    NotificationService notificationService(NotificationRepository notifications, UnitOfWork unitOfWork) {
        return new NotificationService(notifications, unitOfWork);
    }
}
