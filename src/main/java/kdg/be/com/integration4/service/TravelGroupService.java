package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TravelGroupService {

    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository travelGroupMemberRepository;

    public TravelGroupService(TravelGroupRepository travelGroupRepository,
                              TravelGroupMemberRepository travelGroupMemberRepository) {
        this.travelGroupRepository = travelGroupRepository;
        this.travelGroupMemberRepository = travelGroupMemberRepository;
    }

    @Transactional(readOnly = true)
    public List<TravelGroup> getAllTravelGroups() {
        return travelGroupRepository.findAll();
    }

    @Transactional(readOnly = true)
    public TravelGroup getTravelGroupById(Long id) {
        return travelGroupRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Travel group not found."));
    }

    public TravelGroup createTravelGroup(TravelGroup travelGroup) {
        return travelGroupRepository.save(travelGroup);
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