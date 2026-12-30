package com.thinklab.application.usecase;

import com.thinklab.application.dto.response.InstallReportResponse;
import com.thinklab.application.mapper.InstallKitMapper;
import com.thinklab.domain.model.InstallReport.Outcome;
import com.thinklab.domain.repository.InstallReportRepository;
import com.thinklab.kit.page.Page;
import com.thinklab.kit.page.PageRequest;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.util.UUID;

/** Use Case for listing the tenant's install reports, newest first, filterable by kit, outcome and asset (BIAN Behavior Qualifier: {@code install-report/retrieve}, collection). */
@Singleton
public class RetrieveInstallReportsUseCase {

    private static final Logger log = LoggerFactory.getLogger(RetrieveInstallReportsUseCase.class);

    private final InstallReportRepository repository;

    public RetrieveInstallReportsUseCase(InstallReportRepository repository) {
        this.repository = repository;
    }

    public Mono<Page<InstallReportResponse>> execute(UUID organisationId, UUID kitId, Outcome outcome, UUID assetId, String role, PageRequest part) {
        log.info("[USE CASE] Retrieving the InstallReports of organisation: {}", organisationId);
        return Mono.fromRunnable(() -> InstallKitAccess.requireStaff(role, "list install reports"))
                .then(Mono.defer(() -> repository.findAll(organisationId, new InstallReportRepository.Filter(kitId, outcome, assetId), part)))
                .map(page -> page.map(InstallKitMapper::toResponse));
    }
}
