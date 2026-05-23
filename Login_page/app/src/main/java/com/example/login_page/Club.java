package com.example.login_page;

import java.io.Serializable;

public class Club implements Serializable {
    private String name;
    private String members;
    private String icon;
    private boolean isSelected = false;

    public Club(String name, String members, String icon) {
        this.name = name;
        this.members = members;
        this.icon = icon;
    }

    public String getName() { return name; }
    public String getMembers() { return members; }
    public String getIcon() { return icon; }
    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
}
