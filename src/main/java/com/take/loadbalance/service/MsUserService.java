package com.take.loadbalance.service;

import com.take.loadbalance.dto.login.LdapDTO;
import com.take.loadbalance.entity.MsUserEntity;
import com.take.loadbalance.repository.MsUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class MsUserService {
    private final MsUserRepository msUserRepository;


    public void createUserByLdap(LdapDTO ldapDTO){
        Optional<MsUserEntity> user = msUserRepository.findByUsername(ldapDTO.getUsername());

        if(user.isPresent()){
            MsUserEntity existingUser = user.get();
            existingUser.setIsDelete(0);
            msUserRepository.save(existingUser);
        } else {
            MsUserEntity userCreate = new MsUserEntity();
            userCreate.setUserCode(String.format("U%03d", msUserRepository.findLastId() + 1));
            userCreate.setEmail(ldapDTO.getEmail());
            userCreate.setUsername(ldapDTO.getUsername());
            userCreate.setPassword(ldapDTO.getPassword());
            userCreate.setFirstName(ldapDTO.getFirstName());
            userCreate.setLastName(ldapDTO.getLastName());
            userCreate.setCreateBy("system ldap");
            userCreate.setIsDelete(0);
            msUserRepository.save(userCreate);
        }
    }
}
