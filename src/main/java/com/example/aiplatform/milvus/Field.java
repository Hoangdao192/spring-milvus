package com.example.aiplatform.milvus;

import io.milvus.v2.common.DataType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Field {

    String value();
    boolean isDynamicField() default false;
    boolean isPrimary() default false;
    boolean autoId() default false;
    DataType dataType();
    int dimension() default 0;
    int maxLength() default 0;

}
