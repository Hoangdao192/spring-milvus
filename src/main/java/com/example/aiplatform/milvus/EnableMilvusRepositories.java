package com.example.aiplatform.milvus;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(MilvusRepositoriesRegister.class)
public @interface EnableMilvusRepositories {
    String[] basePackages() default {};
    Class<?>[] basePackageClasses() default {};
}
