package com.example.AdminPanel.ServiceImpl;

import java.util.Collection;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.AdminPanel.Repository.UserRepository;
import com.example.AdminPanel.data.UserEntity;

public class CustomerUserDetailsService implements UserDetailsService {

	private UserRepository userRepo;

	public CustomerUserDetailsService(UserRepository userRepo) {
		this.userRepo = userRepo;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		UserEntity user = userRepo.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

		return org.springframework.security.core.userdetails.User.builder().username(user.getUsername())
				.password(user.getPassword()).authorities(getAuthorities(user.getAuthorities())).build();
	}

	private Collection<? extends GrantedAuthority> getAuthorities(Collection<String> authorities) {
		return authorities.stream()
				.map(role -> new SimpleGrantedAuthority(role.startsWith("ROLE_") ? role : "ROLE_" + role))
				.collect(Collectors.toSet());
	}

}
