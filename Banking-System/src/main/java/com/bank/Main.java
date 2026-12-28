package com.bank;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        Signup1 s1 = new Signup1();
        Signup2 s2 = new Signup2();
        Signup3 s3 = new Signup3();
        VerificationPage verify = new VerificationPage();
        LoginPage login = new LoginPage();
        DashBoardPage dash = new DashBoardPage();
        GoalsPage goals = new GoalsPage();
        AdminPage admin = new AdminPage();

        try {
            s1.startDraft("FORM-103", "Lord Emprorer Doom", "doom@day.com", "Battlefield");
            s2.attachKyc("FORM-103", "PAN-Doom", "SAVINGS");
            var DoomCreds = s3.completeSignup("FORM-103", BigDecimal.valueOf(10000));
            verify.verifyOtp(DoomCreds.cardNo(), DoomCreds.otp());
            login.login(DoomCreds.cardNo(), DoomCreds.rawPin());

            s1.startDraft("FORM-104", "Thor", "thor@stormbreaker.com", "New Jersey");
            s2.attachKyc("FORM-104", "PAN-Thor", "CURRENT");
            var thorCreds = s3.completeSignup("FORM-104", BigDecimal.valueOf(2000));
            verify.verifyOtp(thorCreds.cardNo(), thorCreds.otp());

            Goal emergency = goals.createGoal(DoomCreds.cardNo(), "Emergency Fund", BigDecimal.valueOf(5000));
            goals.lockFunds(DoomCreds.cardNo(), emergency.getId(), BigDecimal.valueOf(3000));

            dash.deposit(DoomCreds.cardNo(), BigDecimal.valueOf(1500));
            dash.fastCash(DoomCreds.cardNo(), 1);
            dash.transfer(DoomCreds.cardNo(), thorCreds.cardNo(), BigDecimal.valueOf(2500));

            System.out.println("Tony balance : " + dash.balance(DoomCreds.cardNo()));
            System.out.println("Peter balance : " + dash.balance(thorCreds.cardNo()));
            System.out.println("Tony recent txns : " + dash.miniStatement(DoomCreds.cardNo()));

            admin.setFrozen(thorCreds.cardNo(), true);
            System.out.println("Thor frozen? " + admin.isFrozen(thorCreds.cardNo()));
        } finally {
            BankStore.shutdown();
        }
    }
}
