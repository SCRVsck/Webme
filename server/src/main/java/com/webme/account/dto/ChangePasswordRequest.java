package com.webme.account.dto;
import jakarta.validation.constraints.NotBlank;
public class ChangePasswordRequest{
@NotBlank private String currentPassword;@NotBlank private String newPassword;
public String getCurrentPassword(){return currentPassword;}public void setCurrentPassword(String v){this.currentPassword=v;}
public String getNewPassword(){return newPassword;}public void setNewPassword(String v){this.newPassword=v;}}