package com.ahmadrezagh671.JwtTestProject.security;

import com.ahmadrezagh671.JwtTestProject.models.MyUser;
import com.ahmadrezagh671.JwtTestProject.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        MyUser user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        return new MyUserDetails(user);
    }

    public MyUserDetails loadUserById(String id, String sessionRef) throws UsernameNotFoundException {
        MyUser user = userRepository.findById(new ObjectId(id))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return new MyUserDetails(user, sessionRef);
    }

}
