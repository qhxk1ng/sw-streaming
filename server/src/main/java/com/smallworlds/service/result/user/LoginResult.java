package com.smallworlds.service.result.user;

import com.smallworlds.service.result.ServiceResult;
import com.smallworlds.userauth.settings.external.amf.result.UserSettingsResult;
import org.red5.io.utils.ObjectMap;

import java.util.ArrayList;
import java.util.Date;
import java.util.Map;

public class LoginResult extends ServiceResult
{
    public String sessionId;
    public Number citizenPoints;
    public Number citizenLevel;
    public Boolean overrideCPRank;
    public Boolean authenticatorForced;
    public Boolean authenticatorConfirmed;
    public Boolean hasAuthenticator;
    public Boolean isFacebookConnected;
    public UserSettingsResult settings;
    public String selectedCPTheme;
    public String gender;
    public Boolean streamMedia;
    public String userId;
    public ObjectMap<String,Boolean> permissions;
    public Number tokens;
    public Number gold;
    public Boolean hasReceivedEmailVerificationRewards;
    public String firstName;
    public Date dateOfBirth;
    public Date createdDate;
    public String lastName;
    public String emailAddress;
    public Boolean isEmailVerified;
    public String currentAvatarId;
    public String currentPetId;
    public String choosenAvatarId;
    public ArrayList<Map<String,Object>> actionBarItems;
    public Boolean noPassword;


    public LoginResult() {
        super();
    }

    public LoginResult(String sessionId, Number citizenPoints, Number citizenLevel, Boolean overrideCPRank,
                       Boolean authenticatorForced, Boolean authenticatorConfirmed, Boolean hasAuthenticator, Boolean isFacebookConnected,
                       UserSettingsResult settings, String selectedCPTheme, String gender, Boolean streamMedia, String userId, ObjectMap<String,Boolean> permissions, Number tokens,
                       Number gold, Boolean hasReceivedEmailVerificationRewards, String firstName, Date dateOfBirth, Date createdDate, String lastName,
                       String emailAddress, Boolean isEmailVerified, String currentAvatarId, String choosenAvatarId, ArrayList<Map<String,Object>> actionBarItems, Boolean noPassword, String currentPetId)
    {
        super();
        this.sessionId = sessionId;
        this.citizenPoints = citizenPoints;
        this.citizenLevel = citizenLevel;
        this.overrideCPRank = overrideCPRank;
        this.authenticatorForced = authenticatorForced;
        this.authenticatorConfirmed = authenticatorConfirmed;
        this.hasAuthenticator = hasAuthenticator;
        this.isFacebookConnected = isFacebookConnected;
        this.settings = settings;
        this.selectedCPTheme = selectedCPTheme;
        this.gender = gender;
        this.streamMedia = streamMedia;
        this.userId = userId;
        this.permissions = permissions;
        this.tokens = tokens;
        this.gold = gold;
        this.hasReceivedEmailVerificationRewards = hasReceivedEmailVerificationRewards;
        this.firstName = firstName;
        this.dateOfBirth = dateOfBirth;
        this.createdDate = createdDate;
        this.lastName = lastName;
        this.emailAddress = emailAddress;
        this.isEmailVerified = isEmailVerified;
        this.currentAvatarId = currentAvatarId;
        this.choosenAvatarId = choosenAvatarId;
        this.actionBarItems = actionBarItems;
        this.noPassword = noPassword;
        this.currentPetId = currentPetId;
    }
}
