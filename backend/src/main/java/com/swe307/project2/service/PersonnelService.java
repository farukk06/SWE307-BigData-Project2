
package com.swe307.project2.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swe307.project2.dto.PersonnelResponse;
import com.swe307.project2.dto.PersonnelUpdateRequest;
import com.swe307.project2.repository.PersonnelRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class PersonnelService {

    private static final Logger logger =
            LoggerFactory.getLogger(PersonnelService.class);

    private static final String CACHE_KEY =
            "swe307:personnel:all";

    private static final String PENDING_KEY =
            "swe307:personnel:pending";

    private final PersonnelRepository personnelRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public PersonnelService(
            PersonnelRepository personnelRepository,
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper
    ) {
        this.personnelRepository = personnelRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public List<PersonnelResponse> getAllPersonnel() {
        List<PersonnelResponse> personnel = loadBasePersonnel();

        // Overlay updates that have not yet reached MySQL.
        Map<Object, Object> pending =
                redisTemplate.opsForHash().entries(PENDING_KEY);

        if (pending.isEmpty()) {
            return personnel;
        }

        logger.info(
                "Applying {} pending Redis updates",
                pending.size()
        );

        return personnel.stream().map(employee -> {
            Object json = pending.get(
                    employee.employeeNumber().toString()
            );

            if (json == null) {
                return employee;
            }

            try {
                PersonnelUpdateRequest update =
                        objectMapper.readValue(
                                json.toString(),
                                PersonnelUpdateRequest.class
                        );

                return new PersonnelResponse(
                        employee.employeeNumber(),
                        employee.employeeName(),
                        employee.job(),
                        employee.managerName(),
                        update.salary(),
                        update.commission(),
                        employee.departmentName()
                );

            } catch (Exception e) {
                logger.error(
                        "Invalid pending update for employee {}",
                        employee.employeeNumber(),
                        e
                );
                throw new IllegalStateException(
                        "Cannot read pending personnel update",
                        e
                );
            }
        }).toList();
    }

    private List<PersonnelResponse> loadBasePersonnel() {
        try {
            String cachedData =
                    redisTemplate.opsForValue().get(CACHE_KEY);

            if (cachedData != null) {
                logger.info("CACHE HIT - Redis");

                return objectMapper.readValue(
                        cachedData,
                        new TypeReference<List<PersonnelResponse>>() {}
                );
            }

            logger.info("CACHE MISS - MySQL");

        } catch (Exception e) {
            logger.warn("Cache read failed: {}", e.getMessage());
        }

        List<PersonnelResponse> personnel =
                personnelRepository.findAll();

        try {
            String json =
                    objectMapper.writeValueAsString(personnel);

            redisTemplate.opsForValue().set(
                    CACHE_KEY,
                    json,
                    Duration.ofMinutes(10)
            );

        } catch (Exception e) {
            logger.warn("Cache write failed: {}", e.getMessage());
        }

        return personnel;
    }
}
