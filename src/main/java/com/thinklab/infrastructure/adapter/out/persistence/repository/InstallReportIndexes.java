package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.thinklab.kit.data.DeclaredIndexes;
import jakarta.inject.Singleton;

import java.util.List;

/**
 * The indexes of the collection, which the kit creates at startup (kit ADR-012). The reports of one kit, and of all of them, by when they
 * happened.
 */
@Singleton
public class InstallReportIndexes implements DeclaredIndexes {

    @Override
    public String collection() {
        return InstallReportMongoRepositoryAdapter.COLLECTION_NAME;
    }

    @Override
    public List<IndexModel> indexes() {
        return List.of(
                new IndexModel(Indexes.compoundIndex(Indexes.ascending("organisationId", "kitId"), Indexes.descending("occurredAt")),
                        new IndexOptions().name("organisationId_1_kitId_1_occurredAt_-1")),
                new IndexModel(Indexes.compoundIndex(Indexes.ascending("organisationId"), Indexes.descending("occurredAt")),
                        new IndexOptions().name("organisationId_1_occurredAt_-1")),
                InstallReportMongoRepositoryAdapter.NEWEST_FIRST.index("organisationId"));
    }
}
