package com.smallworlds.entities.avatar;

public class Pet extends Ai
{
    public Pet()
    {
        super();
    }

    private String petOwner;
    private String petAction;

    public String getPetOwner() {
        return petOwner;
    }

    public void setPetOwner(String petOwner) {
        this.petOwner = petOwner;
    }

    public String getPetAction() {
        return petAction;
    }

    public void setPetAction(String petAction) {
        this.petAction = petAction;
    }

    public final static String dogConfig = "eNqFlN9ugjAUxl+F9AHEmS3ZhZiI7k6dUW92ZY70DIilJW0Zw6cfUFSs1d005fu+3+k5/BvDD2iQXoycogzIN2bAkEzGB0Err5AsIDlq5UcJSIg0SuVTESu/sdtlP3wZ5Dwm/mScINAnSGO3Sw/RSZEdnjCtb9YeRVGlMe9hRmiZvdkPfjPWREWuU8GVl9ezrcj52ktpQD4qnAkm5KeJEE8hu6rhosBrAQOAnQU5l0LklRVcCpknO5Ax6g6YdkTrrIt46iJa3SsDMhy8jv4tGfZLzpI0SkIX0zmm7Nu7PVKFd+PXbWwQmJVcCeW6XY0cMoiOVnwtRX6btJsrTidmHW60RcrRUc1x+EX+QsZEaUHbY8pbd3RLXfVQipJb1EyA3lW51dlZ3WBcMJAWs4OU3eYbZYk0LbK78ozZr5HRtho4BUkfTfFgCNcMYf1dzjECq6mLvJ6WytmX4yBjXB6x331Q9c78OSZ/4Xd9+w==";
    public final static String catConfig = "eNqNlNFugjAUhu99ioYHEOOyOzER3e50Rr3ZlTnSMyCWtillTJ9+0KITLGQ3Tfn//+O0B9oZfIMGRWLkFFXgfWEGDL35iJDZSdALKRQLPIk696MEFEQaVTWF6rm2zXCcvIwljz3fUAkCHaBq2wxtSidFdhrAjG/HNkgxT2P+QFrBYEc7H/9krEkLqVPBcyKrrW7MLu8iSWngvV3ww0Y8kiMzwg6hwZ+yS8GEegJCVqALWAslkwOoGHXDLBrIOHsNnIKii172L0HKwJuMXyf/KxM+lnlnoMNezrpDr9+I3LXvWl6BOjs7Bd0mgdonQmlXeKuEbKf7Uo5V3OVtyp1LWRfXK+t8Y6vdmuuilgL04SI73E3dYVwwUC7wAClrQ7WyRpoWmbsQY91mWa1i3L/h/pxyRyfucsggOg+C0x5yGipR8v5lOqpa4xMZE6ULDKvrYoURdJpipLw2t1DmzVn1m8M6H818e0vNfwHLN4lp";
}
