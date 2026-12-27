package com.krikbuzz.live.config;

import com.krikbuzz.live.dto.MatchDtos.CreateMatchRequest;
import com.krikbuzz.live.dto.MatchDtos.RecordDeliveryRequest;
import com.krikbuzz.live.model.ExtraType;
import com.krikbuzz.live.model.Role;
import com.krikbuzz.live.model.User;
import com.krikbuzz.live.repository.UserRepository;
import com.krikbuzz.live.service.MatchService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MatchService matchService;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder, MatchService matchService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.matchService = matchService;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@krikbuzz.live")) {
            userRepository.save(new User(
                    UUID.randomUUID().toString(),
                    "Admin Scorer",
                    "admin@krikbuzz.live",
                    passwordEncoder.encode("admin123"),
                    Role.ADMIN,
                    Instant.now()
            ));
        }

        if (!userRepository.existsByEmail("fan@krikbuzz.live")) {
            userRepository.save(new User(
                    UUID.randomUUID().toString(),
                    "Rahul Fan",
                    "fan@krikbuzz.live",
                    passwordEncoder.encode("fan123"),
                    Role.FAN,
                    Instant.now()
            ));
        }

        if (matchService.listMatches().isEmpty()) {
            var match = matchService.createMatch(new CreateMatchRequest(
                    "IND vs AUS — T20 Championship",
                    "IND",
                    "AUS",
                    "Wankhede Stadium, Mumbai",
                    20,
                    "R. Sharma",
                    "V. Kohli",
                    "M. Starc"
            ));

            // Seed 3 opening deliveries so dashboard has live data immediately
            matchService.recordDelivery(match.id(), new RecordDeliveryRequest(
                    4, ExtraType.NONE, 0, false, null, null, null, null, "R. Sharma", "M. Starc"
            ));
            matchService.recordDelivery(match.id(), new RecordDeliveryRequest(
                    1, ExtraType.NONE, 0, false, null, null, null, null, "R. Sharma", "M. Starc"
            ));
            matchService.recordDelivery(match.id(), new RecordDeliveryRequest(
                    6, ExtraType.NONE, 0, false, null, null, null, null, "V. Kohli", "M. Starc"
            ));
        }
    }
}
