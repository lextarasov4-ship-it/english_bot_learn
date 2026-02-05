package com.englishbot.service;

import com.englishbot.persistence.UserProfile;
import com.englishbot.persistence.UserProfileRepository;
import com.englishbot.util.PromptBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserProfileService {
    private final UserProfileRepository repository;

    @Transactional
    public UserProfile getOrCreate(Long telegramUserId) {
        return repository.findById(telegramUserId)
                .orElseGet(() -> repository.save(PromptBuilder.defaults(telegramUserId)));
    }

    @Transactional
    public UserProfile save(UserProfile profile) {
        return repository.save(profile);
    }
}
