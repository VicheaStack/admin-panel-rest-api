package com.example.AdminPanel.mapper;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.AdminPanel.DTO.UserDTO;
import com.example.AdminPanel.data.UserEntity;

public class UserMapper {

	public static UserDTO toDTO(UserEntity userEntity) {
		if (userEntity == null) {
			return null;
		}

		UserDTO dto = new UserDTO();
		dto.setUsername(userEntity.getUsername());
		dto.setPassword(userEntity.getPassword());
		dto.setAuthorities(userEntity.getAuthorities());

		return dto;
	}

	public static UserEntity toEntity(UserDTO userDTO, PasswordEncoder encode) {
		if (userDTO == null) {
			return null;
		}

		UserEntity entity = new UserEntity();
		entity.setUsername(userDTO.getUsername());
		entity.setPassword(encode.encode(userDTO.getPassword()));
		entity.setAuthorities(userDTO.getAuthorities());

		return entity;
	}
}
