package com.genius.employee.activity.leaveapplication.model;

public class DropDownListModel {
    public String Name;
    public long ID;

    public DropDownListModel(String name, long ID) {
        this.Name = name;
        this.ID = ID;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public long getID() {
        return ID;
    }

    public void setID(long ID) {
        this.ID = ID;
    }
}
