package com.aminmessenger.mymessenger.Service;

import java.util.Optional;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.aminmessenger.mymessenger.Entity.User;
import com.aminmessenger.mymessenger.Repository.UserRepository;
import com.aminmessenger.mymessenger.dto.SignUpUserRequestDto;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
            CloudinaryService cloudinaryService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.cloudinaryService = cloudinaryService;
    }

    public String hashPassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    public User save(SignUpUserRequestDto reqDto) {
        return save(reqDto, null);
    }

    public User save(SignUpUserRequestDto reqDto, MultipartFile profilePicture) {

        if (userRepository.existsByEmail(reqDto.getEmail())) {
            throw new RuntimeException("Diese Email existiert schon");
        }

        User user = new User();
        user.setFirstName(reqDto.getFirstName());
        user.setLastName(reqDto.getLastName());
        user.setUsername(reqDto.getUsername());
        user.setEmail(reqDto.getEmail());
        user.setPassword(hashPassword(reqDto.getPassword()));
        user.setProfilePictureUrl(cloudinaryService.uploadProfilePicture(profilePicture));

        userRepository.save(user);

        return user;
    }

    public Optional<User> getUserByEmail(String email){
        return userRepository.findByEmail(email);
    }

    public Set<User> findAllContactByUserId(Long userId){
        return userRepository.findAllContactByUserId(userId);
    }

}
