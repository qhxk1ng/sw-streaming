package com.smallworlds.daoimpl;

import com.smallworlds.entities.User;
import com.smallworlds.service.errors.ErrorCodes;
import com.smallworlds.service.result.ErrorResult;
import com.smallworlds.service.result.ListResult;
import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.util.ConnectionConfiguration;
import com.smallworlds.websocket.WebSocketChatDataListener;
import com.smallworlds.widget.spintowin.core.external.result.FreePrizeResult;
import com.smallworlds.widget.spintowin.core.external.result.InitStateResult;
import com.smallworlds.widget.spintowin.model.SpinPriceDetails;
import com.smallworlds.widget.spintowin.model.SpinPrizeCategory;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.types.UInteger;
import org.jooq.types.ULong;
import org.red5.net.websocket.WebSocketConnection;

import java.sql.Connection;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.smallworlds.db.api.Tables.*;
import static com.smallworlds.db.api.tables.Users.USERS;
import static com.smallworlds.websocket.WebSocketMethods.handleBalance;

public class s2wDaoImpl {
    public static Object getInitState(Object[] params) {
        try {
            User loggedInUser = (User) params[0];
//            ArrayList<WinnerItem> recentWinners = new ArrayList<>();
//            ArrayList<SpinPrizeCategory> deluxePrizes = new ArrayList<>();
            Number deluxeSpinsRemaining = 0;
            Number cooldownTimeRemaining = 0;

//            Users::find(session('user')), json_decode(s2wCat::where('isDeluxe', true)->where('active', true)->get()->map(function ($cat) {
//                return new SpinPrizeCategory($cat, true);
            try (Connection connection = ConnectionConfiguration.getConnection()) {
                DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
                deluxeSpinsRemaining = ctx.select().from(USERS).where(USERS.ID.eq(UInteger.valueOf(loggedInUser.getId())))
                        .fetchOne(USERS.DELUXESPINSREMAINING);
                cooldownTimeRemaining = timeRemaining(ctx.select().from(USERS).where(USERS.ID.eq(UInteger.valueOf(loggedInUser.getId())))
                        .fetchOne(USERS.COOLDOWNTIMEREMAINING));
                Result<Record> result = ctx.select().from(S2W_CATEGORIES)
                        .where(S2W_CATEGORIES.ISDELUXE.eq((byte) 1))
                        .and(S2W_CATEGORIES.ACTIVE.eq((byte) 1))
                        .fetch();

                ArrayList<SpinPrizeCategory> deluxePrizes = result.stream()
                        .map(record -> new SpinPrizeCategory(record, true)).collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

                return new InitStateResult(new ArrayList<>(),  deluxePrizes, deluxeSpinsRemaining, cooldownTimeRemaining);
            } catch (Exception e) {
                e.printStackTrace();
                return new ServiceResult(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new InitStateResult();
        }
    }

    public static double timeRemaining(LocalDateTime cooldown) {
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        if (cooldown == null) {
            return 0.0;
        }
        double cooldownTime;
        long timeRemaining;
        try (Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            cooldownTime = ctx.select().from(S2W_TIMINGS).where(S2W_TIMINGS.ID.eq(ULong.valueOf(1))).fetchOne(S2W_TIMINGS.DURATION);
            timeRemaining = Duration.between(cooldown, now).getSeconds();
        } catch (Exception e) {
            throw new RuntimeException("Error while accessing the database", e);
        }
        if (timeRemaining > cooldownTime) {
            return 0.0;
        } else {
            return cooldownTime - timeRemaining;
        }
    }

    public static Object getFreePrize(Object[] params) {
        User user = (User) params[0];
            DSLContext ctx = DSL.using(ConnectionConfiguration.getConnection(), SQLDialect.MARIADB);

        // Check if user has a cooldown

//        LocalDateTime cooldown = (user.getCooldownTimeRemaining().toLocalDateTime() != null) ? user.getCooldownTimeRemaining().toLocalDateTime() : null;
       if (user.getCooldownTimeRemaining() != null) {
            LocalDateTime cooldown = user.getCooldownTimeRemaining().toLocalDateTime();
            double remainingTime = timeRemaining(cooldown);
            if (remainingTime > 0) {
                return new ErrorResult(ErrorCodes.INTERNAL_ERROR);
            }
        }
//        else {
            // Set cooldown time to now
            user.setCooldownTimeRemaining(Timestamp.valueOf(LocalDateTime.now()));
            ctx.update(USERS).set(USERS.COOLDOWNTIMEREMAINING, user.getCooldownTimeRemaining().toLocalDateTime()).where(USERS.ID.eq(UInteger.valueOf(user.getId()))).execute();
//        }
        // Get categories
        Result<Record> categories = ctx.select().from(S2W_CATEGORIES)
                .where(S2W_CATEGORIES.ISDELUXE.isFalse())
                .and(S2W_CATEGORIES.ACTIVE.isTrue())
                .fetch();

        // Calculate weights
        double totalWeight = 0.0;
        List<Double> currWeightArray = new ArrayList<>();
        List<Double> weightValue = new ArrayList<>();
        for (Record category : categories) {
            double weight = category.get(S2W_CATEGORIES.WEIGHTING);
            totalWeight += weight;
            double currWeight = weight / totalWeight * 100;
            if (currWeight >= 1) currWeight = roundDec(currWeight, 0);
            else if (currWeight >= 0.1) currWeight = roundDec(currWeight, 1);
            else if (currWeight >= 0.01) currWeight = roundDec(currWeight, 2);
            else currWeight = roundDec(currWeight, 3);

            currWeightArray.add(currWeight);
            weightValue.add(weight);
        }

        // Select a random category based on weights
        int randoCatKey = percentWeightedRandom(weightValue);
        Record selectedCategory = categories.get(randoCatKey);

        // Get prizes for the selected category
        Result<Record> prizes = ctx.select().from(S2W_PRIZES)
                .where(S2W_PRIZES.CATEGORYID.eq(selectedCategory.get(S2W_CATEGORIES.ID)))
                .fetch();

        // Check if there are any prizes
        if (prizes.isEmpty()) {
            return new ServiceResult(false, ErrorCodes.SPIN_PRIZE_NOT_FOUND);
        }
        // Select a random prize
        Record prize = prizes.get(new Random().nextInt(prizes.size()));
        // Update user balance based on prize type
        Double v = prize.get(S2W_PRIZES.TYPE);
        if (v == 1.0) {// ITEM
        } else if (v == 2.0) {// GOLD
            user.setGoldBalance(Long.parseLong(user.getGoldBalance() + prize.get(S2W_PRIZES.GOLD)));
            ctx.update(USERS).set(USERS.GOLDBALANCE, user.getGoldBalance()).where(USERS.ID.eq(UInteger.valueOf(user.getId()))).execute();
        } else if (v == 3.0) {// TOKENS
//            user.setTokenBalance(user.getTokenBalance() + Long.parseLong(prize.get(S2W_PRIZES.TOKENS)));
            long tokens = user.getTokenBalance();
            tokens += Long.parseLong(prize.get(S2W_PRIZES.TOKENS));
            ctx.update(USERS).set(USERS.TOKENBALANCE, tokens).where(USERS.ID.eq(UInteger.valueOf(user.getId()))).execute();
        }
        WebSocketConnection connections;
        connections = WebSocketChatDataListener.getConnection("default");
        if (connections != null) {
            handleBalance(connections);
        }

        // TODO: Implement the remaining part of the code related to sending requests to the server

        return new FreePrizeResult(prize, categories.map(category -> new SpinPrizeCategory(category,false)));
    }

    private static int percentWeightedRandom(List<Double> weightValue) {
        int rand = new Random().nextInt((int) weightValue.stream().mapToDouble(Double::doubleValue).sum());
        for (int i = 0; i < weightValue.size(); i++) {
            rand -= weightValue.get(i);
            if (rand <= 0) {
                return i;
            }
        }
        return 0;
    }

    private static double roundDec(double currWeight, int dec) {
        //$loc3_ = pow(10,$param2);
        //        return round($param1 * $loc3_) / $loc3_;
        return Math.round(currWeight * 100) / 100;
    }

    public static Object getSpinPrices(Object[] objects) {
        try(Connection connection = ConnectionConfiguration.getConnection()) {
            DSLContext ctx = DSL.using(connection, SQLDialect.MARIADB);
            Result<Record> result = ctx.select().from(S2W_SPIN_PRICE_DETAILS).fetch();
            // utilize SpinPriceDetails class
            List<SpinPriceDetails> spinPriceDetails = result.stream()
                    .map(SpinPriceDetails::new).collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

            return new ListResult(spinPriceDetails, "spinPriceDetails");

        } catch (Exception e) {
            e.printStackTrace();
            return new ServiceResult(false);
        }
    }

    public static Object purchaseDeluxeSpins(Object[] objects) {
        return null;
    }

//    private function percent_weighted_random($percentages)
//    {
//        $rand = mt_rand(1, (int) array_sum($percentages));
//        foreach ($percentages as $key => $percentage)
//        {
//            $rand -= $percentage;
//            if ($rand <= 0)
//                return $key;
//        }
//    }
}