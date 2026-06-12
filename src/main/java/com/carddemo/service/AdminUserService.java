package com.carddemo.service;

import com.carddemo.model.dto.PageResponse;
import com.carddemo.model.dto.UserCreateRequest;
import com.carddemo.model.dto.UserResponse;
import com.carddemo.model.dto.UserUpdateRequest;
import com.carddemo.model.entity.User;
import com.carddemo.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Replaces COUSR00C (list, 695 lines), COUSR01C (add, 299 lines),
 * COUSR02C (update, 414 lines), and COUSR03C (delete, 359 lines).
 *
 * <p>All four programs operate on the USRSEC VSAM file with different
 * CICS file operations:
 * <ul>
 *   <li>COUSR00C: STARTBR/READNEXT/ENDBR — paginated user listing.
 *       10 users per page, PF7/PF8 for navigation, selection via 'S' marker.</li>
 *   <li>COUSR01C: WRITE — add new user. Validates all fields non-empty,
 *       checks for duplicate via READ (RESP=0 means exists). Fields:
 *       first name, last name, user ID, password, type (A/U).</li>
 *   <li>COUSR02C: READ for UPDATE + REWRITE — update existing user.
 *       Pre-loads user from commarea selection (CDEMO-CU02-USR-SELECTED).
 *       Validates modified fields, tracks change via USR-MODIFIED flag.</li>
 *   <li>COUSR03C: READ + DELETE — delete user. Pre-loads user,
 *       confirms deletion, then DELETE USRSEC.</li>
 * </ul>
 *
 * <p>Admin-only access enforced by COADM01C menu (CDEMO-USRTYP-ADMIN check)
 * — replaced by ROLE_ADMIN Spring Security constraint.
 */
@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> listUsers(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("userId").ascending());
        Page<User> userPage;

        if (userId != null && !userId.isBlank()) {
            userPage = userRepository.findByUserIdGreaterThanEqualOrderByUserIdAsc(
                    userId.toUpperCase(), pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }

        return new PageResponse<>(
                userPage.getContent().stream().map(this::toUserResponse).toList(),
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalElements(),
                userPage.getTotalPages(),
                userPage.hasNext()
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(String userId) {
        User user = userRepository.findById(userId.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found: " + userId));
        return toUserResponse(user);
    }

    @Transactional
    public UserResponse addUser(UserCreateRequest request) {
        String userId = request.userId().toUpperCase();

        if (userRepository.existsById(userId)) {
            throw new IllegalStateException("User already exists: " + userId);
        }

        String typeCode = "ADMIN".equals(request.userType()) ? "A" : "U";

        User user = new User(
                userId,
                request.firstName(),
                request.lastName(),
                request.password().toUpperCase(),
                typeCode
        );
        userRepository.save(user);
        return toUserResponse(user);
    }

    @Transactional
    public UserResponse updateUser(String userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found: " + userId));

        if (request.firstName() != null && !request.firstName().isBlank()) {
            user.setFirstName(request.firstName());
        }
        if (request.lastName() != null && !request.lastName().isBlank()) {
            user.setLastName(request.lastName());
        }
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(request.password().toUpperCase());
        }
        if (request.userType() != null) {
            user.setUserType("ADMIN".equals(request.userType()) ? "A" : "U");
        }

        userRepository.save(user);
        return toUserResponse(user);
    }

    @Transactional
    public void deleteUser(String userId) {
        if (!userRepository.existsById(userId.toUpperCase())) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        userRepository.deleteById(userId.toUpperCase());
    }

    private UserResponse toUserResponse(User user) {
        String typeDisplay = "A".equals(user.getUserType()) ? "ADMIN" : "USER";
        return new UserResponse(
                user.getUserId().trim(),
                user.getFirstName().trim(),
                user.getLastName().trim(),
                typeDisplay
        );
    }
}
