package com.taskplanner;
import java.io.*;
import java.util.*;

public final class FileHandler {
    private static final String FILE="tasks.dat";
    private FileHandler(){}
    public static void save(List<Task> tasks)throws IOException{
        try(ObjectOutputStream out=new ObjectOutputStream(new FileOutputStream(FILE))){out.writeObject(new ArrayList<>(tasks));}
    }
    @SuppressWarnings("unchecked")
    public static List<Task> load()throws IOException,ClassNotFoundException{
        File f=new File(FILE); if(!f.exists())return new ArrayList<>();
        try(ObjectInputStream in=new ObjectInputStream(new FileInputStream(f))){
            Object value=in.readObject(); return value instanceof List<?>?(List<Task>)value:new ArrayList<>();
        }
    }
}
