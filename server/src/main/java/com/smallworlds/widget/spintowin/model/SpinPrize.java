package com.smallworlds.widget.spintowin.model;

import com.smallworlds.entities.Items;
import com.smallworlds.util.ConnectionConfiguration;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.types.UInteger;

import java.sql.Connection;
import java.util.Objects;

import static com.smallworlds.db.api.Tables.*;

public class SpinPrize {
    public Number modelPriceGold;
    public Number modelPriceTokens;
    public String categoryId;
    public boolean display;
    public boolean braggable;
    public String id;
    public String modelId;
    public String modelName;
    public Number tokens;
    public Object modelEmote;
    public Number gold;
    public String modelIcon;
    public Number modelCount;

    public SpinPrize(Record result) {
        if (result == null) {
            return;
        }
        switch (Objects.requireNonNull(result.get("type")).toString()) {
            case "2.0":
                this.modelIcon = "ui/attributes/icon_gold.png";
                break;
            case "3.0":
                this.modelIcon = "ui/attributes/icon_tokens.png";
                break;
        }

            if (result.get("modelId") != null)
            {
                if (getItems(result) != null){
                Items Items = getItems(result);
                assert Items != null;
                this.modelEmote = Items.getModel_tags().contains("emote");

                this.modelPriceGold = Items.getModel_price_gold();
                this.modelPriceTokens =Items.getPriceTokens();
                this.modelIcon = Items.getModel_icon();
                this.modelName = Items.getModel_desc();
                }
            }
            else {
                this.modelEmote = null;
                this.modelPriceGold = null;
                this.modelPriceTokens = null;
                this.modelName = null;
            }

        this.categoryId = result.get(S2W_PRIZES.CATEGORYID).toString();
            Byte display = (Byte) result.get("isInPreviewList");
            this.display = display == 1;
//        this.display = Objects.equals(result.get("isInPreviewList"), "1");
        Byte braggable = (Byte) result.get("isBraggable");
        this.braggable = braggable == 1;
        this.id = String.valueOf(result.get("id"));
        this.modelId = (result.get("modelId") == null) ? "" : String.valueOf(result.get("modelId"));
        this.tokens = (result.get(S2W_PRIZES.TOKENS) == null) ? 0 : Integer.parseInt(String.valueOf(result.get(S2W_PRIZES.TOKENS)));
        this.gold = (result.get("gold") == null) ? 0 : Integer.parseInt(String.valueOf(result.get("gold")));
        this.modelCount = (result.get("modelCount") == null) ? null : (Number) result.get("modelCount");
    }

    public Items getItems(Record result) {
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            Record record = ctx.select().from(ITEMS).where(ITEMS.MODEL_ID.eq(UInteger.valueOf(String.valueOf(result.get("modelId"))))).fetchAny();
            if (record != null)
            {
                return ctx.select().from(ITEMS).where(ITEMS.MODEL_ID.eq(UInteger.valueOf(String.valueOf(result.get("modelId"))))).fetchOneInto(Items.class);
            }
            else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
