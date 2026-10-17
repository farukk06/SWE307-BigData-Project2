
package com.swe307.project2.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swe307.project2.dto.PersonnelUpdateRequest;
import com.swe307.project2.repository.PersonnelRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PersonnelSyncService {

    private static final Logger logger =
            LoggerFactory.getLogger(PersonnelSyncService.class);

    private static final String PENDING_KEY =
            "swe307:personnel:pending";

    private static final String CACHE_KEY =
            "swe307:personnel:all";

    private static final DefaultRedisScript<Long> DELETE_IF_UNCHANGED =
            new DefaultRedisScript<>(
                    """
                    local current = redis.call('HGET', KEYS[1], ARGV[1])
                    if current == ARGV[2] then
                        return redis.call('HDEL', KEYS[1], ARGV[1])
                    end
                    return 0
                    """,
                    Long.class
            );

    private final PersonnelRepository personnelRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public PersonnelSyncService(
            PersonnelRepository personnelRepository,
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper
    ) {
        this.personnelRepository = personnelRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelayString = "${personnel.sync.interval-ms:20000}")
    public void synchronizePendingUpdates() {
        Map<Object, Object> pending;

        try {
            pending = redisTemplate.opsForHash().entries(PENDING_KEY);
        } catch (Exception e) {
            logger.error("Cannot read pending Redis updates", e);
            return;
        }

        if (pending.isEmpty()) {
            logger.debug("No pending personnel updates");
            return;
        }

        logger.info("SYNC START - {} pending updates", pending.size());

        int synchronizedCount = 0;

        for (Map.Entry<Object, Object> entry : pending.entrySet()) {
            String employeeId = entry.getKey().toString();
            String originalJson = entry.getValue().toString();

            try {
                Integer employeeNumber = Integer.valueOf(employeeId);

                PersonnelUpdateRequest update =
                        objectMapper.readValue(
                                originalJson,
                                PersonnelUpdateRequest.class
                        );

                int affectedRows =
                        personnelRepository.updateSalaryAndCommission(
                                employeeNumber,
                                update.salary(),
                                update.commission()
                        );

                if (affectedRows != 1) {
                    logger.warn(
                            "SYNC SKIPPED - Employee {} not found",
                            employeeNumber
                    );
                    continue;
                }

                // MySQL update succeeded. Remove stale list cache.
                redisTemplate.delete(CACHE_KEY);

                // Delete only if no newer update replaced this value.
                Long deleted = redisTemplate.execute(
                        DELETE_IF_UNCHANGED,
                        List.of(PENDING_KEY),
                        employeeId,
                        originalJson
                );

                if (Long.valueOf(1L).equals(deleted)) {
                    logger.info(
                            "SYNC SUCCESS - Employee {} saved to MySQL",
                            employeeNumber
                    );
                } else {
                    logger.info(
                            "SYNC RETAINED - Newer update exists for employee {}",
                            employeeNumber
                    );
                }

                synchronizedCount++;

            } catch (Exception e) {
                logger.error(
                        "SYNC FAILED - Employee {} remains pending",
                        employeeId,
                        e
                );
            }
        }

        logger.info(
                "SYNC FINISHED - {} MySQL updates completed",
                synchronizedCount
        );
    }
}
