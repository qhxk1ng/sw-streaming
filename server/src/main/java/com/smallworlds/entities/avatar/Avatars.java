package com.smallworlds.entities.avatar;

import org.jooq.types.UInteger;
import org.red5.io.utils.ObjectMap;

import java.sql.Timestamp;
import java.util.ArrayList;

public class Avatars {
	private String avatar_id;
	private String firstName;
	private String lastName;
	private String gender;
	private int nameInstance;
	private String fullName;
	private boolean takePet;
	private String thumbUrl;
	private String snapUrl;
	private String config;
	private String bio;
	private String cid;
	private String model;
	private int owner_id;
	private boolean hasAuthenticator = false;
	private int cp;
	private int cplevel;
	private String selectedCPThemeKey;
	private String overrideCPRankMinCL;
	private String bonus;
	private boolean bonusCapped;
	private Timestamp joinDate;
	private ArrayList<ObjectMap<Object, Object>> profileDataTexts;
	private ArrayList<ObjectMap<Object, Object>> profileDataFields;
	private boolean roleOfficer;
	private boolean roleEdit;
	private boolean roleAccess;
	private String item = "";
	private String widget = "";
	private String widgetIcon = "";
	private boolean afk = false;
	private boolean dnd = false;
	private Number speechBubble = 0;
	private boolean dirtySnapshot = false;
	private Number alertFilter = 1;
	private String headPostfix;
	private String snapshotPostfix;
	private String thumbPostfix;
	private ArrayList<ObjectMap<Object, Object>> xpLevels;
	private Number speedScale = 1;
	private Number speed = 1;
	private ObjectMap<String, Boolean> permissions;
	private Number goldBalance;
	private Number tokenBalance;

	public String getCid() {
		return cid;
	}
	public void setCid(String cid) {
		this.cid = cid;
	}
	public String getBio() {
		return bio;
	}
	public int getOwner_id() {
		return owner_id;
	}
	public void setOwner_id(int owner_id) {
		this.owner_id = owner_id;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	public int getNameInstance() {
		return nameInstance;
	}

	public void setNameInstance(int nameInstance) {
		this.nameInstance = nameInstance;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public boolean isTakePet() {
		return takePet;
	}

	public void setTakePet(boolean takePet) {
		this.takePet = takePet;
	}

	public String getThumbUrl() {
		return thumbUrl;
	}

	public void setThumbUrl(String thumbUrl) {
		this.thumbUrl = thumbUrl;
	}

	public String getSnapUrl() {
		return snapUrl;
	}

	public void setSnapUrl(String snapUrl) {
		this.snapUrl = snapUrl;
	}

	public String getConfig() {
		return config;
	}

	public void setConfig(String config) {
		this.config = config;
	}

	public String getHeadPostfix() {
		return headPostfix;
	}

	public void setHeadPostfix(String headPostfix) {
		this.headPostfix = headPostfix;
	}

	public String getSnapshotPostfix() {
		return snapshotPostfix;
	}

	public void setSnapshotPostfix(String snapshotPostfix) {
		this.snapshotPostfix = snapshotPostfix;
	}

	public int getHomeSpaceId() {
		return homeSpaceId;
	}

	public void setHomeSpaceId(int homeSpaceId) {
		this.homeSpaceId = homeSpaceId;
	}


	private int homeSpaceId;

	public String getAvatar_id() {
		return avatar_id;
	}
	public void setAvatar_id(String avatar_id) {
		this.avatar_id = avatar_id;
	}
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getGender() {
		return gender;
	}

	public void setGender(String gender)
	{this.gender = gender;}

	public final static String NPCMaleConfig = "";
	public final static String NPCFemaleConfig = "";
	public final static String AdvNPCMaleConfig = "eNqlVltv2jAU/isoz13JlRKprVTYuqrqTQRp2qNHDsTCsZHtjLJfPztOaOM4dNV4IZzv4uPj40Mu0W8kER9tgObAr7wSEfCuL9lOYkbFaKdCT8ffI5xfefNKwrcDZAXK2f7Z8LyRAGKgB7wp5IyzPTUMb9xRz5j0/YbugIJhKByGomEocUNLthtKQ0PBMBQOQ9EwFA9DJzKcDEMXw9B0GErd0JzRrMLSDWpEDFrOGWG82wU/CizBYj6rzuAObt0o/WOTrHSRCVptbTIQ+Y85PMFqqxzAQf8JhPRa9Xt9JbrER309urT7TJWhge+rcrcUBeayRzK7esd7QVTV1abdArTn8MSygkGvOPkh22LacG54Kc4eYCPOlowLZu+AICFAdLdgcW5VRW66jDpEcQnPFFzsFhrtrzz/fJo6OLO+47zAdLlnDnKLGL8gsM+NCTtDHZpVqqC0n2IXM57xxEXqey5YiRxJdiDjmMQWR43Erp8KiEwimiOeLwARi/8Aa6koS46oWDOuOkON2i9q+34cTN4+qZ4Br3rFNI4u9Kw4vP3oOi705O1Z/o/jHcJcyAOxdlaHd3gLB4v/FVaInOy2R1bJwrpSOpSVWK8C1MV/tyF5qIvkT8KkLVjiR/50EgfpRaIfQrO74NyP0iBKpn4YT/RDs1FH3Lpg3P5X0xHxCDmuyv6ZO4ZJG71Df4D0KuqaVm10AbnjBJyCJnxT/aq4XbQlprLP19EZqezrooeJY4VjuP4/f8G0Hrzj5r3g+jJHdAXttzn8+ilQLwvruu+8kQqqqhfqkjO+V7fAG6GmSzOK1MjUcxqRbVg710Z9v/BDPyDoVdVNu7XP40YTJ+9Ed4is9aWrVXrd6JhBcFT4lqDOtreOUbeaKEgGVca91cRHTRgaTfQJTTD1T2pClyY6vU7k0KT+p1OLk89kNnTWkffhKbwlYPpoj+mm4zluG3NsXmyv/wLhMm5P";
	public final static String AdvNPCFemaleConfig = "eNrlVktv4jAQ/itRztXyCJSt1CIVulBVlKIGqdqjRQZi4dis7SzNv1/bSWjjR0972hUHkvm+eXpm4lv0G0nEowPQDPhdvIcCEYint+wkMaMiOinh+vIe4ewunpcSflSQ5ihj55eaF0cCSA2t8CGXM87OtGbEvY72jMl+v6F7oEEYGoahJAyN/dCWnUJhaGgQhoZhKAlDozD0RYTXYWgShr6HoRs/NGc0LbH0gxoRQZNzRhjvdsGSQ2URX1RjcA91RtDu6J6aZIWH/AzZjJRg04FID/ktx9KmrmF3VA7BQ/8JhDi9ujRT0SUu6gnpEp9SVYmG8FQWp63IMZcOqc7sE2+DqCqtTVsAtEexZmnOnIxZVqVHTBvOPS/E1QoO4mrLuGAWOTCppjzeAV3hk5B4d+zylTTV0g0ihX24C1XSmVUlXWV15tsz85BbJDrfxf1v14lFeWalzB33YkmYEJWPu+WIij3jhcfXvRtY+qtE8oWCh32B6tCSicV5VMuN6AXXtfqIMN9iKjeY2t28ZsKOQYtmpWoF6gbRxeoohomP5Np8ZQWibsU7UG1xYue1JEgIEF2bdu4qSSErAlbufI7kpS6QWVoPsEPkS7sLVtIM6dcuLc0B6Jo5JVI7QOT2WK5UOxsgrOBdPwZ5Rrwiap6cyemylUBVCOgrIGIPDeylgj8aMRLvutA3/cnNeHT56X1eeeVdc6+6lH/Rnv4cW5kriVALFZeFm7anUq1U7XagTmP4FnAr9a143UpelUa8KfnJWbJ6wPxj94C47UHvR4+Hi9jcUtpx7TW3nelthugO2v+6f83TQF2B9lGum5WfEc/iCKlTAoLeVcNH5NOzui+pe4VSHGvLRucRkb1uEKP0hsgxMSr6aWAURmOPhukBx0+jHvDyodMYbzRGRiMZfPLTMym6mQ7/m0yTfzbTXtvGvfp6P/0DuVDWTQ==";

	public static int calcXP(int level, int levelType)
	{
		switch (levelType) {
			case 1, 2, 3, 4, 5 -> {
				if (level < 10)
					return level > 1 ? level * 60 : 0;
				if (level < 20) {
					return 600 + (level - 10) * 60;
				}
				if (level < 30) {
					return 1200 + (level - 20) * 120;
				}
				if (level < 40) {
					return 2400 + (level - 30) * 240;
				}
				if (level < 50) {
					return 4800 + (level - 40) * 480;
				}
				if (level <= 500) {
					return 9600 + (level - 50) * 480;
				}
				if (level == 700) {
					return 100000000;
				}
				if (level == 800) {
					return 200000000;
				}
				if (level == 900) {
					return 300000000;
				}
			}
			case 6,7 -> { return (int)(Math.floor(4 * Math.pow(level - 1,2)));}
			case 8 -> {
				return (int) (Math.round(0.1 * 4 * Math.pow(level - 1, 2.25)) * 10 + 60 * (level - 1));
			}
		}

		return 0;
	}
	public static int totalXP(int level, int levelType)
	{
		int total = 0;
		for (int i = 1; i < level; i++) {
			total += calcXP(i, levelType);
		}
		return total;
	}

	public boolean levelUp(int level, int levelType, int xp)
	{
		switch (levelType)
		{
			case 1,2,3,4-> {
				xp = xp + calcXP(level, levelType);
				if (xp >= totalXP(level + 1, levelType)) {
					return true;
				}

			}
		}
		return false;
	}

	public static int levelUpLevels(UInteger level, int levelType, int xp)
	{
		// based upon how much xp you have, how many levels do you gain?
		int levels = -1;
		int levelInt = level.intValue();
		switch (levelType)
		{
			case 1,2,3,4-> {
//				xp = xp + calcXP(levelInt, levelType);
				levels = 0;
				while (xp >= calcXP(levelInt + 1, levelType)) {
					levelInt++;
					levels++;
				}
			}
			case 8 -> {
//                xp = xp + calcXP(level, levelType);
				while (xp >= calcXP(levelInt, levelType)) {
					levelInt++;
					levels++;
				}
			}
		}
		return levels;
	}


    public boolean isDnd() {
        return dnd;
    }

    public void setDnd(boolean dnd) {
        this.dnd = dnd;
    }

    public boolean isAfk() {
        return afk;
    }

    public void setAfk(boolean afk) {
        this.afk = afk;
    }

    public String getWidgetIcon() {
        return widgetIcon;
    }

    public void setWidgetIcon(String widgetIcon) {
        this.widgetIcon = widgetIcon;
    }

    public String getWidget() {
        return widget;
    }

    public void setWidget(String widget) {
        this.widget = widget;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public boolean isDirtySnapshot() {
        return dirtySnapshot;
    }

    public void setDirtySnapshot(boolean dirtySnapshot) {
        this.dirtySnapshot = dirtySnapshot;
    }

    public Number getSpeechBubble() {
        return speechBubble;
    }

    public void setSpeechBubble(Number speechBubble) {
        this.speechBubble = speechBubble;
    }

    public Number getAlertFilter() {
        return alertFilter;
    }

    public void setAlertFilter(Number alertFilter) {
        this.alertFilter = alertFilter;
    }

    public String getThumbPostfix() {
        return thumbPostfix;
    }

    public void setThumbPostfix(String thumbPostfix) {
        this.thumbPostfix = thumbPostfix;
    }

    public ArrayList<ObjectMap<Object, Object>> getXpLevels() {
        return xpLevels;
    }

    public void setXpLevels(ArrayList<ObjectMap<Object, Object>> xpLevels) {
        this.xpLevels = xpLevels;
    }

    public ObjectMap<String, Boolean> getPermissions() {
        return permissions;
    }

    public void setPermissions(ObjectMap<String, Boolean> permissions) {
        this.permissions = permissions;
    }

    public Number getSpeed() {
        return speed;
    }

    public void setSpeed(Number speed) {
        this.speed = speed;
    }

    public Number getSpeedScale() {
        return speedScale;
    }

    public void setSpeedScale(Number speedScale) {
        this.speedScale = speedScale;
    }

    public boolean isRoleAccess() {
        return roleAccess;
    }

    public void setRoleAccess(boolean roleAccess) {
        this.roleAccess = roleAccess;
    }

    public boolean isRoleEdit() {
        return roleEdit;
    }

    public void setRoleEdit(boolean roleEdit) {
        this.roleEdit = roleEdit;
    }

    public boolean isRoleOfficer() {
        return roleOfficer;
    }

    public void setRoleOfficer(boolean roleOfficer) {
        this.roleOfficer = roleOfficer;
    }

    public ArrayList<ObjectMap<Object, Object>> getProfileDataFields() {
        return profileDataFields;
    }

    public void setProfileDataFields(ArrayList<ObjectMap<Object, Object>> profileDataFields) {
        this.profileDataFields = profileDataFields;
    }

    public ArrayList<ObjectMap<Object, Object>> getProfileDataTexts() {
        return profileDataTexts;
    }

    public void setProfileDataTexts(ArrayList<ObjectMap<Object, Object>> profileDataTexts) {
        this.profileDataTexts = profileDataTexts;
    }

    public Timestamp getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(Timestamp joinDate) {
        this.joinDate = joinDate;
    }

    public boolean isBonusCapped() {
        return bonusCapped;
    }

    public void setBonusCapped(boolean bonusCapped) {
        this.bonusCapped = bonusCapped;
    }

    public String getBonus() {
        return bonus;
    }

    public void setBonus(String bonus) {
        this.bonus = bonus;
    }

    public boolean isHasAuthenticator() {
        return hasAuthenticator;
    }

    public void setHasAuthenticator(boolean hasAuthenticator) {
        this.hasAuthenticator = hasAuthenticator;
    }

    public int getCp() {
        return cp;
    }

    public void setCp(int cp) {
        this.cp = cp;
    }

    public int getCplevel() {
        return cplevel;
    }

    public void setCplevel(int cplevel) {
        this.cplevel = cplevel;
    }

    public String getSelectedCPThemeKey() {
        return selectedCPThemeKey;
    }

    public void setSelectedCPThemeKey(String selectedCPThemeKey) {
        this.selectedCPThemeKey = selectedCPThemeKey;
    }

    public String getOverrideCPRankMinCL() {
        return overrideCPRankMinCL;
    }

    public void setOverrideCPRankMinCL(String overrideCPRankMinCL) {
        this.overrideCPRankMinCL = overrideCPRankMinCL;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Number getGoldBalance() {
        return goldBalance;
    }

    public void setGoldBalance(Number goldBalance) {
        this.goldBalance = goldBalance;
    }

    public Number getTokenBalance() {
        return tokenBalance;
    }

    public void setTokenBalance(Number tokenBalance) {
        this.tokenBalance = tokenBalance;
    }
}
