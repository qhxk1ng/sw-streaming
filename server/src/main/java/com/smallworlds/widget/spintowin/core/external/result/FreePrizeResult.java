package com.smallworlds.widget.spintowin.core.external.result;

import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.util.ConnectionConfiguration;
import com.smallworlds.widget.spintowin.model.SpinPrize;
import com.smallworlds.widget.spintowin.model.SpinPrizeCategory;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.types.ULong;

import java.util.ArrayList;
import java.util.List;

import static com.smallworlds.db.api.tables.S2wTimings.S2W_TIMINGS;

public class FreePrizeResult extends ServiceResult {
    public SpinPrize prize;
    public ArrayList<SpinPrizeCategory> categories;
    public double cooldown;
    public <E> FreePrizeResult(Record prize, List<E> map) {
//        this.prize = new ArrayList<>();
        this.categories = new ArrayList<>();
        //s2wTiming::where('id', 1)->first()->duration;
        DSLContext ctx = DSL.using(ConnectionConfiguration.getConnection(), SQLDialect.MARIADB);
        this.cooldown = ctx.select().from(S2W_TIMINGS).where(S2W_TIMINGS.ID.eq(ULong.valueOf(1))).fetchOne(S2W_TIMINGS.DURATION);
//        prize.forEach(result -> {
            this.prize = new SpinPrize(prize);
//        });
        map.forEach(result -> {
            this.categories.add((SpinPrizeCategory) result);
        });

    }
}
// Path: src/main/java/com/smallworlds/widget/spintowin/core/external/result/FreePrizeResult.java