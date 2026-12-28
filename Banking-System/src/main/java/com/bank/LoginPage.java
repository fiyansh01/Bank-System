package com.bank;
import jakarta.persistence.EntityManager;

public class LoginPage {
    public Account login(String cardNo, String rawPin){
        EntityManager em = BankStore.em();
        try{
            Account acc = BankStore.findByCardNo(em, cardNo);
            if(acc == null){
                throw new IllegalArgumentException("Account not found");
            }
            if(!acc.isVerified()){
                throw new IllegalStateException("Account is not OTP-verified yet");

            }
            if(acc.isFrozen()){
                throw new IllegalStateException("Account is frozen by admin");
            }
            if(!acc.getPinHash().equals(BankStore.hashPin(rawPin))){
                throw new IllegalArgumentException("Invalid PIN");
            }
            return acc;
        }finally {
            em.close();
        }
    }
}
