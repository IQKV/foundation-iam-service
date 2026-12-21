package com.iqkv.foundation.iamservice.locale;

import java.time.LocalDateTime;

public class Locale {

  private String code;
  private String name;
  private String nativeName;
  private Boolean isActive;
  private Boolean isDefault;
  private LocalDateTime createdAt;

  public String getCode() {
    return code;
  }

  public void setCode(final String code) {
    this.code = code;
  }

  public String getName() {
    return name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public String getNativeName() {
    return nativeName;
  }

  public void setNativeName(final String nativeName) {
    this.nativeName = nativeName;
  }

  public Boolean getIsActive() {
    return isActive;
  }

  public void setIsActive(final Boolean isActive) {
    this.isActive = isActive;
  }

  public Boolean getIsDefault() {
    return isDefault;
  }

  public void setIsDefault(final Boolean isDefault) {
    this.isDefault = isDefault;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(final LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }
}
