package com.example.szakdoga.algorithm;

public class Class {
    private final int id;
    private final int groupId;
    private final int lessonId;
    private final int teacherId;
    private int timeslotId;
    private int roomId;

    public Class(int i, int g, int l, int t){
        this.id = i;
        this.lessonId = l;
        this.groupId = g;
        this.teacherId = t;
    }

    public void addTimeslot(int timeslotId){
        this.timeslotId = timeslotId;
    }

    public void setRoomId(int roomId){
        this.roomId = roomId;
    }

    public int getId(){
        return this.id;
    }

    public int getGroupId(){
        return this.groupId;
    }

    public int getLessonId(){
        return this.lessonId;
    }

    public int getTeacherId(){
        return this.teacherId;
    }

    public int getTimeslotId(){
        return this.timeslotId;
    }

    public int getRoomId(){
        return this.roomId;
    }
}
