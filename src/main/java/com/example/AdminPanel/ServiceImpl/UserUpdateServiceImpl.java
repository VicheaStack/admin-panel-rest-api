package com.example.AdminPanel.ServiceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.AdminPanel.Repository.UserRepository;
import com.example.AdminPanel.data.UserEntity;

@Service
public class UserUpdateServiceImpl {

	private final UserRepository userRepo;
	private final PasswordEncoder encoder;

	@Autowired
	public UserUpdateServiceImpl(UserRepository userRepo, PasswordEncoder encoder) {
		this.userRepo = userRepo;
		this.encoder = encoder;
	}

	public UserEntity updateEntity(String name, UserEntity entity) {
		UserEntity existing = userRepo.findByUsername(name)
				.orElseThrow(() -> new UsernameNotFoundException("username not found " + name));

		existing.setUsername(entity.getUsername());

		if (entity.getPassword() != null && !entity.getPassword().isEmpty()) {
			existing.setPassword(encoder.encode(entity.getPassword()));
		}

		existing.setAuthorities(entity.getAuthorities());
		
		return userRepo.save(existing);
	}

}
