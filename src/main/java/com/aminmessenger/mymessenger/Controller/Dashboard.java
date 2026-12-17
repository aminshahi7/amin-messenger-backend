package com.aminmessenger.mymessenger.Controller;

import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.aminmessenger.mymessenger.Cookie.AuthCookieService;
import com.aminmessenger.mymessenger.Entity.User;
import com.aminmessenger.mymessenger.Jwt.JwtService;
import com.aminmessenger.mymessenger.Service.ContactService;
import com.aminmessenger.mymessenger.Service.UserService;
import com.aminmessenger.mymessenger.dto.ContactResponseDto;
import com.aminmessenger.mymessenger.dto.DashboardResponseDto;
import com.aminmessenger.mymessenger.dto.ProfileUpdateRequestDto;

@RestController
@RequestMapping("/dashboard")
public class Dashboard {

    private final UserService userService;
    private final ContactService contactService;
    private final JwtService jwtService;
    private final AuthCookieService authCookieService;

    public Dashboard(
            UserService userService,
            ContactService contactService,
            JwtService jwtService,
            AuthCookieService authCookieService) {
        this.userService = userService;
        this.contactService = contactService;
        this.jwtService = jwtService;
        this.authCookieService = authCookieService;
    }

    @GetMapping("")
    public ResponseEntity<DashboardResponseDto> getDashboard(Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName()).orElseThrow(
                () -> new RuntimeException("User not found")
        );

        return ResponseEntity.ok(toDashboardResponse(user));
    }

    @PutMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DashboardResponseDto> updateProfile(
            @Valid @RequestPart("profile") ProfileUpdateRequestDto profile,
            @RequestPart(value = "profilePicture", required = false) MultipartFile profilePicture,
            Authentication authentication) {
        User user = userService.updateProfile(authentication.getName(), profile, profilePicture);
        String refreshedToken = jwtService.generateToken(user.getEmail());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authCookieService.createCookie(refreshedToken).toString())
                .body(toDashboardResponse(user));
    }

    @PostMapping("/add-contact")
    public ResponseEntity<String> addContact(@RequestBody String email, Authentication authentication) {

        String userEmail = authentication.getName();
        User user = userService.getUserByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not Found"));

        User contact = userService.getUserByEmail(email).orElseThrow(() -> new RuntimeException("Contact not Found"));

        contactService.addContact(user.getId(), contact.getId());

        return ResponseEntity.ok("Added");
    }

    @DeleteMapping("/delete-contact")
    public ResponseEntity<String> deleteContact(@RequestBody String email, Authentication authentication) {

        String userEmail = authentication.getName();
        User user = userService.getUserByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not Found"));

        User contact = userService.getUserByEmail(email).orElseThrow(() -> new RuntimeException("Contact not Found"));

        contactService.removeContact(user.getId(), contact.getId());

        return ResponseEntity.ok("Deleted");
    }

    @GetMapping("/contacts")
    public ResponseEntity<Set<ContactResponseDto>> getAllContacts(
            Authentication authentication) {

        String email = authentication.getName();

        User user = userService.getUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Set<ContactResponseDto> contacts
                = userService.findAllContactByUserId(user.getId())
                        .stream()
                        .map(contact -> new ContactResponseDto(
                                contact.getId(),
                                contact.getFirstName(),
                                contact.getEmail(),
                                contact.getProfilePictureUrl()
                        ))
                        .collect(Collectors.toSet());

        return ResponseEntity.ok(contacts);

    }

    private DashboardResponseDto toDashboardResponse(User user) {
        return new DashboardResponseDto(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getProfilePictureUrl());
    }

}
