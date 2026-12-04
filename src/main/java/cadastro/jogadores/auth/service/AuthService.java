package cadastro.jogadores.auth.service;

import cadastro.jogadores.auth.observability.AuthMetrics;
import cadastro.jogadores.common.config.secutity.TokenConfig;
import cadastro.jogadores.auth.dto.request.LoginRequest;
import cadastro.jogadores.auth.dto.request.RegisterUserRequest;
import cadastro.jogadores.auth.dto.response.LoginResponse;
import cadastro.jogadores.auth.dto.response.RegisterUserResponse;
import cadastro.jogadores.common.loggin.logger.AuditLogger;
import cadastro.jogadores.auth.domain.authentication.Role;
import cadastro.jogadores.auth.domain.authentication.User;
import cadastro.jogadores.auth.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenConfig tokenConfig;
    private final AuthMetrics authMetric;
    private final AuditLogger auditLogger;


    public AuthService( UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                        TokenConfig tokenConfig, AuthMetrics authMetric, AuditLogger auditLogger) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenConfig = tokenConfig;
        this.authMetric = authMetric;
        this.auditLogger = auditLogger;
    }

    public LoginResponse Login (LoginRequest request ){

        UsernamePasswordAuthenticationToken userAndPass = new UsernamePasswordAuthenticationToken(request.email(), request.password());
        Authentication authentication = authenticationManager.authenticate(userAndPass);

        User user = (User) authentication.getPrincipal();
        String token = tokenConfig.generateToken(user);

        auditLogger.logLogin(user.getId(), user.getEmail(),user.getRoles().toString());
        return new LoginResponse(token);

    }

    public RegisterUserResponse Register(RegisterUserRequest request) {

        User newUser = new User();
        newUser.setPassword(passwordEncoder.encode(request.password()));
        newUser.setEmail(request.email());
        newUser.setName(request.name());
        newUser.setRoles(request.role() != null? Set.of(request.role()) : Set.of(Role.ROLE_USER) );

        authMetric.medirAutenticacao(() -> userRepository.save(newUser));
        authMetric.incrementarAutenticacoesCriadas();

        return new RegisterUserResponse(newUser.getName(), newUser.getEmail());

    }
}