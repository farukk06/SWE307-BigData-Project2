
package com.swe307.project2.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swe307.project2.dto.PersonnelUpdateRequest;
import com.swe307.project2.repository.PersonnelRepository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PersonnelUpdateService {

    public static final String PENDING_KEY =
            "swe307:personnel:pending";

    private static final String CACHE_KEY =
            "swe307:personnel:all";

    private final PersonnelRepository personnelRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public PersonnelUpdateService(
            PersonnelRepository personnelRepository,
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper
    ) {
        this.personnelRepository = personnelRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void updatePersonnel(
            Integer employeeNumber,
            PersonnelUpdateRequest request
    ) {
        if (!personnelRepository.existsByEmployeeNumber(employeeNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Employee not found"
            );
        }

        try {
            String json = objectMapper.writeValueAsString(request);

            // Pending updates are stored without TTL.
            redisTemplate.opsForHash().put(
                    PENDING_KEY,
                    employeeNumber.toString(),
                    json
            );

            // Invalidate the old personnel list cache.
            redisTemplate.delete(CACHE_KEY);

        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Cannot serialize personnel update",
                    e
            );
        }
    }

    public java.util.Set<String> getPendingEmployeeIds() {
        return redisTemplate.opsForHash()
                .keys(PENDING_KEY)
                .stream()
                .map(Object::toString)
                .collect(java.util.stream.Collectors.toSet());
    }

}
