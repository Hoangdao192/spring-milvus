package com.example.aiplatform.milvus;

import io.milvus.v2.client.MilvusClientV2;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public class MilvusRepositoryInvocationHandler implements InvocationHandler  {

    private final MilvusClientV2 milvusClient;
    private final Class<?> repositoryInterface;
    private final Class<?> entityClass;
    private final String collectionName;

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        return null;
    }

    public MilvusRepositoryInvocationHandler(
            MilvusClientV2 milvusClient,
            Class<?> repositoryInterface
    ) {
        this.milvusClient = milvusClient;
        this.repositoryInterface = repositoryInterface;
        this.entityClass = extractEntityClass(repositoryInterface);
        Collection collection = entityClass.getAnnotation(Collection.class);
        if (collection == null) {
            throw new IllegalStateException("Entity class must be annotated with " + Collection.class.getName());
        }
        this.collectionName = collection.value();
    }

    // Extract the entity class from repository's generic type parameter
    private Class<?> extractEntityClass(Class<?> repositoryInterface) {
        Type[] genericInterfaces = repositoryInterface.getGenericInterfaces();
        for (Type genericInterface : genericInterfaces) {
            if (genericInterface instanceof ParameterizedType) {
                ParameterizedType parameterizedType = (ParameterizedType) genericInterface;
                Type[] typeArguments = parameterizedType.getActualTypeArguments();
                if (typeArguments.length > 0) {
                    return (Class<?>) typeArguments[0];
                }
            }
        }
        throw new IllegalStateException("Could not extract entity class from repository interface");
    }
}
