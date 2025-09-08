package com.example.bus_management.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.bus_management.model.User;
import com.example.bus_management.repository.UserRepository;

/**
 * Custom UserDetailsService implementation for Spring Security.
 * This service bridges our custom User entity with Spring Security's
 * authentication and authorization framework.
 * 
 * Key responsibilities:
 * 1. Load user details from database by username (email)
 * 2. Convert custom User entity to Spring Security UserDetails
 * 3. Map user roles to Spring Security authorities
 * 4. Handle user account status (active/inactive)
 * 
 * This service is used by:
 * - Authentication providers during login
 * - JWT filter for user validation
 * - Authorization framework for role checking
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    /**
     * Repository for accessing user data from database
     */
    @Autowired
    private UserRepository userRepository;

    /**
     * Loads user details by username (email in our case).
     * This method is called by Spring Security during authentication
     * and by our JWT filter for token validation.
     * 
     * Process:
     * 1. Find user by email in database
     * 2. Check if user exists and is active
     * 3. Convert to Spring Security UserDetails
     * 4. Map roles to authorities
     * 
     * @param username The username (email) to load user details for
     * @return UserDetails object containing user information and authorities
     * @throws UsernameNotFoundException if user is not found or inactive
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Find user by email (username in our system)
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                    "User not found with email: " + username));

        // Check if user account is active
        // Inactive users cannot authenticate
        if (!user.isActive()) {
            throw new UsernameNotFoundException(
                "User account is inactive: " + username);
        }

        // Convert our User entity to Spring Security UserDetails
        return new CustomUserPrincipal(user);
    }

    /**
     * Custom UserDetails implementation that wraps our User entity.
     * This class adapts our User model to Spring Security's UserDetails interface,
     * providing authentication and authorization information.
     */
    public static class CustomUserPrincipal implements UserDetails {

        /**
         * The underlying User entity from our database
         */
        private final User user;

        /**
         * Constructor to wrap User entity
         * 
         * @param user The User entity to wrap
         */
        public CustomUserPrincipal(User user) {
            this.user = user;
        }

        /**
         * Returns the authorities (roles) granted to the user.
         * Converts our User.Role enum to Spring Security authorities.
         * 
         * Authority format: "ROLE_<role_name>"
         * Examples: ROLE_USER, ROLE_DRIVER, ROLE_MANAGER
         * 
         * @return Collection of granted authorities
         */
        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            List<GrantedAuthority> authorities = new ArrayList<>();
            
            // Convert user role to Spring Security authority format
            // Prefix with "ROLE_" as per Spring Security convention
            authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
            
            return authorities;
        }

        /**
         * Returns the password used to authenticate the user.
         * 
         * @return The user's hashed password
         */
        @Override
        public String getPassword() {
            return user.getPasswordHash();
        }

        /**
         * Returns the username used to authenticate the user.
         * In our system, email serves as the username.
         * 
         * @return The user's email address
         */
        @Override
        public String getUsername() {
            return user.getEmail();
        }

        /**
         * Indicates whether the user's account has expired.
         * Our system doesn't implement account expiration.
         * 
         * @return true (accounts don't expire)
         */
        @Override
        public boolean isAccountNonExpired() {
            return true;
        }

        /**
         * Indicates whether the user is locked or unlocked.
         * Our system doesn't implement account locking yet.
         * Future: Could implement based on failed login attempts.
         * 
         * @return true (accounts are not locked)
         */
        @Override
        public boolean isAccountNonLocked() {
            return true;
        }

        /**
         * Indicates whether the user's credentials have expired.
         * Our system doesn't implement credential expiration.
         * Future: Could implement password aging policies.
         * 
         * @return true (credentials don't expire)
         */
        @Override
        public boolean isCredentialsNonExpired() {
            return true;
        }

        /**
         * Indicates whether the user is enabled or disabled.
         * Maps to our User.isActive field.
         * 
         * @return true if user is active, false otherwise
         */
        @Override
        public boolean isEnabled() {
            return user.isActive();
        }

        /**
         * Provides access to the underlying User entity.
         * Useful for accessing additional user properties not in UserDetails.
         * 
         * @return The wrapped User entity
         */
        public User getUser() {
            return user;
        }

        /**
         * Override toString for better debugging and logging.
         * Don't include sensitive information like password.
         * 
         * @return String representation of user principal
         */
        @Override
        public String toString() {
            return "CustomUserPrincipal{" +
                    "username='" + getUsername() + '\'' +
                    ", role=" + user.getRole() +
                    ", enabled=" + isEnabled() +
                    '}';
        }
    }
}
