package com.smallworlds.service.result.mission;

import org.red5.io.utils.ObjectMap;

import java.util.ArrayList;
import java.util.HashMap;

public class MissionKeys {
    public ArrayList<Object> missionInfo = new ArrayList<>();
    public ObjectMap<Object, Object> missionChainInfo = new ObjectMap<>();
//    ArrayList<String> missionChainInfo;
    ArrayList<String> activeMissionInfo;
    ArrayList<String> featuredMissionChainInfo;

    public MissionKeys() {
        super();
    }

    public ArrayList<Object> getMissionInfo() {
        ArrayList<String> missionInfo = new ArrayList<>();
        missionInfo.add("missionchain_desc");
        missionInfo.add("active");
        missionInfo.add("avatar_fname");
        missionInfo.add("missionchain_xpleveltype_id");
        missionInfo.add("missionchain_min_xplevel");
        missionInfo.add("missionchain_entry_tokens");
        missionInfo.add("avatar_lname");
        missionInfo.add("missionchain_activation_group");
        missionInfo.add("avatar_name_instance");
        missionInfo.add("missionchain_follow_on_missionchain_id");
        missionInfo.add("missionchain_panel_style");
        missionInfo.add("missionchain_follow_on_automatic");
        missionInfo.add("missionchain_expires");
        missionInfo.add("missionchain_completed_desc");
        missionInfo.add("missionchain_title");
        missionInfo.add("missionchain_id");
        missionInfo.add("missionchain_total_plays");
        missionInfo.add("missionchain_rating");
        missionInfo.add("missionchain_votes");
        missionInfo.add("average_time");
        missionInfo.add("cooloff");
        missionInfo.add("missionchain_cooldown_time_override");
        missionInfo.add("already_active");
        missionInfo.add("mission_owner");
        missionInfo.add("too_many_active_missions");
        missionInfo.add("avatar_head_postfix");
        missionInfo.add("avatar_thumb_postfix");
        missionInfo.add("avatar_snapshot_postfix");
        this.missionInfo.add(missionInfo);
        return this.missionInfo;
    }



}
