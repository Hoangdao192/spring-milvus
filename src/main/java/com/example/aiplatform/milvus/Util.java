package com.example.aiplatform.milvus;

import io.milvus.v2.common.DataType;

import java.lang.reflect.Field;

public class Util {

    public static DataType getCorrespondingType(Field field) {
        Class<?> type = field.getType();
        if (type == String.class) {
            return DataType.VarChar;
        }
        if (type == Byte.class) {
            return DataType.Int8;
        }
        if (type == Short.class) {
            return DataType.Int16;
        }
        if (type == Integer.class) {
            return DataType.Int32;
        }
        if (type == Long.class) {
            return DataType.Int64;
        }
        if (type == Float.class) {
            return DataType.Float;
        }
        if (type == Double.class) {
            return DataType.Double;
        }
        if (java.util.Collection.class.isAssignableFrom(type)) {
            return DataType.Array;
        }
        return null;
    }

}
