package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TravelGroupService {
    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;
    private final UserRepository userRepository;

    public TravelGroupService(TravelGroupRepository travelGroupRepository,
                              TravelGroupMemberRepository travelGroupMemberRepository,
                              UserRepository userRepository) {
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
        this.userRepository = userRepository;
    }

    public List<TravelGroup> getAllTravelGroups() {
        return travelGroupRepository.findAll();
    }

    public TravelGroup getTravelGroupById(Long id) {
        return travelGroupRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Travel group not found."));
    }


    @Transactional
    public void deleteTravelGroup(Long id) {
        if (!travelGroupRepository.existsById(id)) {
            throw new IllegalArgumentException("Travel group not found.");
        }

        travelGroupMemberRepository.deleteByTravelGroupId(id);
        travelGroupRepository.deleteById(id);
    }
}