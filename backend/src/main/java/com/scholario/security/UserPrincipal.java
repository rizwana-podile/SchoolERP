package com.scholario.security;

import com.scholario.entity.Permission;
import com.scholario.entity.Role;
import com.scholario.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {
    private final Long id;
    private final Long schoolId;
    private final String fullName;
    private final String email;
    private final String password;
    private final String roleCode;
    private final boolean active;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(User u) {
        this.id = u.getId();
        this.schoolId = u.getSchoolId() != null ? u.getSchoolId() : 1L;
        this.fullName = u.getFullName();
        this.email = u.getEmail();
        this.password = u.getPasswordHash();
        this.roleCode = u.getPrimaryRoleCode();
        this.active = "ACTIVE".equalsIgnoreCase(u.getStatus()) && !u.isDeleted();

        List<GrantedAuthority> auths = new ArrayList<>();
        for (Role role : u.getRoles()) {
            auths.add(new SimpleGrantedAuthority("ROLE_" + role.getCode()));
            for (Permission perm : role.getPermissions()) {
                auths.add(new SimpleGrantedAuthority("PERM_" + perm.getCode()));
            }
        }
        if (auths.isEmpty()) {
            auths.add(new SimpleGrantedAuthority("ROLE_" + this.roleCode));
        }
        this.authorities = List.copyOf(auths);
    }

    public boolean isSuperAdmin() {
        return "SUPER_ADMIN".equals(roleCode);
    }

    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return active; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return active; }
}
