package com.smallworlds.entities;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class User
{
	private int user_id;
	private String firstName;
	private String lastName;
	private String sex;
	private String dob_month;
	private String dob_day;
	private String dob_year;
	private String email;
	private long goldBalance;
	private long tokenBalance;
	private int citizenLevel;
	private String password;
	private int primaryGroupId;
	private String secondaryGroupIds;

	private String serverIP;
	//session
	private String SWSID;
	private Timestamp expires_at;
	private Timestamp cooldownTimeRemaining;
	private double deluxeSpinsRemaining;
	private LocalDateTime created;
	
	public User()
	{
	
	}
	
	public User(String email, String password)
	{
		this.email = email;
		this.password = password;
	}
	
	public int getId() {
		return user_id;
	}
	public void setId(int id) {
		this.user_id = id;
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
	public String getSex() {
		return sex;
	}
	public void setSex(String sex) {
		this.sex = sex;
	}
	public String getDob_month() {
		return dob_month;
	}
	public void setDob_month(String dob_month) {
		this.dob_month = dob_month;
	}
	public String getDob_day() {
		return dob_day;
	}
	public void setDob_day(String dob_day) {
		this.dob_day = dob_day;
	}
	public String getDob_year() {
		return dob_year;
	}
	public void setDob_year(String dob_year) {
		this.dob_year = dob_year;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public long getGoldBalance() {
		return goldBalance;
	}
	public void setGoldBalance(long goldBalance) {
		this.goldBalance = goldBalance;
	}
	public long getTokenBalance() {
		return tokenBalance;
	}
	public void setTokenBalance(long tokenBalance) {
		this.tokenBalance = tokenBalance;
	}
	public int getCitizenLevel() {
		return citizenLevel;
	}
	public void setCitizenLevel(int citizenLevel) {
		this.citizenLevel = citizenLevel;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public int getPrimaryGroupId() {
		return primaryGroupId;
	}
	public void setPrimaryGroupId(int primaryGroupId) {
		this.primaryGroupId = primaryGroupId;
	}
	public String getSecondaryGroupIds() {
		return secondaryGroupIds;
	}
	public void setSecondaryGroupIds(String secondaryGroupIds) {
		this.secondaryGroupIds = secondaryGroupIds;
	}
	public String getSWSID() {
		return SWSID;
	}
	public void setSWSID(String SWSID) {
		this.SWSID = SWSID;
	}
	public void setServerIP(String serverIP) {this.serverIP = serverIP;}
	public String getServerIP() {return serverIP;}
	public Timestamp getExpires() {
		return expires_at;
	}
	public void setExpires(Timestamp expires) {
		this.expires_at = expires;
	}
	public LocalDateTime getCreated() {
		return created;
	}
	public void setCreated(LocalDateTime created) {
		this.created = created;
	}


	public Timestamp getCooldownTimeRemaining() {
		return cooldownTimeRemaining;
	}

	public void setCooldownTimeRemaining(Timestamp cooldownTimeRemaining) {
		this.cooldownTimeRemaining = cooldownTimeRemaining;
	}

	public double getDeluxeSpinsRemaining() {
		return deluxeSpinsRemaining;
	}

	public void setDeluxeSpinsRemaining(double deluxeSpinsRemaining) {
		this.deluxeSpinsRemaining = deluxeSpinsRemaining;
	}


}
