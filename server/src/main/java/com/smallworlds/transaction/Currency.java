package com.smallworlds.transaction;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class Currency {
    public static final String GOLD = "gold";
    public static final String TOKENS = "tokens";

    private String currency;
    private int amount;
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    public Currency(int amount, String currency) {
        this.amount = amount;
        this.currency = currency;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        String oldCurrency = this.currency;
        this.currency = currency;
        pcs.firePropertyChange("currency", oldCurrency, currency);
    }

    public String getCurrencyDesc() {
        return this.currency.equals(GOLD) ? "Gold" : "Tokens";
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        int oldAmount = this.amount;
        this.amount = amount;
        pcs.firePropertyChange("amount", oldAmount, amount);
    }

    public String getCurrencyIconStyle() {
        return this.currency.equals(GOLD) ? "inWorldPriceIcon" : "inWorldTokensIcon";
    }

    public String getCurrencyIconStyleSm() {
        return this.currency.equals(GOLD) ? "inWorldPriceIconSmall" : "inWorldTokensIconSmall";
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }
}
