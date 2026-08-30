package com.flightsystem.exception;

/**
 * 资源不存在异常 (404)
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource, Object id) {
        super(404, resource + " (ID: " + id + ") 不存在");
    }
}
