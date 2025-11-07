package com.smallworlds.widget.spintowin.model;

import org.jooq.Record;

public class SpinPriceDetails {
    public Number spins;
    public Number price;

    public SpinPriceDetails(Number spins, Number price) {
        this.spins = spins;
        this.price = price;
    }

    public SpinPriceDetails(Record record) {
        this.spins = record.getValue("spins", Number.class);
        this.price = record.getValue("price", Number.class);


    }

}
