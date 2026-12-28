package com.bank;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class GoalsPage {
    public Goal createGoal(String cardNo, String title, BigDecimal targetAmount) {
        if (cardNo == null || cardNo.isBlank()) {
            throw new IllegalArgumentException("cardNo must not be null");
        }
        EntityManager em = BankStore.em();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Goal goal = new Goal(cardNo, title, targetAmount);
            em.persist(goal);
            tx.commit();
            return goal;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void lockFunds(String cardNo, Long goalId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        ReentrantLock lock = BankStore.lockFor(cardNo);
        lock.lock();
        EntityManager em = BankStore.em();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Account acc = BankStore.findByCardNo(em, cardNo);
            Goal goal = em.find(Goal.class, goalId);
            if (acc == null || goal == null || !cardNo.equals(goal.getCardNo())) {
                throw new IllegalArgumentException("Invalid account or goal");
            }
            if (acc.isFrozen() || !acc.isVerified()) {
                throw new IllegalStateException("Account must be verified and unfrozen");
            }
            if (acc.availableBalance().compareTo(amount) < 0) {
                throw new IllegalStateException("Not enough unlocked balance");
            }
            acc.setLockedForGoals(acc.getLockedForGoals().add(amount));
            goal.setLockedAmount(goal.getLockedAmount().add(amount));
            em.persist(new Txn(cardNo, "GOAL_LOCK", amount, null, "Locked for goal: " + goal.getTitle()));
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
            lock.unlock();
        }
    }

    public List<Goal> listGoals(String cardNo) {
        EntityManager em = BankStore.em();
        try {
            return BankStore.goalsForCard(em, cardNo);
        } finally {
            em.close();
        }
    }
}
