package com.example.aiplatform.milvus;

import io.milvus.v2.common.ConsistencyLevel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Collection {

    String value();
    String database();
    boolean autoId() default false;
    boolean enableDynamicField() default false;
    ConsistencyLevel consistencyLevel() default ConsistencyLevel.STRONG;
    int numShards() default 1;

}
