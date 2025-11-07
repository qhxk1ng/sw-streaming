package com.smallworlds.widget.spintowin.model;

import com.smallworlds.util.ConnectionConfiguration;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.types.ULong;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Objects;

import static com.smallworlds.db.api.Tables.S2W_PRIZES;

public class SpinPrizeCategory {
    public String id;
    public String desc;
    public int count;
    public int weighting;
    public int background;
    public ArrayList<SpinPrize> prizes;

    public SpinPrizeCategory() {
    }

    public SpinPrizeCategory(String id, String desc, int count, int weighting, int background, ArrayList<SpinPrize> prizes) {
        this.id = id;
        this.desc = desc;
//        this.count = count;
//        this.weighting = weighting;
        this.background = background;
        this.prizes = prizes;
    }

    public SpinPrizeCategory(Record record, boolean display) {
          //($display == true) ? s2wPrize::where('categoryId', $data->id)->where('isInPreviewList', true)->get()->map(function($prize) {
        //        return new SpinPrize($prize);
        //     }) : s2wPrize::where('categoryId', $data->id)->get()->map(function($prize) {
        //           return new SpinPrize($prize);
        //        });

        this.id = Objects.requireNonNull(record.get("id")).toString();
        this.desc = Objects.requireNonNull(record.get("name")).toString();
        // double to int
        this.count = (int) (record.get("count"));
        this.weighting = (int) (record.get("weighting"));
        this.background = (int)(record.get("background"));

            ArrayList<SpinPrize> prizes = new ArrayList<>();
            try (Connection connection = ConnectionConfiguration.getConnection()) {
                DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
                if (display) {
                    ctx.select().from(S2W_PRIZES).where(S2W_PRIZES.CATEGORYID.eq(ULong.valueOf(Objects.requireNonNull(record.get("id")).toString()))).and(S2W_PRIZES.ISINPREVIEWLIST.isTrue()).fetch().forEach(result -> {
                        prizes.add(new SpinPrize(result));
                    });
                }
                else {
                    ctx.select().from(S2W_PRIZES).where(S2W_PRIZES.CATEGORYID.eq(ULong.valueOf(String.valueOf(record.get("id"))))).fetch().forEach(result -> {
                        prizes.add(new SpinPrize(result));
                    });
                }
                } catch (Exception e) {
                e.printStackTrace();
            }
            this.prizes = prizes;
    }
}
