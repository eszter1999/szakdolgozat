package com.example.szakdoga.algorithm.data;

public class Teacher {
    final int id;
    private final String name;        //unique

    public Teacher(int i, String n){
        id = i;
        name = n;
    }

    public String getName(){
        return name;
    }
    public int getId(){return id;}
}
