package com.datngoc.wms.service;

import java.util.Set;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.datngoc.wms.dto.request.LoginRequestDTO;
import com.datngoc.wms.dto.request.RefreshTokenRequestDTO;
import com.datngoc.wms.dto.request.RegisterRequestDTO;
import com.datngoc.wms.dto.response.AdminUserResponseDTO;
import com.datngoc.wms.dto.response.LoginResponseDTO;
import com.datngoc.wms.dto.response.RegisterResponseDTO;
import com.datngoc.wms.entity.RefreshToken;
import com.datngoc.wms.entity.Role;
import com.datngoc.wms.entity.User;
import com.datngoc.wms.exception.BusinessException;
import com.datngoc.wms.exception.ErrorCode;
import com.datngoc.wms.mapper.RegisterMapper;
import com.datngoc.wms.mapper.UserMapper;
import com.datngoc.wms.repository.RoleRepository;
import com.datngoc.wms.repository.UserRepository;
import com.datngoc.wms.security.JwtUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final RegisterMapper registerMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public LoginResponseDTO login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        String accessToken = jwtUtils.generateToken(authentication);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return new LoginResponseDTO(accessToken, refreshToken.getToken(), user.getUsername());
    }

    @Transactional
    public LoginResponseDTO refreshToken(RefreshTokenRequestDTO request) {
        RefreshToken rotated = refreshTokenService.verifyAndRotate(request.getRefreshToken());
        User user = rotated.getUser();
        String newAccessToken = jwtUtils.generateTokenFromUsername(user.getUsername());
        return new LoginResponseDTO(newAccessToken, rotated.getToken(), user.getUsername());
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
    }

    @Transactional(readOnly = true)
    public AdminUserResponseDTO getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toDto(user);
    }

    @Transactional
    public RegisterResponseDTO register(RegisterRequestDTO registerRequestDTO) {
        boolean isExist = userRepository.findByUsername(registerRequestDTO.getUsername()).isPresent();
        if (isExist) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS, registerRequestDTO.getUsername());
        }
        Role roleUser = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new BusinessException(ErrorCode.ROLE_NOT_FOUND));
        User user = registerMapper.toEntity(registerRequestDTO);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActive(true);
        user.setRoles(Set.of(roleUser));
        return registerMapper.toDto(userRepository.save(user));
    }
}
