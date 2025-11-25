package com.example.aiplatform.milvus;

import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.filter.AssignableTypeFilter;

import java.util.HashSet;
import java.util.Set;

public class MilvusRepositoriesRegister implements ImportBeanDefinitionRegistrar {

    @Override
    public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
        AnnotationAttributes attributes = AnnotationAttributes.fromMap(
                metadata.getAnnotationAttributes(EnableMilvusRepositories.class.getName())
        );

        Set<String> basePackages = getBasePackages(metadata, attributes);

        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(MilvusRepository.class));
        for (String basePackage : basePackages) {
            scanner.findCandidateComponents(basePackage).forEach(beanDefinition -> {
                try {
                    Class<?> repositoryInterface = Class.forName(beanDefinition.getBeanClassName());
                    BeanDefinitionBuilder builder = BeanDefinitionBuilder
                            .genericBeanDefinition()
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException("Failed to load repository interface", e);
                }

            });
        }
    }

    /**
     * Collect base packages name from annotation, if both `basePackages` and `basePackageClasses` are not defined,
     * collect them from base package of the class that have @EnableMilvusRepositories annotation
     */
    private Set<String> getBasePackages(AnnotationMetadata metadata, AnnotationAttributes attributes) {
        Set<String> basePackages = new HashSet<>();

        String[] packageNames = attributes.getStringArray("basePackages");
        for (String pkg : packageNames) {
            if (!pkg.isEmpty()) {
                basePackages.add(pkg);
            }
        }

        Class<?>[] basePackageClasses = attributes.getClassArray("basePackageClasses");
        for (Class<?> clazz : basePackageClasses) {
            basePackages.add(clazz.getPackage().getName());
        }

        if (basePackages.isEmpty()) {
            basePackages.add(getPackageName(metadata.getClassName()));
        }

        return basePackages;
    }

    private String getPackageName(String className) {
        int lastDot = className.lastIndexOf(".");
        return lastDot > 0 ? className.substring(0, lastDot) : "";
    }

    private String generateBeanName(Class<?> repositoryInterface) {
        String simpleName = repositoryInterface.getSimpleName();
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }
}
