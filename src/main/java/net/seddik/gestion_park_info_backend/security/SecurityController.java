package net.seddik.gestion_park_info_backend.security;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.seddik.gestion_park_info_backend.dtos.ActivateRequest;
import net.seddik.gestion_park_info_backend.dtos.LoginRequest;
import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.repositories.FunctionalUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
@Slf4j
public class SecurityController {

    private AuthenticationManager authenticationManager;
    private JwtEncoder jwtEncoder;
    private FunctionalUserRepository functionalUserRepository;
    private PasswordEncoder passwordEncoder;

    @GetMapping("/profile")
    public Authentication authentication(Authentication authentication){
        return authentication;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest loginRequest) {

        // ✅ throw pas return
        FunctionalUser user = functionalUserRepository.findByEmail(loginRequest.getEmail());
        log.info("User found: {}", user);
        if(user == null){
            log.info("User not found → throwing 404");
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé");
        }
        log.info("User enabled: {}", user.isEnabled());
        if (!user.isEnabled()) {
            log.info("User disabled → throwing 403");
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Compte inactif");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            Instant instant = Instant.now();
            String scope = user.getFunction().name();

            JwtClaimsSet jwtClaimsSet = JwtClaimsSet.builder()
                    .issuedAt(instant)
                    .expiresAt(instant.plus(2, ChronoUnit.HOURS))
                    .subject(user.getEmail())
                    .claim("scope", scope)
                    .build();

            String jwt = jwtEncoder.encode(
                    JwtEncoderParameters.from(
                            JwsHeader.with(MacAlgorithm.HS512).build(),
                            jwtClaimsSet
                    )
            ).getTokenValue();

            return Map.of("access-token", jwt);

        } catch (DisabledException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Compte inactif");
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Mot de passe incorrect");
        }
    }

    @PostMapping("/activate")
    public Map<String,String> activate(@RequestBody ActivateRequest request) {

        FunctionalUser user = functionalUserRepository.findByEmail(request.getEmail());
        if(user == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé");
        }
        if (user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Compte déjà activé");
        }
        if (!request.getPassword().equals(request.getPasswordConfirmation())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les mots de passe ne correspondent pas");
        }
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);

        functionalUserRepository.save(user);

        return Map.of("message", "Compte activé avec succès");
    }

    @PostMapping("/forgot-password")
    public Map<String,String> forgotPassword(@RequestBody ActivateRequest request) {

        FunctionalUser user = functionalUserRepository.findByEmail(request.getEmail());
        if(user == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé");
        }
        if (!user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Compte non activé");
        }

        if (!request.getPassword().equals(request.getPasswordConfirmation())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les mots de passe ne correspondent pas");
        }

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        functionalUserRepository.save(user);

        return Map.of("message", "Mot de passe réinitialisé avec succès");
    }
}
