package com.infobip.spring.data.jdbc.annotation.processor;

import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import java.lang.annotation.Annotation;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import com.google.common.base.CaseFormat;
import com.querydsl.apt.Configuration;
import com.querydsl.apt.ExtendedTypeFactory;
import com.querydsl.codegen.EntityType;
import com.querydsl.codegen.Property;
import com.querydsl.codegen.QueryTypeFactory;
import com.querydsl.codegen.TypeMappings;
import com.querydsl.codegen.utils.model.Type;
import com.querydsl.codegen.utils.model.TypeCategory;
import org.springframework.data.relational.core.mapping.Embedded;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.util.StringUtils;

public class CustomExtendedTypeFactory extends ExtendedTypeFactory {

    public static final String IS_EMBEDDED_DATA_KEY = "isEmbedded";
    public static final String COLUMN_PREFIX_DATA_KEY = "columnPrefix";
    public static final String EMBEDDED_PROPERTY_DATA_KEY = "embeddedProperty";

    private static final String AGGREGATE_REFERENCE_TYPE_NAME =
            "org.springframework.data.jdbc.core.mapping.AggregateReference";

    private final Configuration configuration;
    private final Elements elements;
    private final String defaultSchema;
    private final CaseFormat tableCaseFormat;
    private final Types types;

    public CustomExtendedTypeFactory(RoundEnvironment roundEnv,
                                     ProcessingEnvironment env,
                                     Set<Class<? extends Annotation>> annotations,
                                     TypeMappings typeMappings,
                                     QueryTypeFactory queryTypeFactory,
                                     Configuration configuration,
                                     Elements elements,
                                     CaseFormat tableCaseFormat) {
        super(env, annotations, typeMappings, queryTypeFactory, configuration.getVariableNameFunction());
        this.types = env.getTypeUtils();
        this.configuration = configuration;
        this.elements = elements;
        this.defaultSchema = getDefaultSchema(roundEnv);
        this.tableCaseFormat = tableCaseFormat;
    }

    @Override
    public boolean isSimpleTypeEntity(TypeElement typeElement, Class<? extends Annotation> entityAnn) {
        return typeElement.getAnnotation(entityAnn) != null
               || typeElement.getEnclosedElements()
                             .stream()
                             .anyMatch(element -> element.getAnnotation(entityAnn) != null);
    }

    @Override
    public Type getType(TypeMirror typeMirror, boolean deep) {
        return getAggregateReferenceIdType(typeMirror)
                .map(idType -> super.getType(idType, deep))
                .orElseGet(() -> super.getType(typeMirror, deep));
    }

    /**
     * {@code AggregateReference<T, ID>} is just a wrapper around its identifier of type {@code ID}. To be able
     * to use it as any other identifier path, the identifier type is extracted and used instead.
     */
    private Optional<? extends TypeMirror> getAggregateReferenceIdType(TypeMirror typeMirror) {
        if (!(typeMirror instanceof DeclaredType declaredType)) {
            return Optional.empty();
        }

        if (!(declaredType.asElement() instanceof TypeElement typeElement)
            || !AGGREGATE_REFERENCE_TYPE_NAME.equals(typeElement.getQualifiedName().toString())) {
            return Optional.empty();
        }

        var typeArguments = declaredType.getTypeArguments();
        if (typeArguments.size() < 2) {
            return Optional.empty();
        }

        return Optional.of(typeArguments.get(1));
    }

    @Override
    public EntityType getEntityType(TypeMirror typeMirror, boolean deep) {
        var element = types.asElement(typeMirror);
        var entityType = super.getEntityType(typeMirror, deep);
        var embeddedlessProperties =
                entityType.getProperties()
                          .stream()
                          .flatMap(property -> {
                              if (Embeddeds.isEmbedded(configuration, element, property)) {
                                  return flattenEmbeddedProperty(element, property);
                              }

                              return Stream.of(property);
                          })
                          .toList();
        entityType.getProperties().clear();
        entityType.getProperties().addAll(embeddedlessProperties);
        entityType.getPropertyNames().clear();
        entityType.getPropertyNames()
                  .addAll(embeddedlessProperties.stream().map(Property::getName).toList());
        updateModel(element, entityType);
        return entityType;
    }

    protected String getDefaultSchema(RoundEnvironment roundEnv) {
        var defaultSchemaElements = roundEnv.getElementsAnnotatedWith(DefaultSchema.class);

        if (defaultSchemaElements.isEmpty()) {
            return null;
        }

        if (defaultSchemaElements.size() > 1) {
            throw new IllegalArgumentException("found multiple elements with DefaultSchema " + defaultSchemaElements);
        }

        return defaultSchemaElements.iterator().next().getAnnotation(DefaultSchema.class).value();
    }

    private Stream<Property> flattenEmbeddedProperty(Element parentElement, Property property) {
        var type = property.getType();

        if (!type.getCategory().equals(TypeCategory.ENTITY)) {
            return Stream.of(property);
        }

        var prefix = getEmbeddedPrefix(parentElement, property);

        return ((EntityType) type).getProperties().stream()
                .map(embeddedProperty -> createPrefixedProperty(property, embeddedProperty, prefix));
    }

    private String getEmbeddedPrefix(Element parentElement, Property property) {
        return parentElement.getEnclosedElements()
                           .stream()
                           .filter(element -> element.getKind().equals(ElementKind.FIELD))
                           .filter(element -> element.getSimpleName().toString().equals(property.getName()))
                           .findFirst()
                           .map(CustomExtendedTypeFactory::extractEmbeddedPrefix)
                           .orElse("");
    }

    private static String extractEmbeddedPrefix(Element element) {
        var embedded = element.getAnnotation(Embedded.class);
        if (Objects.nonNull(embedded)) {
            return embedded.prefix();
        }

        var embeddedEmpty = element.getAnnotation(Embedded.Empty.class);
        if (Objects.nonNull(embeddedEmpty)) {
            return embeddedEmpty.prefix();
        }

        var embeddedNullable = element.getAnnotation(Embedded.Nullable.class);
        if (Objects.nonNull(embeddedNullable)) {
            return embeddedNullable.prefix();
        }

        return "";
    }

    private Property createPrefixedProperty(Property parentProperty, Property embeddedProperty, String prefix) {
        var prefixedName = prefix.isEmpty() ? embeddedProperty.getName() :
                          prefix + StringUtils.capitalize(embeddedProperty.getName());

        var prefixedProperty = new Property(parentProperty.getDeclaringType(),
                                           prefixedName,
                                           embeddedProperty.getType());

        prefixedProperty.getData().putAll(embeddedProperty.getData());
        prefixedProperty.getData().put(COLUMN_PREFIX_DATA_KEY, prefix);
        prefixedProperty.getData().put(EMBEDDED_PROPERTY_DATA_KEY, embeddedProperty);

        return prefixedProperty;
    }

    private void updateModel(Element element, EntityType type) {
        var data = type.getData();
        data.put("table", getTableName(type));
        getSchema(element).ifPresent(schema -> data.put("schema", schema));

        var counter = new AtomicInteger();
        type.getProperties()
            .forEach(property -> addMetaData(element, counter, property));
    }

    private void addMetaData(Element element, AtomicInteger counter,
                               Property property) {

        if (Embeddeds.isEmbedded(configuration, element, property)) {
            property.getData().put(IS_EMBEDDED_DATA_KEY, true);
        }
    }

    protected Optional<String> getSchema(Element element) {
        var elementSchema = element.getAnnotation(Schema.class);

        if (Objects.isNull(elementSchema)) {
            return Optional.ofNullable(defaultSchema);
        }

        return Optional.of(elementSchema.value());
    }

    protected String getTableName(EntityType model) {
        var simpleName = model.getSimpleName();
        var enclosingType = Optional.ofNullable(model.getEnclosingType())
                                    .map(type -> "." + type.getSimpleName())
                                    .orElse("");
        var className = model.getPackageName() + enclosingType + "." + simpleName;
        var tableName = CaseFormat.UPPER_CAMEL.to(tableCaseFormat, simpleName);
        return Optional.ofNullable(elements.getTypeElement(className)
                                           .getAnnotation(Table.class))
                       .map(this::getTableName)
                       .filter(StringUtils::hasText)
                       .orElse(tableName);
    }

    private String getTableName(Table table) {

        if(table.value().isEmpty()) {
            return table.name();
        }

        return table.value();
    }

    private Stream<? extends Element> getFields(Element element) {
        return element.getEnclosedElements()
                      .stream()
                      .filter(enclosedElement -> enclosedElement.getKind().equals(ElementKind.FIELD));
    }
}
