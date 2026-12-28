package com.bank;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.concurrent.locks.ReentrantLock;

public class VerificationPage {
    public boolean verifyOtp(String cardNo, String inputOtp){
        ReentrantLock lock = BankStore.lockFor(cardNo);
        lock.lock();
        EntityManager em = BankStore.em();
        EntityTransaction tx = em.getTransaction();
        try{
            tx.begin();
            Account acc = BankStore.findByCardNo(em, cardNo);
            if(acc == null){
                tx.rollback();
                return false;
            }
            if(!acc.getOtpCode().endsWith(inputOtp)){
                tx.rollback();
                return false;
            }
            acc.setVerified(true);
            tx.commit();
            return true;
        }catch (RuntimeException e){
            if(tx.isActive()) tx.rollback();
            throw e;
        }finally {
            em.close();
            lock.unlock();
        }
    }

}
