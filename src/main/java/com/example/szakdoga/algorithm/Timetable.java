package com.example.szakdoga.algorithm;

import com.example.szakdoga.algorithm.data.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Timetable {

    private final HashMap<Integer, Group> groups;
    private final HashMap<Integer, Teacher> teachers;
    private final HashMap<Integer, Lesson> lessons;
    private final HashMap<Integer, Timeslot> timeslots;
    private final HashMap<Integer, Room> rooms;

    private ArrayList<Integer> pe;
    private ArrayList<Integer> it;
    private ArrayList<Integer> normal;
    private ArrayList<Integer> bio;
    private ArrayList<Integer> phy;
    private ArrayList<Integer> chem;

    private Class[] classes;
    private int numClasses = 0;
    private int numOfDays;

    //constructor
    public Timetable() {
        this.rooms = new HashMap<>();
        this.groups = new HashMap<>();
        this.teachers = new HashMap<>();
        this.lessons = new HashMap<>();
        this.timeslots = new HashMap<>();
        this.pe = new ArrayList<>();
        this.it = new ArrayList<>();
        this.normal = new ArrayList<>();
        this.bio = new ArrayList<>();
        this.phy = new ArrayList<>();
        this.chem = new ArrayList<>();
    }
    public Timetable(Timetable cloneable) {
        this.rooms = cloneable.getRooms();
        this.teachers = cloneable.getTeachers();
        this.lessons = cloneable.getLessons();
        this.groups = cloneable.getGroups();
        this.timeslots = cloneable.getTimeslots();
        this.pe = cloneable.getRooms(RoomType.PE);
        this.it = cloneable.getRooms(RoomType.IT);
        this.normal = cloneable.getRooms(RoomType.NORMAL);
        this.bio = cloneable.getRooms(RoomType.BIO);
        this.phy = cloneable.getRooms(RoomType.PHY);
        this.chem = cloneable.getRooms(RoomType.CHEM);

        this.classes = cloneable.classes;
        this.numClasses = cloneable.numClasses;
        this.numOfDays = cloneable.numOfDays;
    }


    public int[] calcClashes() {
        int clashes = 0;
        int teacher = 0;
        int group = 0;
        int room = 0;

        for (Class classA : this.classes) {
            // Check room capacity
            int roomCapacity = this.getRoom(classA.getRoomId()).getCapacity();
            int groupSize = this.getGroup(classA.getGroupId()).getSize();

            if (roomCapacity < groupSize) {
                clashes++;
                room++;
            }

            // Check if room is taken
            for (Class classB : this.classes) {
                if (classA.getRoomId() == classB.getRoomId()
                        && classA.getTimeslotId() == classB.getTimeslotId()
                        && classA.getId() != classB.getId()) {
                    clashes++;
                    room++;
                    break;
                }
            }

            // Check if professor is available
            for (Class classB : this.classes) {
                if (classA.getTeacherId() == classB.getTeacherId()
                        && classA.getTimeslotId() == classB.getTimeslotId()
                        && classA.getId() != classB.getId()) {
                    clashes++;
                    teacher++;
                    break;
                }
            }

            // Check if group is available
            for (Class classB : this.classes) {
                if (classA.getGroupId() == classB.getGroupId()
                        && classA.getTimeslotId() == classB.getTimeslotId()
                        && classA.getId() != classB.getId()) {
                    clashes++;
                    group++;
                    break;
                }
            }
        }

        int[] cl = new int[4];
        cl[0] = clashes;
        cl[1] = room ;
        cl[2] = teacher;
        cl[3] = group;
        return cl;
    }

    public void createClasses(Individual individual) {
        // Init classes
        Class[] classes = new Class[this.getNumClasses()];

        int[] chromosome = individual.getChromosome();
        int chromosomePos = 0;
        int classIndex = 0;

        for (Group group : this.getGroupsAsArray()) {
            int[] lessonsIds = group.getLessonsIds();
            for (int lessonId : lessonsIds) {
                classes[classIndex] =
                        new Class(classIndex, group.getId(), lessonId, lessons.get(lessonId).getTeacher());

                // Add timeslot
                classes[classIndex].addTimeslot(chromosome[chromosomePos]);
                chromosomePos++;

                // Add room
                classes[classIndex].setRoomId(chromosome[chromosomePos]);
                chromosomePos++;

                classIndex++;
            }
        }

        this.classes = classes;
    }

    public void generateTimeslots(int numOfDays, ArrayList<Integer> numOfHours, ArrayList<String> hours){
        this.numOfDays = numOfDays;
        int id =0;
        for (int i = 0; i < numOfDays; i++){
            for (int j = 0; j <= numOfHours.get(i); j++){
                timeslots.put(id, new Timeslot(id, i+1, hours.get(j)));
                id++;
            }
        }
    }

    public int getTimeClash(){
        for (Class classA : this.classes) {
            // Check if group is available
            for (Class classB : this.classes) {
                if (classA.getGroupId() == classB.getGroupId()
                        && classA.getTimeslotId() == classB.getTimeslotId()
                        && classA.getId() != classB.getId()) {
                    return classA.getId();
                }
            }
        }
        return -1;
    }
    public int getRoomClash(){
        for (Class classA : this.classes) {
            // Check if group is available
            for (Class classB : this.classes) {
                if (classA.getRoomId() == classB.getRoomId()
                        && classA.getTimeslotId() == classB.getTimeslotId()
                        && classA.getId() != classB.getId()) {
                    return classA.getId();
                }
            }
        }
        return -1;
    }
    public int getTeacherClash(){
        for (Class classA :this.classes)
            for (Class classB : this.classes)
                if (classA.getTeacherId() == classB.getTeacherId()
                        && classA.getTimeslotId() == classB.getTimeslotId()
                        && classA.getId() != classB.getId())
                    return classA.getId();
        return -1;
    }

    //randomizer
    private int getRandomNumber(int min, int max) {
        return (int) ((Math.random() * (max - min)) + min);
    }
    public Room getRandomRoom(RoomType type) {
        int low = 0;
        int high;
        switch (type) {
            case IT:
                high = this.it.size()-1;
                return getRoom(this.it.get(getRandomNumber(low, high)));
            case NORMAL:
                high = this.normal.size()-1;
                return getRoom(this.normal.get(getRandomNumber(low, high)));
            case PHY:
                high = this.phy.size()-1;
                return getRoom(this.phy.get(getRandomNumber(low, high)));
            case BIO:
                high = this.bio.size()-1;
                return getRoom(this.bio.get(getRandomNumber(low, high)));
            case PE:
                high = this.pe.size()-1;
                return getRoom(this.pe.get(getRandomNumber(low, high)));
            case CHEM:
                high = this.chem.size()-1;
                return getRoom(this.chem.get(getRandomNumber(low, high)));
            default:
                return null;
        }
    }
    public Timeslot getRandomTimeslot() {
        int low = 0;
        int high = timeslots.size()-1;
        return timeslots.get(getRandomNumber(low,high));
    }


    //specific getters
    public int getNumClasses() {
        if (this.numClasses > 0) {
            return this.numClasses;
        }

        int numClasses = 0;
        Group[] groups = this.groups.values().toArray(new Group[this.groups.size()]);
        for (Group group : groups) {
            numClasses += group.getLessonsIds().length;
        }
        this.numClasses = numClasses;

        return this.numClasses;
    }
    public Class getClass(int classId) {
        for(Class classA : classes)
            if (classA.getId() == classId) return classA;
        return null;
    }
    public Group[] getGroupsAsArray() {
        return this.groups.values().toArray(new Group[0]);
    }
    public Group getGroup(int groupId) {
        return this.groups.get(groupId);
    }
    public int[] getLessons(String name){
        ArrayList<Integer> lesson = new ArrayList<>();
        for (Map.Entry<Integer, Lesson> entry : lessons.entrySet()) {
            Lesson value = entry.getValue();
            if (value.getGroup().equals(name)) {
                lesson.add(value.getId());
            }
        }
        int[] l = new int[lesson.size()];
        for(int i = 0; i < lesson.size(); i++)
            l[i] = lesson.get(i);
        return l;
    }
    public Lesson getLesson(int lessonid){
        for (Map.Entry<Integer, Lesson> entry : lessons.entrySet()) {
            Lesson value = entry.getValue();
            if(value.getId() == lessonid)
                return value ;
        }
        return null;
    }
    public int getTeacher(String name){
        for (Map.Entry<Integer, Teacher> entry : teachers.entrySet()) {
            Teacher value = entry.getValue();
            if (value.getName().equals(name)) {
                return entry.getKey();
            }
        }
        return 0;
    }
    public Teacher[] getTeachersAsArray(){
        return this.teachers.values().toArray(new Teacher[0]);
    }
    public Teacher getTeacher(int teacherId) {
        return this.teachers.get(teacherId);
    }
    public Room getRoom(int id){
        for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
            Room value = entry.getValue();
            if (value.getId() == id){
                return value;
            }
        }
        return null;
    }
    public Timeslot getTimeslot(int timeslotId) {
        return this.timeslots.get(timeslotId);
    }
    public ArrayList<String> getTimesFromTimeslots(){
        ArrayList<String> seen = new ArrayList<String>();
        for(Map.Entry<Integer, Timeslot> entry : timeslots.entrySet()){
            if (!seen.contains(entry.getValue().getTime()))
                seen.add(entry.getValue().getTime());
        }
        return seen;
    }


    //gettes for variables
    private HashMap<Integer, Lesson> getLessons() {
        return this.lessons;
    }
    private HashMap<Integer, Teacher> getTeachers() {
        return this.teachers;
    }
    private HashMap<Integer, Group> getGroups() {
        return this.groups;
    }
    private HashMap<Integer, Room> getRooms() {
        return this.rooms;
    }
    private HashMap<Integer, Timeslot> getTimeslots() {
        return this.timeslots;
    }
    public ArrayList<Integer> getRooms(RoomType room) {
        ArrayList<Integer> r = new ArrayList<>();
        for (Map.Entry<Integer, Room> entry : rooms.entrySet()) {
            Room value = entry.getValue();
            if (value.getType().equals(room.toString())) {
                r.add(value.getId());
            }
        }
        return r;
    }
    public Class[] getClasses() {
        return this.classes;
    }
    public int getNumOfDays(){
        return numOfDays;
    }
    //adders for the input
    public void addRoom(int roomId, RoomType type, String roomName, int capacity) {
        this.rooms.put(roomId, new Room(roomId, type, roomName, capacity));
        switch (type){
            case BIO -> this.bio.add(roomId);
            case CHEM -> this.chem.add(roomId);
            case PHY -> this.phy.add(roomId);
            case NORMAL -> this.normal.add(roomId);
            case IT -> this.it.add(roomId);
            case PE -> this.pe.add(roomId);
        }
    }
    public void addTeacher(int teacherId, String teacherName) {
        this.teachers.put(teacherId, new Teacher(teacherId, teacherName));
    }
    public void addLesson(int lessonId, String group, String lessonName, int LessonNPW, int teacher, RoomType type){
        this.lessons.put(lessonId, new Lesson(lessonId, group, lessonName, LessonNPW, teacher, type));
    }
    public void addGroup(int classID, String className, int classCapacity, int[] lessonsIds){
        this.groups.put(classID, new Group(classID, className, classCapacity, lessonsIds));
        //this.numClasses = 0;
    }

}
