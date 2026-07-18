package com.smartfinances.security;

import com.smartfinances.domain.Profile;
import com.smartfinances.domain.repository.ProfileRepository;
import com.smartfinances.shared.ApiException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class WorkspaceAuthorizationService {

    private final ProfileRepository profileRepository;

    public WorkspaceAuthorizationService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public UserPrincipal requirePrincipal(UserPrincipal principal) {
        if (principal == null) {
            throw new ApiException("UNAUTHORIZED", "Não autenticado", 401);
        }
        return principal;
    }

    public Profile requireProfile(String userId) {
        return profileRepository.findById(userId)
                .orElseThrow(() -> new ApiException("NOT_FOUND", "Perfil não encontrado", 404));
    }

    public boolean sameWorkspace(UserPrincipal actor, String targetUserId) {
        Profile target = requireProfile(targetUserId);
        return actor.getWorkspaceId().equals(target.getWorkspaceId());
    }

    public List<String> workspaceMemberIds(UserPrincipal actor) {
        return profileRepository.findByWorkspaceId(actor.getWorkspaceId()).stream()
                .map(Profile::getId)
                .toList();
    }

    public void requireCanReadFinance(UserPrincipal actor, String ownerId) {
        requirePrincipal(actor);
        if (actor.getId().equals(ownerId)) {
            return;
        }
        if (actor.isAdmin() && sameWorkspace(actor, ownerId)) {
            return;
        }
        throw new ApiException("FORBIDDEN", "Sem permissão para ler estes dados", 403);
    }

    public void requireCanWriteFinance(UserPrincipal actor, String ownerId) {
        requirePrincipal(actor);
        if (!actor.canWriteFinance()) {
            throw new ApiException("FORBIDDEN", "Leitores não podem alterar dados financeiros", 403);
        }
        if (actor.isAdmin()) {
            if (!sameWorkspace(actor, ownerId)) {
                throw new ApiException("FORBIDDEN", "Fora do workspace", 403);
            }
            return;
        }
        if (actor.isEditor() && actor.getId().equals(ownerId)) {
            return;
        }
        throw new ApiException("FORBIDDEN", "Sem permissão para alterar estes dados", 403);
    }

    public void requireAdmin(UserPrincipal actor) {
        requirePrincipal(actor);
        if (!actor.isAdmin()) {
            throw new ApiException("FORBIDDEN", "Somente administradores", 403);
        }
    }

    public void requireWorkspaceMember(UserPrincipal actor, String memberId) {
        requirePrincipal(actor);
        if (!sameWorkspace(actor, memberId)) {
            throw new ApiException("FORBIDDEN", "Membro fora do workspace", 403);
        }
    }
}
