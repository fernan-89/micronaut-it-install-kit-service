package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.reactivestreams.client.MongoCollection;
import com.thinklab.domain.model.InstallReport;
import com.thinklab.domain.repository.InstallReportRepository;
import com.thinklab.infrastructure.adapter.out.persistence.entity.InstallReportDocument;
import com.thinklab.infrastructure.adapter.out.persistence.entity.InstallReportDocument.InstallReportPersistenceMapper;
import com.thinklab.kit.data.ServiceDatabase;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/** MongoDB Reactive Repository Adapter for the InstallReport aggregate, raw reactive-streams driver. A report is only inserted, never updated. */
@Singleton
public class InstallReportMongoRepositoryAdapter implements InstallReportRepository {

    private static final Logger log = LoggerFactory.getLogger(InstallReportMongoRepositoryAdapter.class);
    static final String COLLECTION_NAME = "install_reports";
    private static final String FIELD_ID = "_id";
    private static final String FIELD_ORGANISATION = "organisationId";

    private final ServiceDatabase database;

    public InstallReportMongoRepositoryAdapter(ServiceDatabase database) {
        this.database = database;
    }

    private MongoCollection<InstallReportDocument> getCollection() {
        return database.collection(COLLECTION_NAME, InstallReportDocument.class);
    }

    @Override
    public Mono<InstallReport> create(InstallReport report) {
        log.debug("[PERSISTENCE] Insert for InstallReport Aggregate: {}", report.getId());
        return Mono.from(getCollection().insertOne(InstallReportPersistenceMapper.toDocument(report))).map(result -> report);
    }

    @Override
    public Mono<InstallReport> findById(UUID id, UUID organisationId) {
        return Mono.from(getCollection().find(Filters.and(Filters.eq(FIELD_ID, id), Filters.eq(FIELD_ORGANISATION, organisationId))).first())
                .map(InstallReportPersistenceMapper::toDomain);
    }

    @Override
    public Flux<InstallReport> findAll(UUID organisationId) {
        return Flux.from(getCollection().find(Filters.eq(FIELD_ORGANISATION, organisationId)).sort(Sorts.descending("occurredAt")))
                .map(InstallReportPersistenceMapper::toDomain);
    }
}
