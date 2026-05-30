package com.webme.search;

import com.webme.user.User;
import com.webme.user.UserRepository;
import com.webme.group.GroupRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SearchService {
    private final UserRepository userRepo;
    private final GroupRepository groupRepo;
    public SearchService(UserRepository u, GroupRepository g) { userRepo = u; groupRepo = g; }
    public List<User> searchContacts(Long userId, String keyword) {
        return userRepo.searchByUsernameFragment(keyword, userId, PageRequest.of(0, 20)).getContent();
    }
}
