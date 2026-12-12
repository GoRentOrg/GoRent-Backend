package com.gorent.gorent.DTOs;

public class ChangePrivacySettings {
    Boolean showFullName;
    Boolean showLocation;
    Boolean showPhone;
    Boolean showEmail;
    Boolean showDob;
    public Boolean getShowEmail() {
        return showEmail;
    }
    public void setShowEmail(Boolean showEmail) {
        this.showEmail = showEmail;
    }
    public Boolean getShowFullName() {
        return showFullName;
    }
    public void setShowFullName(Boolean showFullName) {
        this.showFullName = showFullName;
    }
    public Boolean getShowLocation() {
        return showLocation;
    }
    public void setShowLocation(Boolean showLocation) {
        this.showLocation = showLocation;
    }
    public Boolean getShowPhone() {
        return showPhone;
    }
    public void setShowPhone(Boolean showPhone) {
        this.showPhone = showPhone;
    }
    public Boolean getShowDob() {
        return showDob;
    }
    public void setShowDob(Boolean showDob) {
        this.showDob = showDob;
    }
}
