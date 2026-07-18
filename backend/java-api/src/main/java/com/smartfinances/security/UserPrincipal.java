package com.smartfinances.security;

import com.smartfinances.domain.AppRole;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class UserPrincipal implements UserDetails {

    private final String id;
    private final String email;
    private final String fullName;
    private final AppRole role;
    private final String workspaceId;
    private final String passwordHash;

    public UserPrincipal(
            String id,
            String email,
            String fullName,
            AppRole role,
            String workspaceId,
            String passwordHash) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.workspaceId = workspaceId;
        this.passwordHash = passwordHash;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public AppRole getRole() {
        return role;
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public boolean isAdmin() {
        return role == AppRole.admin;
    }

    public boolean isEditor() {
        return role == AppRole.editor;
    }

    public boolean isLeitor() {
        return role == AppRole.leitor;
    }

    public boolean canWriteFinance() {
        return role == AppRole.admin || role == AppRole.editor;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
