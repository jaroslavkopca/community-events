package cz.cvut.fel.infrastructure.request.utils;

import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;

public class TypeReferenceUtils {

    public static <T> ParameterizedTypeReference<ServiceResponse<T>> serviceResponseType(Class<T> innerClass) {
        return new ParameterizedTypeReference<>() {
            @Override
            public Type getType() {
                return new ParameterizedType() {
                    @Override
                    public Type[] getActualTypeArguments() {
                        return new Type[]{innerClass};
                    }

                    @Override
                    public Type getRawType() {
                        return ServiceResponse.class;
                    }

                    @Override
                    public Type getOwnerType() {
                        return null;
                    }
                };
            }
        };
    }

    public static <T> ParameterizedTypeReference<ServiceResponse<List<T>>> serviceListResponseType(Class<T> clazz) {
        return new ParameterizedTypeReference<>() {
            @Override
            public Type getType() {
                return new ParameterizedType() {
                    @Override
                    public Type[] getActualTypeArguments() {
                        return new Type[] {
                                new ParameterizedType() {
                                    @Override
                                    public Type[] getActualTypeArguments() {
                                        return new Type[] { clazz };
                                    }

                                    @Override
                                    public Type getRawType() {
                                        return List.class;
                                    }

                                    @Override
                                    public Type getOwnerType() {
                                        return null;
                                    }
                                }
                        };
                    }

                    @Override
                    public Type getRawType() {
                        return ServiceResponse.class;
                    }

                    @Override
                    public Type getOwnerType() {
                        return null;
                    }
                };
            }
        };
    }


}
