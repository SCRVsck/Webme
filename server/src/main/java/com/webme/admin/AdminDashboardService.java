package com.webme.admin;

import com.webme.user.UserRepository;
import com.webme.group.GroupRepository;
import com.webme.message.ChatMessageRepository;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class AdminDashboardService {
    private final UserRepository userRepo;
    private final GroupRepository groupRepo;
    private final ChatMessageRepository msgRepo;
    public AdminDashboardService(UserRepository u, GroupRepository g, ChatMessageRepository m) { userRepo = u; groupRepo = g; msgRepo = m; }
    public Map<String, Object> getStats() {
        return Map.of("totalUsers", userRepo.count(), "totalGroups", groupRepo.count(), "totalMessages", msgRepo.count());
    }
}
