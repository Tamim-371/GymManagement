/**
 * MemberService.java
 * Service class for member business logic
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.service;

import gym.dao.MemberDAO;
import gym.dao.MembershipPlanDAO;
import gym.model.Member;
import gym.model.MembershipPlan;
import gym.util.InputValidator;
import gym.util.LoggerUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class MemberService {



    private MemberDAO memberDAO;
    private MembershipPlanDAO planDAO;

    private ArrayList<Member> memberCache;
    private boolean cacheValid;

    private LinkedList<String> recentSearches;
    private static final int MAX_RECENT_SEARCHES = 10;

    private HashMap<String, Integer> statisticsCache;


    public MemberService() {
        this.memberDAO = new MemberDAO();
        this.planDAO = new MembershipPlanDAO();
        this.memberCache = new ArrayList<>();
        this.recentSearches = new LinkedList<>();
        this.statisticsCache = new HashMap<>();
        this.cacheValid = false;
    }


    public int createMember(Member member) {
        try {
            // Validate member data
            String validationError = validateMember(member);
            if (validationError != null) {
                LoggerUtil.warning("Member validation failed: " + validationError);
                return -1;
            }

            if (member.getMembershipPlanId() > 0) {
                MembershipPlan plan = planDAO.findById(member.getMembershipPlanId());
                if (plan != null) {
                    LocalDate joinDate = member.getJoinDate() != null ?
                            member.getJoinDate() : LocalDate.now();
                    member.setExpiryDate(joinDate.plusMonths(plan.getDurationMonths()));
                }
            }

            int id = memberDAO.insert(member);

            if (id > 0) {
                invalidateCache();
                LoggerUtil.info("Member created successfully: " + member.getFullName());
            }

            return id;

        } catch (Exception e) {
            LoggerUtil.error("Error creating member: " + e.getMessage());
            return -1;
        }
    }


    public List<Member> getAllMembers() {
        try {
            if (cacheValid && !memberCache.isEmpty()) {
                return new ArrayList<>(memberCache);
            }

            List<Member> members = memberDAO.findAll();

            memberCache.clear();
            memberCache.addAll(members);
            cacheValid = true;

            return members;

        } catch (Exception e) {
            LoggerUtil.error("Error getting all members: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    public Member getMemberById(int id) {
        try {
            if (cacheValid) {
                for (Member member : memberCache) {
                    if (member.getId() == id) {
                        return member;
                    }
                }
            }

            return memberDAO.findById(id);

        } catch (Exception e) {
            LoggerUtil.error("Error getting member by ID: " + e.getMessage());
            return null;
        }
    }


    public boolean updateMember(Member member) {
        try {
            String validationError = validateMember(member);
            if (validationError != null) {
                LoggerUtil.warning("Member validation failed: " + validationError);
                return false;
            }

            boolean success = memberDAO.update(member);

            if (success) {
                invalidateCache();
                LoggerUtil.info("Member updated successfully: " + member.getFullName());
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error updating member: " + e.getMessage());
            return false;
        }
    }


    public boolean deleteMember(int id) {
        try {
            boolean success = memberDAO.delete(id);

            if (success) {
                invalidateCache();
                LoggerUtil.info("Member deleted successfully: ID " + id);
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error deleting member: " + e.getMessage());
            return false;
        }
    }


    public List<Member> searchMembers(String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return getAllMembers();
            }

            addToRecentSearches(keyword.trim());

            return memberDAO.search(keyword.trim());

        } catch (Exception e) {
            LoggerUtil.error("Error searching members: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    private void addToRecentSearches(String keyword) {
        recentSearches.remove(keyword);

        recentSearches.addFirst(keyword);

        while (recentSearches.size() > MAX_RECENT_SEARCHES) {
            recentSearches.removeLast();
        }
    }


    public List<String> getRecentSearches() {
        return new ArrayList<>(recentSearches);
    }


    public void clearRecentSearches() {
        recentSearches.clear();
    }


    public List<Member> getMembersByStatus(String status) {
        try {
            return memberDAO.findByStatus(status);
        } catch (Exception e) {
            LoggerUtil.error("Error getting members by status: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    public List<Member> getActiveMembers() {
        return getMembersByStatus("active");
    }


    public List<Member> getExpiringMembers() {
        try {
            return memberDAO.findExpiringMembers();
        } catch (Exception e) {
            LoggerUtil.error("Error getting expiring members: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    public List<Member> getExpiredMembers() {
        try {
            return memberDAO.findExpiredMembers();
        } catch (Exception e) {
            LoggerUtil.error("Error getting expired members: " + e.getMessage());
            return new ArrayList<>();
        }
    }


    public List<Member> filterByPlan(int planId) {
        List<Member> allMembers = getAllMembers();
        return allMembers.stream()
                .filter(m -> m.getMembershipPlanId() == planId)
                .collect(Collectors.toList());
    }


    public List<Member> filterByTrainer(int trainerId) {
        List<Member> allMembers = getAllMembers();
        return allMembers.stream()
                .filter(m -> m.getTrainerId() != null && m.getTrainerId() == trainerId)
                .collect(Collectors.toList());
    }


    public Map<String, Integer> getStatistics() {
        try {
            if (!statisticsCache.isEmpty()) {
                return new HashMap<>(statisticsCache);
            }

            statisticsCache.put("total", memberDAO.count());
            statisticsCache.put("active", memberDAO.countActive());
            statisticsCache.put("expiring", getExpiringMembers().size());
            statisticsCache.put("expired", getExpiredMembers().size());

            return new HashMap<>(statisticsCache);

        } catch (Exception e) {
            LoggerUtil.error("Error getting statistics: " + e.getMessage());
            return new HashMap<>();
        }
    }


    public int getTotalCount() {
        return memberDAO.count();
    }


    public int getActiveCount() {
        return memberDAO.countActive();
    }


    public boolean renewMembership(int memberId, int planId) {
        try {
            Member member = getMemberById(memberId);
            if (member == null) {
                return false;
            }

            MembershipPlan plan = planDAO.findById(planId);
            if (plan == null) {
                return false;
            }

            member.setMembershipPlanId(planId);
            member.setStatus("active");

            LocalDate newExpiry = LocalDate.now().plusMonths(plan.getDurationMonths());
            member.setExpiryDate(newExpiry);

            boolean success = updateMember(member);

            if (success) {
                LoggerUtil.info("Membership renewed for member " + memberId + " to plan " + plan.getName());
            }

            return success;

        } catch (Exception e) {
            LoggerUtil.error("Error renewing membership: " + e.getMessage());
            return false;
        }
    }


    public int updateExpiredMemberships() {
        try {
            List<Member> expiredMembers = getExpiredMembers();
            int count = 0;

            for (Member member : expiredMembers) {
                if (memberDAO.updateStatus(member.getId(), "expired")) {
                    count++;
                }
            }

            if (count > 0) {
                invalidateCache();
                LoggerUtil.info("Updated " + count + " expired memberships");
            }

            return count;

        } catch (Exception e) {
            LoggerUtil.error("Error updating expired memberships: " + e.getMessage());
            return 0;
        }
    }


    private String validateMember(Member member) {
        if (member == null) {
            return "Member cannot be null";
        }

        if (!InputValidator.isValidName(member.getFirstName())) {
            return "Invalid first name";
        }

        if (!InputValidator.isValidName(member.getLastName())) {
            return "Invalid last name";
        }

        if (!InputValidator.isValidEmailOrEmpty(member.getEmail())) {
            return "Invalid email address";
        }

        if (!InputValidator.isValidPhoneOrEmpty(member.getPhone())) {
            return "Invalid phone number";
        }

        if (member.getMembershipPlanId() <= 0) {
            return "Membership plan is required";
        }

        return null;
    }


    public void invalidateCache() {
        memberCache.clear();
        statisticsCache.clear();
        cacheValid = false;
    }


    public void refreshCache() {
        invalidateCache();
        getAllMembers();
    }
}
