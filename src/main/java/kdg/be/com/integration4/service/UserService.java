package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.TravelGroupMember;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.UserRepository;
import kdg.be.com.integration4.security.AuthenticatedUserService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final TravelGroupMemberRepository travelGroupMemberRepository;

    public UserService(UserRepository userRepository,
                       AuthenticatedUserService authenticatedUserService,
                       TravelGroupMemberRepository travelGroupMemberRepository) {
        this.userRepository = userRepository;
        this.authenticatedUserService = authenticatedUserService;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User getCurrentUser() {
        return authenticatedUserService.getCurrentUser();
    }

    public List<TravelGroupMember> getCurrentUserTravelGroups() {
        User currentUser = authenticatedUserService.getCurrentUser();
        return travelGroupMemberRepository.findAllByUserIdWithTravelGroup(currentUser.getId());
    }
}