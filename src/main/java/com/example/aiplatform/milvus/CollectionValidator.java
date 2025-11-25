package com.example.aiplatform.milvus;

import io.milvus.grpc.FieldSchema;
import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import io.milvus.v2.service.collection.request.DescribeCollectionReq;
import io.milvus.v2.service.collection.request.HasCollectionReq;
import io.milvus.v2.service.collection.response.DescribeCollectionResp;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CollectionValidator {

    private final MilvusClientV2 milvusClient;
    private final MilvusProperties milvusProperties;

    public void validate(Class<?> clazz) {
        Collection collection = clazz.getAnnotation(Collection.class);
        if (collection == null) {
            throw new IllegalStateException("Entity class must be annotated by " + Collection.class.getName());
        }
        if (StringUtils.isBlank(collection.value())) {
            throw new IllegalArgumentException("Collection name cannot be empty");
        }
        boolean hasCollection = milvusClient.hasCollection(HasCollectionReq.builder()
                .collectionName(collection.value())
                .databaseName(milvusProperties.getDatabase())
                .build());
        if (!hasCollection) {
            throw new IllegalStateException("Collection " + collection.value() + " does not exist");
        }
        DescribeCollectionResp describeCollectionResp = milvusClient.describeCollection(DescribeCollectionReq.builder()
                .collectionName(collection.value())
                .databaseName(milvusProperties.getDatabase())
                .build());
        Map<String, Field> fieldMap = new HashMap<>();
        for (Field field : clazz.getDeclaredFields()) {
            com.example.aiplatform.milvus.Field annotation = field.getAnnotation(com.example.aiplatform.milvus.Field.class);
            if (annotation != null) {
                fieldMap.put(annotation.value(), field);
            } else {
                fieldMap.put(field.getName(), field);
            }
        }


        for (CreateCollectionReq.FieldSchema fieldSchema : describeCollectionResp
                .getCollectionSchema().getFieldSchemaList()) {

        }
    }

}
