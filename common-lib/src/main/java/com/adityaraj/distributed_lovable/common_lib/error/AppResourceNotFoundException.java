package com.adityaraj.distributed_lovable.common_lib.error;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppResourceNotFoundException extends RuntimeException {
    String resourceName;
    String fieldName;
    String fieldValue;
    public AppResourceNotFoundException(String resourceName, Long id){
        this.resourceName = resourceName;
        this.fieldName = "id";
        this.fieldValue = id.toString();
    }
}
