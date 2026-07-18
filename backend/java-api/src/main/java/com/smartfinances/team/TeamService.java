package com.smartfinances.team;

import com.smartfinances.domain.AppRole;
import com.smartfinances.domain.Convite;
import com.smartfinances.domain.ConviteStatus;
import com.smartfinances.domain.Profile;
import com.smartfinances.domain.repository.ConviteRepository;
import com.smartfinances.domain.repository.ProfileRepository;
import com.smartfinances.domain.repository.UserRepository;
import com.smartfinances.security.UserPrincipal;
import com.smartfinances.security.WorkspaceAuthorizationService;
import com.smartfinances.shared.ApiException;
import com.smartfinances.team.dto.ConviteResponse;
import com.smartfinances.team.dto.CreateInviteRequest;
import com.smartfinances.team.dto.TeamMemberResponse;
import com.smartfinances.team.dto.UpdateMemberRoleRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeamService {

    private final ProfileRepository profileRepository;
    private final ConviteRepository conviteRepository;
    private final UserRepository userRepository;
    private final WorkspaceAuthorizationService authorizationService;

    public TeamService(
            ProfileRepository profileRepository,
            ConviteRepository conviteRepository,
            UserRepository userRepository,
            WorkspaceAuthorizationService authorizationService) {
        this.profileRepository = profileRepository;
        this.conviteRepository = conviteRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
    }

    public List<TeamMemberResponse> listMembers(UserPrincipal principal) {
        authorizationService.requirePrincipal(principal);
        return profileRepository.findByWorkspaceId(principal.getWorkspaceId()).stream()
                .map(this::toMemberResponse)
                .toList();
    }

    @Transactional
    public TeamMemberResponse updateMemberRole(UserPrincipal principal, String memberId, UpdateMemberRoleRequest request) {
        authorizationService.requireAdmin(principal);
        authorizationService.requireWorkspaceMember(principal, memberId);

        if (principal.getId().equals(memberId)) {
            throw new ApiException("FORBIDDEN", "Não é possível alterar o próprio papel", 403);
        }

        Profile member = profileRepository.findById(memberId)
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Membro não encontrado", 404));
        member.setRole(request.getRole());
        profileRepository.save(member);
        return toMemberResponse(member);
    }

    @Transactional
    public void deleteMember(UserPrincipal principal, String memberId) {
        authorizationService.requireAdmin(principal);
        authorizationService.requireWorkspaceMember(principal, memberId);

        if (principal.getId().equals(memberId)) {
            throw new ApiException("FORBIDDEN", "Não é possível remover a si mesmo", 403);
        }

        Profile member = profileRepository.findById(memberId)
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Membro não encontrado", 404));
        userRepository.deleteById(member.getId());
    }

    public List<ConviteResponse> listInvites(UserPrincipal principal) {
        authorizationService.requirePrincipal(principal);
        List<String> workspaceMemberIds = authorizationService.workspaceMemberIds(principal);
        return conviteRepository.findByInvitedByInOrderByCriadoEmDesc(workspaceMemberIds).stream()
                .map(this::toConviteResponse)
                .toList();
    }

    @Transactional
    public ConviteResponse createInvite(UserPrincipal principal, CreateInviteRequest request) {
        authorizationService.requireAdmin(principal);

        if (request.getRole() == AppRole.admin) {
            throw new ApiException("VALIDATION_ERROR", "Convites não podem criar outro admin", 400);
        }

        Convite convite = new Convite();
        convite.setNome(request.getNome());
        convite.setEmail(request.getEmail().trim().toLowerCase());
        convite.setRole(request.getRole());
        convite.setStatus(ConviteStatus.pendente);
        convite.setConvidadoPor(principal.getFullName());
        convite.setInvitedBy(principal.getId());
        return toConviteResponse(conviteRepository.save(convite));
    }

    @Transactional
    public void deleteInvite(UserPrincipal principal, Long inviteId) {
        authorizationService.requireAdmin(principal);
        List<String> workspaceMemberIds = authorizationService.workspaceMemberIds(principal);
        Convite convite = conviteRepository.findByIdAndInvitedByIn(inviteId, workspaceMemberIds)
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Convite não encontrado", 404));
        conviteRepository.delete(convite);
    }

    private TeamMemberResponse toMemberResponse(Profile profile) {
        return new TeamMemberResponse(
                profile.getId(),
                profile.getFullName(),
                profile.getEmail(),
                profile.getRole().name());
    }

    private ConviteResponse toConviteResponse(Convite convite) {
        ConviteResponse response = new ConviteResponse();
        response.setId(convite.getId());
        response.setNome(convite.getNome());
        response.setEmail(convite.getEmail());
        response.setRole(convite.getRole());
        response.setStatus(convite.getStatus());
        response.setCriadoEm(convite.getCriadoEm());
        response.setConvidadoPor(convite.getConvidadoPor());
        response.setInvitedBy(convite.getInvitedBy());
        return response;
    }
}
