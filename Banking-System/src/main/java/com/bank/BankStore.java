package com.bank;

import jakarta.persistence.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class BankStore {
    public static final class SignupDraft{
        public String formNo;
        public String fullName;
        public String email;
        public String address;
        public String panOrId;
        public String accountType = "SAVINGS";
    }
    private static final EntityManagerFactory EMF = Persistence.createEntityManagerFactory("bankPU");

    public static final Map<String, SignupDraft> DRAFTS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, ReentrantLock> CARD_LOCKS = new ConcurrentHashMap<>();

    private BankStore(){}
    public static EntityManager em(){
        return EMF.createEntityManager();

    }
    public static ReentrantLock lockFor(String cardNo){
        return CARD_LOCKS.computeIfAbsent(cardNo, k -> new ReentrantLock());
    }
    public static Account findByCardNo(EntityManager em, String cardNo){
        List<Account> list = em.createQuery(
                        "SELECT a FROM Account a WHERE a.cardNo = :cardNo", Account.class)
                .setParameter("cardNo", cardNo)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }
    public static List<Txn> recentTxns(EntityManager em, String cardNo, int limit){
        return em.createQuery(
                "SELECT t FROM Txn t WHERE t.cardNo = :cardNo ORDER BY t.id DESC", Txn.class
        )
                .setParameter("cardNo", cardNo)
                .setMaxResults(limit)
                .getResultList();
    }
    public static List goalsForCard(EntityManager em, String cardNo){
        return em.createQuery(
                "SELECT g FROM Goal g WHERE g.cardNo = :cardNo ORDER BY g.id ASC"
        )
                .setParameter("cardNo", cardNo)
                .getResultList();
    }
    public static String hashPin(String pin){
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(pin.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for(byte b : digest){
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        }catch (Exception e){
            throw new IllegalStateException("Unable to hash PIN", e);
        }
    }
    public static void shutdown(){
        if(EMF.isOpen()){
            EMF.close();
        }
    }

}
