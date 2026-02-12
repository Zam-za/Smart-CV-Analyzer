package com.smartcv;

public class ExperienceEntry {
    protected String companyTitle;
    protected String roleTitle;
    protected String roleDates;

    public String setCompanyTitle(String companyTitle) {
        this.companyTitle = companyTitle;
        return companyTitle;
    }

    public String setRoleTitle(String roleTitle) {
        this.roleTitle = roleTitle;
        return roleTitle;
    }

    public String setRoleDates(String roleDates) {
        this.roleDates = roleDates;
        return roleDates;
    }

    public String getCompanyTitle(){
        return companyTitle;
    }

    public String getRoleTitle(){
        return roleTitle;
    }

    public String getRoleDates(){
        return roleDates;
    }
}
