package com.example.szakdoga.algorithm.data;

public class Timeslot {

    public enum Days { MON , TUE, WED, THU, FRI, SAT, SUN}

    private final int id;
    private final Days day;
    private final String time;

    public Timeslot(int timeslotId, int day, String time) {
        this.id = timeslotId;
        this.time = time;
        switch (day){
            case 1: this.day = Days.MON; break;
            case 2: this.day = Days.TUE; break;
            case 3: this.day = Days.WED; break;
            case 4: this.day = Days.THU; break;
            case 5: this.day = Days.FRI; break;
            case 6: this.day = Days.SAT; break;
            default: this.day = Days.SUN;
        }
    }

    public int getId(){
        return this.id;
    }
    public Days getDay(){
        return this.day;
    }
    public String getTime(){
        return this.time;
    }
}
