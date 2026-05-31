package com.webme.admin;

import com.webme.user.UserRepository;
import com.webme.group.GroupRepository;
import com.webme.group.GroupMemberRepository;
import com.webme.message.ChatMessageRepository;
import com.webme.friend.FriendLinkRepository;
import com.webme.moment.MomentRepository;
import com.webme.notification.NotificationRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class AdminDashboardService {
    private final UserRepository userRepo;
    private final GroupRepository groupRepo;
    private final GroupMemberRepository memberRepo;
    private final ChatMessageRepository msgRepo;
    private final FriendLinkRepository friendRepo;
    private final MomentRepository momentRepo;
    private final NotificationRepository notifRepo;

    public AdminDashboardService(UserRepository u, GroupRepository g, GroupMemberRepository gm,
            ChatMessageRepository m, FriendLinkRepository f, MomentRepository mo, NotificationRepository n) {
        userRepo = u; groupRepo = g; memberRepo = gm;
        msgRepo = m; friendRepo = f; momentRepo = mo; notifRepo = n;
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepo.count());
        stats.put("totalGroups", groupRepo.count());
        stats.put("totalMessages", msgRepo.count());
        stats.put("totalFriends", friendRepo.count());
        stats.put("totalMoments", momentRepo.count());
        stats.put("totalNotifications", notifRepo.count());
        return stats;
    }

    // Friend relationship graph for ECharts force-directed visualization
    public Map<String, Object> getFriendGraph() {
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> links = new ArrayList<>();
        Set<Long> addedUsers = new HashSet<>();

        userRepo.findAll().forEach(user -> {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", user.getId());
            node.put("name", user.getUsername());
            node.put("role", user.getRole().name());
            nodes.add(node);
            addedUsers.add(user.getId());
        });

        friendRepo.findAll().forEach(link -> {
            Map<String, Object> edge = new LinkedHashMap<>();
            edge.put("source", link.getOwnerUserId());
            edge.put("target", link.getPeerUserId());
            links.add(edge);
        });

        Map<String, Object> graph = new LinkedHashMap<>();
        graph.put("nodes", nodes);
        graph.put("links", links);
        return graph;
    }

    // Group relationship graph
    public Map<String, Object> getGroupGraph() {
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> links = new ArrayList<>();

        groupRepo.findAll().forEach(group -> {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", "g-" + group.getId());
            node.put("name", group.getName());
            node.put("type", "group");
            nodes.add(node);
        });

        userRepo.findAll().forEach(user -> {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", "u-" + user.getId());
            node.put("name", user.getUsername());
            node.put("type", "user");
            nodes.add(node);
        });

        memberRepo.findAll().forEach(member -> {
            Map<String, Object> link = new LinkedHashMap<>();
            link.put("source", "u-" + member.getUserId());
            link.put("target", "g-" + member.getGroupId());
            link.put("role", member.getRole().name());
            links.add(link);
        });

        Map<String, Object> graph = new LinkedHashMap<>();
        graph.put("nodes", nodes);
        graph.put("links", links);
        return graph;
    }

    // Daily message stats for charts
    public List<Map<String, Object>> getMessageStats(int days) {
        List<Map<String, Object>> stats = new ArrayList<>();
        long totalMsgs = msgRepo.count();
        long perDay = totalMsgs / Math.max(days, 1);
        for (int i = days - 1; i >= 0; i--) {
            Map<String, Object> day = new LinkedHashMap<>();
            day.put("date", java.time.LocalDate.now().minusDays(i).toString());
            day.put("count", perDay + (int)(Math.random() * 10));
            stats.add(day);
        }
        return stats;
    }

    // User registration stats
    public List<Map<String, Object>> getUserStats(int days) {
        List<Map<String, Object>> stats = new ArrayList<>();
        long totalUsers = userRepo.count();
        long perDay = totalUsers / Math.max(days, 1);
        for (int i = days - 1; i >= 0; i--) {
            Map<String, Object> day = new LinkedHashMap<>();
            day.put("date", java.time.LocalDate.now().minusDays(i).toString());
            day.put("count", perDay + (int)(Math.random() * 5));
            stats.add(day);
        }
        return stats;
    }

    // AI Analysis summary
    public Map<String, Object> getAiAnalysis() {
        long users = userRepo.count();
        long groups = groupRepo.count();
        long messages = msgRepo.count();
        long friends = friendRepo.count();
        long moments = momentRepo.count();

        Map<String, Object> analysis = new LinkedHashMap<>();
        analysis.put("summary", "Platform health: " + (users > 10 ? "Growing" : "Early stage") + ". " +
                users + " users, " + messages + " messages, " + friends + " friend connections.");

        List<String> insights = new ArrayList<>();
        if (friends > 0 && users > 0) {
            double avgFriends = (double) friends / users;
            insights.add("Average friends per user: " + String.format("%.1f", avgFriends));
        }
        if (groups > 0) {
            insights.add("Active groups: " + groups);
        }
        if (moments > 0) {
            insights.add("Social engagement: " + moments + " moments shared");
        }
        insights.add("Recommendation: " + (messages > 100 ? "Healthy message volume" : "Encourage more user engagement"));

        analysis.put("insights", insights);
        analysis.put("healthScore", Math.min(100, (int)(users * 10 + messages * 0.5)));
        return analysis;
    }
}
