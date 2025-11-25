package com.example.aiplatform.milvus;

import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.common.DataType;
import io.milvus.v2.service.collection.request.AddFieldReq;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CollectionCreator {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    class FieldDescription {
        private String name;
        private boolean isDynamicField = false;
        private boolean isPrimary = false;
        private boolean autoId = false;
        private DataType dataType;
        private int dimension = 0;
        private int maxLength = 0;
    }

    private final MilvusClientV2 milvusClient;

    public void createCollectionFromEntityClass(Class<?> clazz) {
        Collection collection = clazz.getAnnotation(Collection.class);
        if (collection == null) {
            throw new IllegalStateException("Entity class must be annotated by " + Collection.class.getName());
        }
        if (StringUtils.isBlank(collection.value())) {
            throw new IllegalArgumentException("Collection name cannot be empty");
        }
        List<AddFieldReq> addFieldReqs = generateFieldRequests(clazz);

        CreateCollectionReq.CollectionSchema collectionSchema = CreateCollectionReq.CollectionSchema.builder()
                .build();
        addFieldReqs.forEach(collectionSchema::addField);

        CreateCollectionReq createCollectionReq = CreateCollectionReq.builder()
                .collectionName(collection.value())
                .collectionSchema(collectionSchema)
                .consistencyLevel(collection.consistencyLevel())
                .build();
        milvusClient.createCollection(createCollectionReq);
    }

    private List<AddFieldReq> generateFieldRequests(Class<?> clazz) {
        List<AddFieldReq> fieldRequests = new ArrayList<>();
        for (Field field : clazz.getDeclaredFields()) {
            AddFieldReq.AddFieldReqBuilder fieldBuilder = AddFieldReq.builder();
//            FieldDescription fieldDescription = new FieldDescription();
            com.example.aiplatform.milvus.Field annotation = field.getAnnotation(com.example.aiplatform.milvus.Field.class);
            if (annotation != null) {
                fieldBuilder.fieldName(annotation.value());
                if (StringUtils.isBlank(annotation.value())) {
                    fieldBuilder.fieldName(field.getName());
                }
//                fieldDescription.setDynamicField(annotation.isDynamicField());
                if (annotation.dimension() > 0) {
                    fieldBuilder.dimension(annotation.dimension());
                }
                if (annotation.isPrimary()) {
                    fieldBuilder.isPrimaryKey(true);
                }
                if (annotation.autoId()) {
                    fieldBuilder.autoID(true);
                }
                fieldBuilder.dataType(annotation.dataType());
                if (annotation.maxLength() > 0) {
                    fieldBuilder.maxLength(annotation.maxLength());
                }
            }
            else {
                fieldBuilder.fieldName(field.getName());
                DataType dataType = Util.getCorrespondingType(field);
                if (dataType == null) {
                    throw new IllegalStateException("Unsupported data type " + field.getType().getName());
                }
                fieldBuilder.dataType(dataType);
                if (dataType == DataType.VarChar) {
                    fieldBuilder.maxLength(65535);
                }
            }
            String validateMessage = validate(fieldBuilder.build());
            if (validateMessage != null) {
                throw new IllegalArgumentException(validateMessage);
            }
            fieldRequests.add(fieldBuilder.build());
        }
        return fieldRequests;
    }

    // Return a message if validate failed
    private String validate(AddFieldReq addFieldReq) {
        if (List.of(
                DataType.FloatVector,
                DataType.Float16Vector
        ).contains(addFieldReq.getDataType())
        && addFieldReq.getDimension() == 0) {
            return "Dimension must be specified for vector field.";
        }
        if (addFieldReq.getDimension() < 0) {
            return "Dimension must greater than 0";
        }
        if (addFieldReq.getMaxLength() < 0) {
            return "Max length must greater than 0";
        }
        return null;
    }


}
