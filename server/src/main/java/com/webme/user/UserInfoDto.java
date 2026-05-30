package com.webme.user;

public class UserInfoDto {
    private Long id;
    private String username;
    private String avatarUrl;
    private boolean isOnline;
    public UserInfoDto() {}
    public UserInfoDto(Long id, String username, String avatarUrl, boolean isOnline) {
        this.id = id; this.username = username; this.avatarUrl = avatarUrl; this.isOnline = isOnline;
    }
    public Long getId() { return id; } public void setId(Long v) { this.id = v; }
    public String getUsername() { return username; } public void setUsername(String v) { this.username = v; }
    public String getAvatarUrl() { return avatarUrl; } public void setAvatarUrl(String v) { this.avatarUrl = v; }
    public boolean getIsOnline() { return isOnline; } public void setIsOnline(boolean v) { this.isOnline = v; }
}
