package com.indigo.mapper;

import com.indigo.compute.extract.model.DeskAssignmentConfig;
import com.indigo.dto.FlightRoomMembersResponse.MemberDesk;
import com.indigo.dto.FlightRoomMembersResponse.MemberUser;
import com.indigo.dto.FlightRoomMembersResponse.SubDepartmentGroup;
import com.indigo.model.AssignmentTargetType;
import com.indigo.model.FlightAssignment.AssignmentEntry;
import com.indigo.model.userservice.DeskLookupSummary;
import com.indigo.model.userservice.UserLookupSummary;
import com.indigo.security.SessionActor;
import com.indigo.util.AssignmentEntrySupport;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Component
public class FlightRoomMemberMapper {

    private static final String INACTIVE_UNREGISTERED = "INACTIVE_UNREGISTERED";

    public List<MemberUser> mapUsers(List<String> userEmails,
                                     Map<String, UserLookupSummary> usersByEmail,
                                     List<AssignmentEntry> entries,
                                     SessionActor actor) {
        return userEmails.stream()
                .map(email -> toMemberUser(email, usersByEmail.get(email.toLowerCase(Locale.ROOT)), entries, actor))
                .filter(user -> Objects.nonNull(user.getDisplayName()))
                .sorted(Comparator.comparing(MemberUser::getDisplayName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public List<MemberDesk> mapDesks(List<String> deskIds,
                                     Map<String, DeskLookupSummary> desksById,
                                     Map<String, DeskAssignmentConfig> deskConfigsById,
                                     List<AssignmentEntry> entries,
                                     SessionActor actor) {
        return deskIds.stream()
                .map(deskId -> toMemberDesk(deskId, desksById.get(deskId), deskConfigsById.get(deskId), entries, actor))
                .sorted(Comparator.comparing(MemberDesk::getDeskName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public List<SubDepartmentGroup> groupSubDepartments(List<MemberUser> users, List<MemberDesk> desks) {
        Map<String, SubDeptAccumulator> groups = new LinkedHashMap<>();
        users.forEach(user -> addSubDeptCount(groups, user.getSubDeptCode(), user.getSubDeptName(), true));
        desks.forEach(desk -> addSubDeptCount(groups, desk.getSubDeptCode(), desk.getSubDeptName(), false));
        return groups.values().stream()
                .map(SubDeptAccumulator::toGroup)
                .sorted(Comparator.comparing(SubDepartmentGroup::getSubDeptCode,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    public Map<String, UserLookupSummary> indexUsers(List<UserLookupSummary> summaries) {
        Map<String, UserLookupSummary> indexed = new LinkedHashMap<>();
        for (UserLookupSummary summary : summaries) {
            if (summary == null) {
                continue;
            }
            putEmailKey(indexed, summary.getMail(), summary);
            putEmailKey(indexed, summary.getUserPrincipalName(), summary);
        }
        return indexed;
    }

    public Map<String, DeskLookupSummary> indexDesks(List<DeskLookupSummary> summaries) {
        Map<String, DeskLookupSummary> indexed = new LinkedHashMap<>();
        for (DeskLookupSummary summary : summaries) {
            if (summary != null && StringUtils.hasText(summary.getDeskId())) {
                indexed.putIfAbsent(summary.getDeskId().trim(), summary);
            }
        }
        return indexed;
    }

    private MemberUser toMemberUser(String email,
                                    UserLookupSummary summary,
                                    List<AssignmentEntry> entries,
                                    SessionActor actor) {
        EntryMetadata meta = resolveEntryMetadata(entries, email, AssignmentTargetType.USER, actor);
        MemberUser.MemberUserBuilder builder = MemberUser.builder()
                .assigneeId(email)
                .source(meta.source())
                .assignedBy(meta.assignedBy())
                .assignedAt(meta.assignedAt())
                .removable(meta.removable());

        if (summary == null) {
            return builder.displayName(email).mail(email)
                    .subDeptCode(INACTIVE_UNREGISTERED)
                    .isPresent(false).isTaggable(false)
                    .build();
        }
        return builder.userId(summary.getId())
                .displayName(firstNonBlank(summary.getDisplayName(), email))
                .mail(firstNonBlank(summary.getMail(), email))
                .subDeptCode(trimToNull(summary.getSubDeptCode()))
                .subDeptName(trimToNull(summary.getSubDeptName()))
                .isPresent(true).isTaggable(true)
                .build();
    }

    private MemberDesk toMemberDesk(String deskId,
                                    DeskLookupSummary summary,
                                    DeskAssignmentConfig configFallback,
                                    List<AssignmentEntry> entries,
                                    SessionActor actor) {
        EntryMetadata meta = resolveEntryMetadata(entries, deskId, AssignmentTargetType.DESK, actor);
        MemberDesk.MemberDeskBuilder builder = MemberDesk.builder()
                .assigneeId(deskId)
                .deskId(deskId)
                .source(meta.source())
                .assignedBy(meta.assignedBy())
                .assignedAt(meta.assignedAt())
                .removable(meta.removable());

        if (summary == null) {
            return builder
                    .deskName(configFallback != null ? firstNonBlank(configFallback.getDeskName(), deskId) : deskId)
                    .subDeptCode(configFallback != null ? trimToNull(configFallback.getSubDepartmentId()) : null)
                    .occupied(false)
                    .build();
        }
        return builder
                .deskName(firstNonBlank(summary.getDeskName(), deskId))
                .subDeptCode(trimToNull(summary.getSubDeptCode()))
                .subDeptName(trimToNull(summary.getSubDeptName()))
                .occupied(summary.isOccupied())
                .occupantName(trimToNull(summary.getOccupantName()))
                .occupantMail(trimToNull(summary.getOccupantMail()))
                .build();
    }

    private EntryMetadata resolveEntryMetadata(List<AssignmentEntry> entries,
                                               String assigneeId,
                                               AssignmentTargetType type,
                                               SessionActor actor) {
        List<AssignmentEntry> matching = AssignmentEntrySupport.findMatchingEntries(entries, assigneeId, type);
        AssignmentEntry primary = AssignmentEntrySupport.selectPrimaryEntry(matching);
        boolean removable = AssignmentEntrySupport.hasOwnedManualEntry(matching, actor);
        if (primary == null) {
            return new EntryMetadata(null, null, null, removable);
        }
        return new EntryMetadata(primary.getSource(), primary.getAssignedBy(), primary.getAssignedAt(), removable);
    }

    private void addSubDeptCount(Map<String, SubDeptAccumulator> groups,
                                 String subDeptCode,
                                 String subDeptName,
                                 boolean isUser) {
        if (!StringUtils.hasText(subDeptCode)) {
            return;
        }
        SubDeptAccumulator subDeptAccumulator = groups.computeIfAbsent(subDeptCode, code -> new SubDeptAccumulator(code, subDeptName));
        if (!StringUtils.hasText(subDeptAccumulator.subDeptName) && StringUtils.hasText(subDeptName)) {
            subDeptAccumulator.subDeptName = subDeptName;
        }
        if (isUser) {
            subDeptAccumulator.userCount++;
        } else {
            subDeptAccumulator.deskCount++;
        }
    }

    private void putEmailKey(Map<String, UserLookupSummary> map, String rawEmail, UserLookupSummary summary) {
        if (StringUtils.hasText(rawEmail)) {
            map.putIfAbsent(rawEmail.trim().toLowerCase(Locale.ROOT), summary);
        }
    }

    private String firstNonBlank(String primary, String fallback) {
        return StringUtils.hasText(primary) ? primary.trim() : fallback;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private record EntryMetadata(String source, String assignedBy, Instant assignedAt, boolean removable) {
    }

    private static final class SubDeptAccumulator {
        private final String subDeptCode;
        private String subDeptName;
        private int userCount;
        private int deskCount;

        private SubDeptAccumulator(String subDeptCode, String subDeptName) {
            this.subDeptCode = subDeptCode;
            this.subDeptName = subDeptName;
        }

        private SubDepartmentGroup toGroup() {
            return SubDepartmentGroup.builder()
                    .subDeptCode(subDeptCode)
                    .subDeptName(subDeptName)
                    .userCount(userCount)
                    .deskCount(deskCount)
                    .build();
        }
    }
}
