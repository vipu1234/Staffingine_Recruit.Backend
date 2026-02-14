package com.staffingen.project.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStats {
    private String sourced;
    private String mandates;
    private String automation;
    private String hires;
}