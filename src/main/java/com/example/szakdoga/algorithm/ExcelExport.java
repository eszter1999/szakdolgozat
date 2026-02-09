package com.example.szakdoga.algorithm;

import com.example.szakdoga.algorithm.data.Group;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;

import com.example.szakdoga.algorithm.data.Teacher;
import com.example.szakdoga.algorithm.data.Timeslot;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelExport {

    private static final String[] days = { "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
    private Class[] classes;
    private static Timetable timetable;


    public ExcelExport(Timetable timetable) throws IOException {
        this.timetable = timetable;
        this.classes = timetable.getClasses();
        export(true);
        export(false);
    }

    private void export(boolean student) throws IOException {
        Workbook workbook = new XSSFWorkbook();

        if (student){
            Group[] groups = timetable.getGroupsAsArray();
            for (Group group : groups) {
                ArrayList<Class> groupClasses = getClassesByGroup(group.getId());
                groupClasses.sort(new TimeslotSorter());

                Sheet sheet = workbook.createSheet(group.getName());

                makeHeader(workbook, sheet);

                ArrayList<Row> times;
                times = doTimes(sheet, workbook);
                doClasses(sheet, workbook, groupClasses, times, student);

                for (int i = 0; i <= days.length * 2; i++)
                    sheet.autoSizeColumn(i);
            }
        }else{
            Teacher[] teachers = timetable.getTeachersAsArray();
            for (Teacher teacher : teachers) {
                ArrayList<Class> teacherClasses = getClassesByTeacher(teacher.getId());
                teacherClasses.sort(new TimeslotSorter());

                Sheet sheet = workbook.createSheet(teacher.getName());

                makeHeader(workbook, sheet);

                ArrayList<Row> times;
                times = doTimes(sheet, workbook);
                doClasses(sheet, workbook, teacherClasses, times, student);

                for (int i = 0; i <= days.length * 2; i++)
                    sheet.autoSizeColumn(i);
            }
        }

        String filename = student ? "classes.xlsx" : "teachers.xlsx";
        FileOutputStream fileOut;
        fileOut = new FileOutputStream(filename);
        workbook.write(fileOut);
        fileOut.close();
        workbook.close();
    }

    private ArrayList<Row> doTimes(Sheet sheet, Workbook workbook){
        ArrayList<String> times = timetable.getTimesFromTimeslots();
        ArrayList<Row> rows = new ArrayList<>();

        CellStyle timeStyle1 = workbook.createCellStyle();
        timeStyle1.setBorderRight(BorderStyle.MEDIUM);
        timeStyle1.setBorderBottom(BorderStyle.THIN);
        CellStyle timeStyle2 = workbook.createCellStyle();
        timeStyle2.setBorderRight(BorderStyle.MEDIUM);
        timeStyle2.setBorderTop(BorderStyle.THIN);
        for (int num = 1; num <= times.size()*2; num++) {
            Row r = sheet.createRow(num);
            Cell c = r.createCell(0);
            if (num%2==1) {
                c.setCellValue(times.get((num-1)/2));
                c.setCellStyle(timeStyle2);
            }
            else{
                c.setCellStyle(timeStyle1);
            }

            rows.add(r);
        }
        return rows;
    }

    private void doClasses(Sheet sheet, Workbook workbook, ArrayList<Class>classes, ArrayList<Row> rows, boolean student){
        Timeslot.Days lastDay = Timeslot.Days.MON;
        int column = 1;
        int row = 0;

        for (Class bestClass : classes){

            Timeslot.Days currentDay = timetable.getTimeslot(bestClass.getTimeslotId()).getDay();
            if (lastDay != currentDay || row >= rows.size()){
                column+=2;
                lastDay = currentDay;
                row =0;
            }

            String timeBySheet = sheet.getRow(row+1).getCell(0).getStringCellValue();
            String timeOfClass = timetable.getTimeslot(bestClass.getTimeslotId()).getTime();
            if (!Objects.equals(timeBySheet,timeOfClass)){
                Row first = rows.get(row);
                Cell leftTop = first.createCell(column);  //^<
                Cell rightTop = first.createCell(column+1); //^>
                Row second = rows.get(row+1);
                Cell leftBottom = second.createCell(column); //ˇ<
                Cell rightBottom = second.createCell(column+1); //ˇ>
                styleCell(workbook, leftTop, leftBottom, rightTop, rightBottom);
                row+=2;
            }

            Row rowHeader = rows.get(row);
            Cell className = rowHeader.createCell(column);
            Cell space = rowHeader.createCell(column+1);

            Row rowDetails = rows.get(row+1);
            Cell withWho = rowDetails.createCell(column);
            Cell classroom = rowDetails.createCell(column+1);

            className.setCellValue(timetable.getLesson(bestClass.getLessonId()).getName());
            if (student)
                withWho.setCellValue(timetable.getTeacher(bestClass.getTeacherId()).getName());
            else
                withWho.setCellValue(timetable.getGroup(bestClass.getGroupId()).getName());
            classroom.setCellValue(timetable.getRoom(bestClass.getRoomId()).getName());

            styleCell(workbook, className,withWho, space, classroom);

            row+=2;
        }
    }

    private void styleCell (Workbook workbook, Cell leftTopCell, Cell leftBottomCell, Cell rightTopCell, Cell rightBottomCell){
        CellStyle rightTop = workbook.createCellStyle();
        rightTop.setBorderTop(BorderStyle.THIN);
        rightTop.setBorderRight(BorderStyle.MEDIUM);
        rightTopCell.setCellStyle(rightTop);

        CellStyle rightBottom =workbook.createCellStyle();
        rightBottom.setBorderRight(BorderStyle.MEDIUM);
        rightBottom.setBorderBottom(BorderStyle.THIN);
        rightBottomCell.setCellStyle(rightBottom);

        CellStyle leftTop = workbook.createCellStyle();
        leftTop.setBorderTop(BorderStyle.THIN);
        leftTop.setBorderLeft(BorderStyle.MEDIUM);
        leftTopCell.setCellStyle(leftTop);

        CellStyle leftBottom = workbook.createCellStyle();
        leftBottom.setBorderLeft(BorderStyle.MEDIUM);
        leftBottom.setBorderBottom(BorderStyle.THIN);
        leftBottomCell.setCellStyle(leftBottom);
    }

    private void makeHeader(Workbook workbook, Sheet sheet){
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 14);
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setFont(headerFont);
        headerCellStyle.setBorderLeft(BorderStyle.MEDIUM);
        headerCellStyle.setBorderBottom(BorderStyle.MEDIUM);
        headerCellStyle.setBorderRight(BorderStyle.MEDIUM);
        Row headerRow = sheet.createRow(0);

        for (int j = 1; j <= timetable.getNumOfDays()*2; j++) {
            Cell cell = headerRow.createCell(j);
            if (j % 2 == 1){
                cell.setCellValue(days[(j-1)/2]);
                sheet.addMergedRegion(new CellRangeAddress(0, 0, j, j+1));
            }
            cell.setCellStyle(headerCellStyle);

        }
    }

    private static ArrayList<Class> getClassesByGroup(int group) {
        ArrayList<Class> classes = new ArrayList<>();
        Class[] cl = timetable.getClasses();
        for (Class aClass : cl) {
            if (aClass.getGroupId() == group)
                classes.add(aClass);
        }
        return classes;
    }

    private static ArrayList<Class> getClassesByTeacher(int teacher){
        ArrayList<Class> classes = new ArrayList<>();
        Class[] cl = timetable.getClasses();
        for (Class aClass: cl){
            if (aClass.getTeacherId() == teacher)
                classes.add(aClass);
        }
        return classes;
    }

    static class TimeslotSorter implements Comparator<Class> {
        @Override
        public int compare(Class cl1, Class cl2) {
            return cl1.getTimeslotId() - cl2.getTimeslotId();
        }
    }
}
