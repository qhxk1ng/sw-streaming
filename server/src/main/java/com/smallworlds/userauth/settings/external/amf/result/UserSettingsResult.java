package com.smallworlds.userauth.settings.external.amf.result;

import com.smallworlds.service.result.ServiceResult;

public class UserSettingsResult extends ServiceResult
{

    public Boolean receiveFriendRequestEmails;
    public Boolean receiveInWorldMailEmails;
    public Boolean receiveGiftReceivedEmails;
    public Number loadtimeRUFrequency;
    public Boolean receivePromotionalEmails;
    public Boolean matureLanguageFilter;
    public Boolean disableStreamingMusic;
    public Number loadTimeFTUFrequency;

   public UserSettingsResult()
   {
      super();
   }

   public UserSettingsResult(Boolean receiveFriendRequestEmails, Boolean receiveInWorldMailEmails, Boolean receiveGiftReceivedEmails, Number loadtimeRUFrequency, Boolean receivePromotionalEmails, Boolean matureLanguageFilter, Boolean disableStreamingMusic, Number loadTimeFTUFrequency)
   {
      super();
      this.receiveFriendRequestEmails = receiveFriendRequestEmails;
      this.receiveInWorldMailEmails = receiveInWorldMailEmails;
      this.receiveGiftReceivedEmails = receiveGiftReceivedEmails;
      this.loadtimeRUFrequency = loadtimeRUFrequency;
      this.receivePromotionalEmails = receivePromotionalEmails;
      this.matureLanguageFilter = matureLanguageFilter;
      this.disableStreamingMusic = disableStreamingMusic;
      this.loadTimeFTUFrequency = loadTimeFTUFrequency;
   }
}
