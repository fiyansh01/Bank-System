package com.bank;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SAVINGS")
public class SavingAccount extends Account {
    @Override
    public String getAccontType() {
        return "SAVINGS";
    }
}
