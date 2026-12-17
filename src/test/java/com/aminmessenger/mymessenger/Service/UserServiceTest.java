package com.aminmessenger.mymessenger.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import com.aminmessenger.mymessenger.Entity.User;
import com.aminmessenger.mymessenger.Repository.UserRepository;
import com.aminmessenger.mymessenger.dto.ProfileUpdateRequestDto;

class UserServiceTest {

    @Test
    void replacesProfilePictureOnlyAfterSavingTheNewProfile() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        CloudinaryService cloudinaryService = mock(CloudinaryService.class);
        UserService userService = new UserService(userRepository, passwordEncoder, cloudinaryService);

        User user = new User();
        user.setUsername("old-name");
        user.setFirstName("Old");
        user.setLastName("Name");
        user.setEmail("old@example.com");
        user.setProfilePictureUrl("https://res.cloudinary.com/demo/image/upload/v123/old-picture.jpg");

        MultipartFile newPicture = mock(MultipartFile.class);
        String oldPictureUrl = user.getProfilePictureUrl();
        String newPictureUrl = "https://res.cloudinary.com/demo/image/upload/v456/new-picture.jpg";

        when(userRepository.findByEmail("old@example.com")).thenReturn(Optional.of(user));
        when(userRepository.existsByUsername("new-name")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(newPicture.isEmpty()).thenReturn(false);
        when(cloudinaryService.uploadProfilePicture(newPicture)).thenReturn(newPictureUrl);
        when(userRepository.saveAndFlush(user)).thenReturn(user);

        User updatedUser = userService.updateProfile(
                "old@example.com",
                new ProfileUpdateRequestDto("new-name", "New", "Name", "new@example.com"),
                newPicture);

        assertEquals("new-name", updatedUser.getUsername());
        assertEquals("new@example.com", updatedUser.getEmail());
        assertEquals(newPictureUrl, updatedUser.getProfilePictureUrl());

        InOrder saveThenDelete = inOrder(userRepository, cloudinaryService);
        saveThenDelete.verify(userRepository).saveAndFlush(user);
        saveThenDelete.verify(cloudinaryService).deleteProfilePicture(oldPictureUrl);
    }
}
