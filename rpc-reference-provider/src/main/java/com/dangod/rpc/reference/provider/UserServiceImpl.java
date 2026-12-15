package com.dangod.rpc.reference.provider;

import com.dangod.rpc.reference.api.User;
import com.dangod.rpc.reference.api.UserService;
import com.dangod.rpc.spring.boot.annotation.RpcService;

/**
 * Reference provider implementation. Export and dispatch are wired in a later step.
 */
@RpcService
public class UserServiceImpl implements UserService {

    @Override
    public User getById(Long id) {
        return new User(id, "user-" + id);
    }

    @Override
    public String ping(String message) {
        return "pong: " + message;
    }
}
