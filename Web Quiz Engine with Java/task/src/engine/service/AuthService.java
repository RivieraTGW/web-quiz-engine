package engine.service;

import engine.dto.RegisterRequest;

public interface AuthService {

    void register(RegisterRequest request);
}
