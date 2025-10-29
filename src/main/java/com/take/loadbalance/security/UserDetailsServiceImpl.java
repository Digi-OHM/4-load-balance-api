package com.take.loadbalance.security;

import com.take.loadbalance.entity.MsUserEntity;
import com.take.loadbalance.repository.MsUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final MsUserRepository msUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        MsUserEntity userEntity = msUserRepository.findByUsernameAndIsDelete(username, 0)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ADMIN"));

        return UserDetailsImpl.builder()
                .id(userEntity.getId())
                .username(userEntity.getUsername())
                 .password(userEntity.getPassword())
                .firstName(userEntity.getFirstName())
                .lastName(userEntity.getLastName())
                .userCode(userEntity.getUserCode())
                .email(userEntity.getEmail())
                .authorities(authorities)
                .build();
    }
}
