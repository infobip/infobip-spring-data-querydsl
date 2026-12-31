package com.infobip.spring.data.jdbc.annotation.processor;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.dsl.StringTemplate;

import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.annotations.Generated;
import com.querydsl.core.types.Path;

import com.querydsl.sql.ColumnMetadata;
import java.sql.Types;




/**
 * QEntityWithEmbeddedColumn is a Querydsl query type for EntityWithEmbeddedColumn
 */
@SuppressWarnings("this-escape")
@Generated("com.infobip.spring.data.jdbc.annotation.processor.CustomMetaDataSerializer")
public class QEntityWithEmbeddedColumn extends com.querydsl.sql.RelationalPathBase<EntityWithEmbeddedColumn> {

    private static final long serialVersionUID = 1352674612;

    public static final QEntityWithEmbeddedColumn entityWithEmbeddedColumn = new QEntityWithEmbeddedColumn("EntityWithEmbeddedColumn");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final StringPath other = createString("other");

    public final StringPath prefix_Other = createString("prefix_Other");

    public final StringPath prefix_Value = createString("prefix_Value");

    public final StringPath value = createString("value");

    public QEntityWithEmbeddedColumn(String variable) {
        super(EntityWithEmbeddedColumn.class, forVariable(variable), null, "EntityWithEmbeddedColumn");
        addMetadata();
    }

    public QEntityWithEmbeddedColumn(String variable, String schema, String table) {
        super(EntityWithEmbeddedColumn.class, forVariable(variable), schema, table);
        addMetadata();
    }

    public QEntityWithEmbeddedColumn(String variable, String schema) {
        super(EntityWithEmbeddedColumn.class, forVariable(variable), schema, "EntityWithEmbeddedColumn");
        addMetadata();
    }

    public QEntityWithEmbeddedColumn(Path<EntityWithEmbeddedColumn> path) {
        super(path.getType(), path.getMetadata(), null, "EntityWithEmbeddedColumn");
        addMetadata();
    }

    public QEntityWithEmbeddedColumn(PathMetadata metadata) {
        super(EntityWithEmbeddedColumn.class, metadata, null, "EntityWithEmbeddedColumn");
        addMetadata();
    }

    public void addMetadata() {
        addMetadata(id, ColumnMetadata.named("Id").withIndex(0));
        addMetadata(other, ColumnMetadata.named("Other").withIndex(1));
        addMetadata(prefix_Other, ColumnMetadata.named("prefix_Other").withIndex(2));
        addMetadata(prefix_Value, ColumnMetadata.named("prefix_custom_name").withIndex(3));
        addMetadata(value, ColumnMetadata.named("custom_name").withIndex(4));
    }

}

