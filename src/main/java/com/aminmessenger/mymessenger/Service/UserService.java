package com.aminmessenger.mymessenger.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.aminmessenger.mymessenger.Entity.User;
import com.aminmessenger.mymessenger.Repository.UserRepository;
import com.aminmessenger.mymessenger.dto.ProfileUpdateRequestDto;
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

    public User updateProfile(
            String currentEmail,
            ProfileUpdateRequestDto request,
            MultipartFile profilePicture) {
        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found."));

        String username = request.username().trim();
        String firstName = request.firstName().trim();
        String lastName = request.lastName().trim();
        String email = request.email().trim();

        if (!user.getUsername().equals(username) && userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "That username is already in use.");
        }
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "That email address is already in use.");
        }

        String previousProfilePictureUrl = user.getProfilePictureUrl();
        String updatedProfilePictureUrl = previousProfilePictureUrl;
        if (profilePicture != null && !profilePicture.isEmpty()) {
            updatedProfilePictureUrl = cloudinaryService.uploadProfilePicture(profilePicture);
        }

        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setProfilePictureUrl(updatedProfilePictureUrl);

        User updatedUser;
        try {
            updatedUser = userRepository.saveAndFlush(user);
        } catch (RuntimeException saveError) {
            if (!Objects.equals(previousProfilePictureUrl, updatedProfilePictureUrl)) {
                try {
                    cloudinaryService.deleteProfilePicture(updatedProfilePictureUrl);
                } catch (RuntimeException cleanupError) {
                    saveError.addSuppressed(cleanupError);
                }
            }
            throw saveError;
        }

        if (!Objects.equals(previousProfilePictureUrl, updatedProfilePictureUrl)) {
            cloudinaryService.deleteProfilePicture(previousProfilePictureUrl);
        }

        return updatedUser;
    }

    public Optional<User> getUserByEmail(String email){
        return userRepository.findByEmail(email);
    }

    public Set<User> findAllContactByUserId(Long userId){
        return userRepository.findAllContactByUserId(userId);
    }

}
