package com.bank;

public class Signup1 {
    public void startDraft(String formNo, String fullName, String email, String address){
        if(formNo == null || formNo.isEmpty()){
            throw new IllegalArgumentException("formNo is required");
        }
        BankStore.SignupDraft draft = new BankStore.SignupDraft();
        draft.formNo = formNo.trim();
        draft.fullName = fullName.trim();
        draft.email = email.trim();
        draft.address = address == null ? "" : address.trim();

        BankStore.DRAFTS.put(draft.formNo, draft);
    }
}
