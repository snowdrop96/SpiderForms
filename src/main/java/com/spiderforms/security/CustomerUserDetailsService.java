package com.spiderforms.security;

import com.spiderforms.entity.User;
import com.spiderforms.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomerUserDetailsService  implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomerUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String loginId)
    throws UsernameNotFoundException {
        // Implement the logic to load user details by username
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow( () ->
                        new UsernameNotFoundException("User not found with loginId: " + loginId));
        return new CustomerUserDetails(user);
    }
}
