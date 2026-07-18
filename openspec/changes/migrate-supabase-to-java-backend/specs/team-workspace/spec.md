## ADDED Requirements

### Requirement: Workspace and profiles

The system SHALL store profiles with `workspace_id`, `role`, `full_name`, and `email`, creating a personal workspace on first registration/OAuth signup.

#### Scenario: New user workspace

- **WHEN** a user registers for the first time
- **THEN** a profile is created with `workspace_id = id` and role `admin`

### Requirement: Team listing scoped by workspace

The system SHALL list members only within the caller's workspace.

#### Scenario: List members

- **WHEN** an admin calls `GET /api/v1/team/members`
- **THEN** only profiles with the same `workspace_id` are returned

### Requirement: Invites

The system SHALL allow admins to create, resend, and revoke invites; accepting an invite joins the invitee's profile into the inviter workspace with the invited role.

#### Scenario: Create invite

- **WHEN** an admin posts `{ nome, email, role }` to `POST /api/v1/team/invites`
- **THEN** a convite with status `pendente` is stored and an invite flow is initiated

#### Scenario: Accept invite

- **WHEN** an invited user completes registration/login with a pending invite email
- **THEN** their `workspace_id` becomes the inviter workspace and the convite status becomes `aceito`
