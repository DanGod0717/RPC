package com.dangod.rpc.reference.api;

/**
 * Shared service interface for the provider and consumer reference applications.
 */
public interface UserService {

    User getById(Long id);

    String ping(String message);
}
