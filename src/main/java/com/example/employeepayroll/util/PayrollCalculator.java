package com.example.employeepayroll.util;

import com.example.employeepayroll.model.Employee;

public class PayrollCalculator {

    // HRA = 20%, DA = 15%, PF = 12%
    public static void calculate(Employee emp) {

        double basic = emp.getBasicSalary();

        double hra = 0.20 * basic;
        double da = 0.15 * basic;
        double pf = 0.12 * basic;

        double gross = basic + hra + da;
        double net = gross - pf;

        emp.setHra(hra);
        emp.setDa(da);
        emp.setPf(pf);
        emp.setGrossSalary(gross);
        emp.setNetSalary(net);
    }
}
