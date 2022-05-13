package com.dmitry.entity;

import java.util.List;
import java.util.Set;

import javax.persistence.DiscriminatorColumn;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.PrimaryKeyJoinColumn;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//@Entity
//@PrimaryKeyJoinColumn(name = "id")
//public class Manager extends User {
//
//    private String projectName;
//
//    @Builder
//    public Manager(Long id, PersonalInfo personalInfo, String username, String info, Role role, Company company, Profile profile, List<UserChat> userChats, String projectName) {
//        super(id, personalInfo, username, role, company, profile, userChats);
//        this.projectName = projectName;
//    }
//}
