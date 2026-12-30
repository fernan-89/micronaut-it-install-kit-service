package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.Filters;
import com.mongodb.reactivestreams.client.MongoCollection;
import com.thinklab.domain.model.InstallReport;
import com.thinklab.domain.repository.InstallReportRepository;
import com.thinklab.infrastructure.adapter.out.persistence.entity.InstallReportDocument;
import com.thinklab.infrastructure.adapter.out.persistence.entity.InstallReportDocument.InstallReportPersistenceMapper;
import com.thinklab.kit.data.ListOrder;
import com.thinklab.kit.data.MongoPages;
import com.thinklab.kit.data.ServiceDatabase;
import com.thinklab.kit.page.Page;
import com.thinklab.kit.page.PageRequest;
import jakarta.inject.Singleton;
import org.bson.conversions.Bson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** MongoDB Reactive Repository Adapter for the InstallReport aggregate, raw reactive-streams driver. A report is only inserted, never updated. */
@Singleton
public class InstallReportMongoRepositoryAdapter implements InstallReportRepository {

    private static final Logger log = LoggerFactory.getLogger(InstallReportMongoRepositoryAdapter.class);
    static final String COLLECTION_NAME = "install_reports";
    static final ListOrder<InstallReportDocument> NEWEST_FIRST = ListOrder.descending("occurredAt", InstallReportDocument::getOccurredAt, InstallReportDocument::getId);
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
    public Mono<Page<InstallReport>> findAll(UUID organisationId, Filter filter, PageRequest part) {
        List<Bson> filters = new ArrayList<>();
        filters.add(Filters.eq(FIELD_ORGANISATION, organisationId));
        if (filter.kitId() != null) {
            filters.add(Filters.eq("kitId", filter.kitId()));
        }
        if (filter.outcome() != null) {
            filters.add(Filters.eq("outcome", filter.outcome().name()));
        }
        if (filter.assetId() != null) {
            filters.add(Filters.eq("assetId", filter.assetId()));
        }
        return MongoPages.read(getCollection(), Filters.and(filters), NEWEST_FIRST, part).map(page -> page.map(InstallReportPersistenceMapper::toDomain));
    }
}
