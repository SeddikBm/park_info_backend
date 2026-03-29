package net.seddik.gestion_park_info_backend.security;

import lombok.SneakyThrows;
import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.exception.FunctionalUserNotFoundException;
import net.seddik.gestion_park_info_backend.exception.MaterialInStockException;
import net.seddik.gestion_park_info_backend.repositories.FunctionalUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.thymeleaf.util.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private FunctionalUserRepository functionalUserRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        FunctionalUser user = functionalUserRepository.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        GrantedAuthority authority =
                new SimpleGrantedAuthority(user.getFunction().name());

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.isEnabled(),   // 🔥 activation
                true,
                true,
                true,
                Collections.singletonList(authority)
        );
    }
}