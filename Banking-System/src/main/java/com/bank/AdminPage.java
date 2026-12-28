package com.bank;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.concurrent.locks.ReentrantLock;

public class AdminPage {
    public void setFrozen(String cardNo, boolean frozen){
        ReentrantLock lock = BankStore.lockFor(cardNo);
        lock.lock();
        EntityManager em = BankStore.em();
        EntityTransaction tx = em.getTransaction();
        try{
            tx.begin();
            Account acc = BankStore.findByCardNo(em, cardNo);
            if(acc == null){
                throw new IllegalArgumentException("Account not found : " + cardNo);

            }
            acc.setFrozen(frozen);
            tx.commit();

        }catch (RuntimeException e){
            if(tx.isActive()) tx.rollback();
            throw e;
        }finally {
            em.close();
            lock.unlock();
        }
    }
    public boolean isFrozen(String cardNo){
        EntityManager em = BankStore.em();
        try{
            Account acc = BankStore.findByCardNo(em, cardNo);
            return acc != null && acc.isFrozen();
        }finally {
            em.close();
        }
    }

}
