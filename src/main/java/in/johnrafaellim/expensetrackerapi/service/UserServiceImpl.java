package in.johnrafaellim.expensetrackerapi.service;

import in.johnrafaellim.expensetrackerapi.entity.User;
import in.johnrafaellim.expensetrackerapi.entity.UserModel;
import in.johnrafaellim.expensetrackerapi.exception.ItemAlreadyExistsException;
import in.johnrafaellim.expensetrackerapi.exception.ResourceNotFoundException;
import in.johnrafaellim.expensetrackerapi.repository.UserRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

import java.nio.file.attribute.UserPrincipalNotFoundException;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService{

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User createUser(UserModel uModel) {
        if (userRepo.existsByEmail(uModel.getEmail())) {
            throw new ItemAlreadyExistsException("User is already registered with email: " + uModel.getEmail());
        }

        User newUser = new User();
        BeanUtils.copyProperties(uModel, newUser);
        newUser.setPassword(passwordEncoder.encode(uModel.getPassword()));
        return userRepo.save(newUser);
    }

    @Override
    public User readUser() throws ResourceNotFoundException {
        Long userId = getLoggedInUser().getId();
        return userRepo.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found for the id: " + userId));
    }

    @Override
    public User updateUser(User userUpdates) throws ResourceNotFoundException {
        User existingUser = readUser();

        Optional.ofNullable(userUpdates.getName()).ifPresent(existingUser::setName);
        Optional.ofNullable(userUpdates.getEmail()).ifPresent(existingUser::setEmail);
        Optional.ofNullable(userUpdates.getPassword())
                .ifPresent(rawPassword -> existingUser.setPassword(passwordEncoder.encode(rawPassword)));
        Optional.ofNullable(userUpdates.getAge()).ifPresent(existingUser::setAge);

        return userRepo.save(existingUser);
    }

    @Override
    public void deleteUser() {
        User user = readUser();
        userRepo.delete(user);
    }

    @Override
    public User getLoggedInUser() {
        Authentication authentication =  SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AuthenticationCredentialsNotFoundException("No authenticated user found");
        }

        String email = authentication.getName();

        return userRepo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found for the email: " + email));
    }

}
