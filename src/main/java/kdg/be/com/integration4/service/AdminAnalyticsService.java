package kdg.be.com.integration4.service;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.enums.TransportType;
import kdg.be.com.integration4.repository.TravelGroupMemberRepository;
import kdg.be.com.integration4.repository.TravelGroupRepository;
import kdg.be.com.integration4.webapi.dto.analytics.AdminAnalyticsDto;
import kdg.be.com.integration4.webapi.dto.analytics.Co2OverTimeDto;
import kdg.be.com.integration4.webapi.dto.analytics.Co2PerActivityDto;
import kdg.be.com.integration4.webapi.dto.analytics.Co2PerUserDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AdminAnalyticsService {

    private final TravelGroupRepository travelGroupRepository;
    private final TravelGroupMemberRepository memberRepository;

    public AdminAnalyticsService(TravelGroupRepository travelGroupRepository,
                                 TravelGroupMemberRepository memberRepository) {
        this.travelGroupRepository = travelGroupRepository;
        this.memberRepository = memberRepository;
    }

    public AdminAnalyticsDto getAnalytics(String period) {

        List<TravelGroup> groups = travelGroupRepository.findAllForAnalytics();

        groups = groups.stream()
                .filter(g -> g.getCreatedAt() != null)
                .toList();

        Map<TransportType, Integer> counter = new HashMap<>();

        for (TravelGroup g : groups) {
            counter.put(g.getTransportType(),
                    counter.getOrDefault(g.getTransportType(), 0) + 1);
        }

        String mostPopular = counter.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey().name())
                .orElse("NONE");

        String leastPopular = counter.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(e -> e.getKey().name())
                .orElse("NONE");

        int totalMembers = 0;

        for (TravelGroup g : groups) {
            totalMembers += g.getParticipants() != null
                    ? g.getParticipants().size()
                    : 0;
        }

        double avgSize = groups.isEmpty() ? 0 : (double) totalMembers / groups.size();

        double totalSaved = groups.stream()
                .filter(g -> g.getRoute() != null)
                .mapToDouble(g -> {
                    Double saved = g.getRoute().getSavedEmissionKg();
                    return saved != null ? saved : 0.0;
                })
                .sum();

        return new AdminAnalyticsDto(
                mostPopular,
                leastPopular,
                avgSize,
                totalSaved,
                getMostPopularActivity(groups),
                getPeakTime(groups)
        );
    }

    public List<Co2OverTimeDto> getCo2OverTime(String period) {

        List<TravelGroup> groups = travelGroupRepository.findAllForAnalytics();

        Map<String, double[]> co2Map = new HashMap<>();
        Map<String, int[]> metaMap = new HashMap<>();

        for (TravelGroup g : groups) {
            if (g.getRoute() == null || g.getCreatedAt() == null) continue;

            String key = getTimeKey(g.getCreatedAt(), period);

            co2Map.putIfAbsent(key, new double[]{0.0, 0.0});
            metaMap.putIfAbsent(key, new int[]{0, 0});

            Double baseline = g.getRoute().getBaselineEmissionKg();
            Double actual = g.getRoute().getActualEmissionKg();

            co2Map.get(key)[0] += (baseline != null ? baseline : 0.0);
            co2Map.get(key)[1] += (actual != null ? actual : 0.0);

            metaMap.get(key)[0] += 1;

            int users = g.getParticipants() != null ? g.getParticipants().size() : 0;
            metaMap.get(key)[1] += users;
        }

        return co2Map.entrySet().stream()
                .map(e -> new Co2OverTimeDto(
                        e.getKey(),
                        e.getValue()[0],
                        e.getValue()[1],
                        metaMap.get(e.getKey())[0],
                        metaMap.get(e.getKey())[1]
                ))
                .sorted((a, b) -> a.period().compareTo(b.period()))
                .toList();
    }

    private String getTimeKey(LocalDateTime date, String period) {
        switch (period.toUpperCase()) {
            case "DAILY":
                return date.toLocalDate().toString();
            case "QUARTERLY":
                int q = (date.getMonthValue() - 1) / 3 + 1;
                return date.getYear() + "-Q" + q;
            case "MONTHLY":
            default:
                return date.getYear() + "-" +
                        String.format("%02d", date.getMonthValue());
        }
    }

    public String getMostPopularActivity(List<TravelGroup> groups) {

        Map<String, Integer> counter = new HashMap<>();

        for (TravelGroup g : groups) {
            if (g.getActivity() != null) {
                String name = g.getActivity().getTitle();
                counter.put(name, counter.getOrDefault(name, 0) + 1);
            }
        }

        return counter.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("NONE");
    }

    public String getMostEcoFriendlyActivity(List<TravelGroup> groups) {

        Map<String, Double> map = new HashMap<>();

        for (TravelGroup g : groups) {
            if (g.getActivity() == null || g.getRoute() == null) continue;

            String name = g.getActivity().getTitle();
            Double saved = g.getRoute().getSavedEmissionKg();

            map.put(name,
                    map.getOrDefault(name, 0.0)
                            + (saved != null ? saved : 0.0)
            );
        }

        return map.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("NONE");
    }

    public String getPeakTime(List<TravelGroup> groups) {

        int daytime = 0;
        int evening = 0;

        for (TravelGroup g : groups) {
            if (g.getActivity() == null || g.getActivity().getStartTime() == null) continue;

            int hour = g.getActivity().getStartTime().getHour();

            if (hour < 12) daytime++;
            else evening++;
        }

        return daytime > evening ? "DAYTIME" : "EVENING";
    }

    public List<Co2PerActivityDto> getCo2PerActivity(List<TravelGroup> groups) {

        Map<String, Double> map = new HashMap<>();

        for (TravelGroup g : groups) {
            if (g.getActivity() == null || g.getRoute() == null) continue;

            String name = g.getActivity().getTitle();
            Double saved = g.getRoute().getSavedEmissionKg();

            map.put(name,
                    map.getOrDefault(name, 0.0)
                            + (saved != null ? saved : 0.0)
            );
        }

        return map.entrySet().stream()
                .map(e -> new Co2PerActivityDto(e.getKey(), e.getValue()))
                .sorted((a, b) -> Double.compare(b.totalSavedKg(), a.totalSavedKg()))
                .toList();
    }

    public List<Co2PerUserDto> getCo2PerUser(List<TravelGroup> groups) {

        Map<Long, Double> map = new HashMap<>();
        Map<Long, String> names = new HashMap<>();

        for (TravelGroup g : groups) {
            if (g.getRoute() == null || g.getParticipants() == null || g.getParticipants().isEmpty()) continue;

            Double saved = g.getRoute().getSavedEmissionKg();
            double totalSaved = saved != null ? saved : 0.0;

            int participantsCount = g.getParticipants().size();
            double perUser = totalSaved / participantsCount;

            for (var member : g.getParticipants()) {

                Long userId = member.getUser().getId();
                String name = member.getUser().getFirstName() + " " +
                        member.getUser().getLastName();

                map.put(userId, map.getOrDefault(userId, 0.0) + perUser);
                names.putIfAbsent(userId, name);
            }
        }

        return map.entrySet().stream()
                .map(e -> new Co2PerUserDto(
                        e.getKey(),
                        names.get(e.getKey()),
                        e.getValue()
                ))
                .sorted((a, b) -> Double.compare(b.totalSavedKg(), a.totalSavedKg()))
                .toList();
    }

    public List<TravelGroup> getAllGroups() {
        return travelGroupRepository.findAllForAnalytics();
    }
}