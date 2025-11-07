package com.smallworlds.service.result;

import com.smallworlds.widget.spintowin.model.SpinPriceDetails;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//TODO
public class ListResult extends ServiceResult{
    public Object[] list = new Object[0];
    public ListResult() {
        super();
    }
    public ListResult(Object[] list) {
        super();
        this.list = list;
    }
    public ListResult(ArrayList list) {
        super();
        this.list = list.toArray();
    }


    public ListResult(List<Map<String, Object>> searchableItems) {
        super();
        this.list = searchableItems.toArray();
    }

    public ListResult(List<SpinPriceDetails> spinPriceDetails, Object o) {
        super();
        this.list = spinPriceDetails.toArray();
    }



//    public ListResult(ArrayList<Entry> entries) {
//        super();
//        this.list = entries.toArray();
//    }
}
