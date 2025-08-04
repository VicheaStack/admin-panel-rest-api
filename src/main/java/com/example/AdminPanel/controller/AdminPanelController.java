package com.example.AdminPanel.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AdminPanel.DTO.UserDTO;
import com.example.AdminPanel.Repository.UserRepository;
import com.example.AdminPanel.ServiceImpl.UserUpdateServiceImpl;
import com.example.AdminPanel.data.UserEntity;
import com.example.AdminPanel.mapper.UserMapper;

@RestController
@RequestMapping("/api/user")
public class AdminPanelController {

	private static final Logger logger = LoggerFactory.getLogger(AdminPanelController.class);

	private final UserUpdateServiceImpl updateData;
	private final UserRepository userRepository;
	private final PasswordEncoder encoder;

	public AdminPanelController(UserRepository userRepository, UserUpdateServiceImpl updateData,
			PasswordEncoder encoder) {
		this.userRepository = userRepository;
		this.updateData = updateData;
		this.encoder = encoder;
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("create")
	public ResponseEntity<?> createUser(@RequestBody UserDTO dto) {
		if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
			logger.info("User {} already exists", dto.getUsername());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User already exists");
		}
		UserEntity user = UserMapper.toEntity(dto, encoder);
		UserEntity saved = userRepository.save(user);
		UserDTO response = UserMapper.toDTO(saved);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("update/{name}")
	public ResponseEntity<?> updateUser(@PathVariable String name, @RequestBody UserDTO dto) {
		try {
			UserEntity entity2 = UserMapper.toEntity(dto, encoder);
			UserEntity updateEntity = updateData.updateEntity(name, entity2);
			UserDTO dto2 = UserMapper.toDTO(updateEntity);
			logger.info("Updating user: {}", dto2);
			return ResponseEntity.ok(dto2);
		} catch (UsernameNotFoundException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/find/{name}")
	public ResponseEntity<?> findUser(@PathVariable String name) {
		return userRepository.findByUsername(name).map(user -> {
			return ResponseEntity.ok("find user: " + name);
		}).orElseGet(() -> {
			logger.warn("User {} not found" + name);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("user not found ");
		});
	}


	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/delete/{username}")
	public ResponseEntity<?> deleteEntity(@PathVariable("username") String name) {
		return userRepository.findByUsername(name).map(user -> {
			userRepository.delete(user);
			logger.info("User {} deleted" + name);
			return ResponseEntity.ok("Delete user: " + name);
		}).orElseGet(() -> {
			logger.warn("User {} not found for deletion" + name);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("user not found ");
		});
	}

}
