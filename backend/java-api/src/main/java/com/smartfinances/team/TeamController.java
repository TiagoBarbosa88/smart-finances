package com.smartfinances.team;

import com.smartfinances.security.UserPrincipal;
import com.smartfinances.team.dto.ConviteResponse;
import com.smartfinances.team.dto.CreateInviteRequest;
import com.smartfinances.team.dto.TeamMemberResponse;
import com.smartfinances.team.dto.UpdateMemberRoleRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/team")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping("/members")
    public List<TeamMemberResponse> listMembers(@AuthenticationPrincipal UserPrincipal principal) {
        return teamService.listMembers(principal);
    }

    @PatchMapping("/members/{id}/role")
    public TeamMemberResponse updateMemberRole(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") String memberId,
            @Valid @RequestBody UpdateMemberRoleRequest request) {
        return teamService.updateMemberRole(principal, memberId, request);
    }

    @DeleteMapping("/members/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMember(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") String memberId) {
        teamService.deleteMember(principal, memberId);
    }

    @GetMapping("/invites")
    public List<ConviteResponse> listInvites(@AuthenticationPrincipal UserPrincipal principal) {
        return teamService.listInvites(principal);
    }

    @PostMapping("/invites")
    @ResponseStatus(HttpStatus.CREATED)
    public ConviteResponse createInvite(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateInviteRequest request) {
        return teamService.createInvite(principal, request);
    }

    @DeleteMapping("/invites/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteInvite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        teamService.deleteInvite(principal, id);
    }
}
