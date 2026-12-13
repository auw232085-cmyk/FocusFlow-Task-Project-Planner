package com.taskplanner;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TaskManager {
    private final List<Task> tasks = new ArrayList<>();
    public List<Task> getTasks(){return tasks;}
    public void add(Task t){if(t!=null)tasks.add(t);}
    public void delete(Task t){tasks.remove(t);}
    public List<Task> sorted(TaskCategory category, String query){
        String q=query==null?"":query.toLowerCase(Locale.ROOT).trim();
        return tasks.stream()
          .filter(t->category==null||t.getCategory()==category)
          .filter(t->t.getTitle().toLowerCase(Locale.ROOT).contains(q)||t.getDescription().toLowerCase(Locale.ROOT).contains(q))
          .sorted(Comparator.comparingInt((Task t)->switch(t.getPriority()){case HIGH->0;case MEDIUM->1;case LOW->2;})
             .thenComparing(t->t.getDueDate()==null?LocalDate.MAX:t.getDueDate()))
          .collect(Collectors.toList());
    }
}
