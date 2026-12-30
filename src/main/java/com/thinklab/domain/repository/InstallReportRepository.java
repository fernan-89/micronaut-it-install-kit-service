package com.thinklab.domain.repository;

import com.thinklab.domain.model.InstallReport;
import com.thinklab.domain.model.InstallReport.Outcome;
import com.thinklab.kit.page.Page;
import com.thinklab.kit.page.PageRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

/** Outbound Port for InstallReport persistence. A report is only ever inserted; every lookup is tenant-scoped. */
public interface InstallReportRepository {

    Mono<InstallReport> create(InstallReport report);

    Mono<InstallReport> findById(UUID id, UUID organisationId);

    /** The tenant's reports, newest first. One part of the list. */
    Mono<Page<InstallReport>> findAll(UUID organisationId, Filter filter, PageRequest part);

    /** Optional filters of the collection. */
    record Filter(UUID kitId, Outcome outcome, UUID assetId) {
    }
}
