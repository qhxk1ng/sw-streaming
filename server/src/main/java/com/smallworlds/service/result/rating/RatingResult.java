package com.smallworlds.service.result.rating;

import com.smallworlds.service.result.ServiceResult;

public class RatingResult extends ServiceResult {
    // NOT Supported in newer versions of SmallWorlds!
    public Number votes;
    public String spaceType;
    public boolean hasRated;
    public Number rating;

    public RatingResult() {
        super();
    }

    public RatingResult(Number votes, String spaceType, boolean hasRated, Number rating) {
        super();
        this.votes = votes;
        this.spaceType = spaceType;
        this.hasRated = hasRated;
        this.rating = rating;
    }

}
