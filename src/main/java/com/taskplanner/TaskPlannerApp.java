package com.taskplanner;

import javafx.animation.*;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import javafx.util.Duration;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class TaskPlannerApp extends Application {
    private final TaskManager manager=new TaskManager();
    private final Set<String> reminded=new HashSet<>();
    private Stage mainStage;
    private VBox cards;
    private Label heading, summary;
    private TextField search;
    private TaskCategory selectedCategory=null;
    private static final String INK="#26324B", PURPLE="#6C63FF", BG="#F4F6FB";
    private static final DateTimeFormatter DF=DateTimeFormatter.ofPattern("dd MMM yyyy");

    @Override public void start(Stage stage){
        mainStage=stage;
        try{manager.getTasks().addAll(FileHandler.load());}catch(Exception ex){System.err.println("Load: "+ex.getMessage());}
        BorderPane root=new BorderPane(); root.setLeft(sidebar()); root.setCenter(content());
        root.setStyle("-fx-background-color:"+BG+";");
        stage.setTitle("FocusFlow | Task & Project Planner");
        stage.setMinWidth(980); stage.setMinHeight(680);
        stage.setScene(new Scene(root,1180,760)); stage.show();
        refresh();
        checkReminders();
        Timeline clock=new Timeline(new KeyFrame(Duration.seconds(20),e->checkReminders()));
        clock.setCycleCount(Animation.INDEFINITE); clock.play();
    }

    private VBox sidebar(){
        VBox box=new VBox(12); box.setPadding(new Insets(28,17,22,17)); box.setPrefWidth(220);
        box.setStyle("-fx-background-color:#202A44;");
        Label logo=new Label("✦  FocusFlow"); logo.setStyle("-fx-text-fill:white;-fx-font-size:23px;-fx-font-weight:bold;");
        Label small=new Label("TASK & PROJECT PLANNER"); small.setStyle("-fx-text-fill:#AEB8D2;-fx-font-size:9px;");
        Label menu=new Label("WORKSPACE"); menu.setStyle("-fx-text-fill:#9EABC8;-fx-font-size:10px;-fx-font-weight:bold;");
        box.getChildren().addAll(logo,small,new Region(),menu,
            nav("▦   All tasks",null),nav("▣   Academic",TaskCategory.ACADEMIC),
            nav("♡   Personal",TaskCategory.PERSONAL),nav("◇   Other",TaskCategory.OTHER));
        Label tools=new Label("TOOLS"); tools.setStyle("-fx-text-fill:#9EABC8;-fx-font-size:10px;-fx-font-weight:bold;");
        Button calendar=nav("▦   Calendar",null); calendar.setOnAction(e->calendarWindow());
        Button add=nav("＋   Add new task",null); add.setOnAction(e->addTask());
        Button save=nav("↥   Save tasks",null); save.setOnAction(e->save(true));
        box.getChildren().addAll(new Region(),tools,calendar,add,save,new Region());
        Label footer=new Label("Stay organized.\nOne task at a time."); footer.setStyle("-fx-text-fill:#AEB8D2;");
        box.getChildren().add(footer); return box;
    }

    private Button nav(String text,TaskCategory category){
        Button b=new Button(text); b.setMaxWidth(Double.MAX_VALUE); b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle("-fx-background-color:transparent;-fx-text-fill:#E9EDFA;-fx-padding:11 12;-fx-background-radius:9;");
        b.setOnMouseEntered(e->b.setStyle("-fx-background-color:#34415F;-fx-text-fill:white;-fx-padding:11 12;-fx-background-radius:9;"));
        b.setOnMouseExited(e->b.setStyle("-fx-background-color:transparent;-fx-text-fill:#E9EDFA;-fx-padding:11 12;-fx-background-radius:9;"));
        b.setOnAction(e->{selectedCategory=category;refresh();}); return b;
    }

    private VBox content(){
        VBox area=new VBox(17); area.setPadding(new Insets(28,30,25,30));
        HBox top=new HBox(12); top.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox=new VBox(4); heading=new Label("All tasks");
        heading.setStyle("-fx-font-size:27px;-fx-font-weight:bold;-fx-text-fill:"+INK+";");
        Label date=new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));
        date.setStyle("-fx-text-fill:#8490A8;"); titleBox.getChildren().addAll(heading,date);
        Region grow=new Region(); HBox.setHgrow(grow,javafx.scene.layout.Priority.ALWAYS);
        search=new TextField(); search.setPromptText("Search tasks..."); search.setPrefWidth(210);
        search.setStyle("-fx-background-color:white;-fx-background-radius:9;-fx-border-color:#E3E7F0;-fx-border-radius:9;-fx-padding:10;");
        search.textProperty().addListener((o,a,b)->refresh());
        Button add=primary("+ New task"); add.setOnAction(e->addTask());
        top.getChildren().addAll(titleBox,grow,search,add);

        HBox stats=new HBox(12,stat("TOTAL",0,"#EAE8FF","#6C63FF"),stat("TO DO",0,"#E7F2FF","#3984D6"),
                stat("IN PROGRESS",0,"#FFF1DD","#D68A24"),stat("COMPLETED",0,"#E3F7EF","#269B78"));
        summary=new Label("High priority tasks appear first.");
        summary.setStyle("-fx-text-fill:#8490A8;-fx-font-size:12px;");
        HBox listHeader=new HBox(); listHeader.setAlignment(Pos.CENTER_LEFT);
        Label listLabel=new Label("Your task list"); listLabel.setStyle("-fx-font-size:17px;-fx-font-weight:bold;-fx-text-fill:"+INK+";");
        Region grow2=new Region(); HBox.setHgrow(grow2,javafx.scene.layout.Priority.ALWAYS);
        Button separate=new Button("Open this view in a new window ↗");
        separate.setOnAction(e->categoryWindow(selectedCategory));
        listHeader.getChildren().addAll(listLabel,grow2,separate);
        cards=new VBox(11); ScrollPane scroll=new ScrollPane(cards); scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background:transparent;-fx-background-color:transparent;");
        VBox.setVgrow(scroll,javafx.scene.layout.Priority.ALWAYS);
        area.getChildren().addAll(top,stats,summary,listHeader,scroll);
        return area;
    }

    private VBox stat(String name,int initial,String bg,String color){
        VBox c=new VBox(7); c.setPadding(new Insets(14)); c.setPrefWidth(175);
        c.setStyle("-fx-background-color:"+bg+";-fx-background-radius:13;");
        Label n=new Label(name); n.setStyle("-fx-text-fill:"+color+";-fx-font-size:10px;-fx-font-weight:bold;");
        Label v=new Label(String.valueOf(initial)); v.setId("stat-"+name.replace(" ","-"));
        v.setStyle("-fx-font-size:25px;-fx-font-weight:bold;-fx-text-fill:"+INK+";");
        c.getChildren().addAll(n,v); return c;
    }

    private Button primary(String text){
        Button b=new Button(text); b.setStyle("-fx-background-color:"+PURPLE+";-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:9;-fx-padding:11 17;");
        return b;
    }

    private void refresh(){
        if(cards==null)return;
        heading.setText(selectedCategory==null?"All tasks":label(selectedCategory)+" tasks");
        cards.getChildren().clear();
        List<Task> list=manager.sorted(selectedCategory,search.getText());
        summary.setText(list.size()+" task(s) • High → Medium → Low priority");
        if(list.isEmpty()){Label empty=new Label("Nothing here yet. Select “+ New task” to get started.");empty.setStyle("-fx-text-fill:#8993A8;-fx-padding:25;");cards.getChildren().add(empty);}
        for(Task t:list)cards.getChildren().add(taskCard(t));
        setStat("TOTAL",manager.getTasks().size());setStat("TO-DO",count(TaskStatus.TO_DO));
        setStat("IN-PROGRESS",count(TaskStatus.IN_PROGRESS));setStat("COMPLETED",count(TaskStatus.COMPLETED));
    }

    private int count(TaskStatus s){return (int)manager.getTasks().stream().filter(t->t.getStatus()==s).count();}
    private void setStat(String id,int n){
        // Stat labels are refreshed by walking the dashboard scene.
        if(mainStage==null||mainStage.getScene()==null)return;
        Label label=(Label)mainStage.getScene().lookup("#stat-"+id);
        if(label!=null)label.setText(Integer.toString(n));
    }

    private VBox taskCard(Task t){
        String color=switch(t.getPriority()){case HIGH->"#D94F63";case MEDIUM->"#D68A24";case LOW->"#299B78";};
        String tint=switch(t.getPriority()){case HIGH->"#FDE9EC";case MEDIUM->"#FFF3DF";case LOW->"#E5F6EF";};
        HBox row=new HBox(12);row.setAlignment(Pos.CENTER_LEFT);
        Label dot=new Label("●");dot.setStyle("-fx-text-fill:"+color+";-fx-font-size:18px;");
        VBox info=new VBox(4);
        Label name=new Label(t.getTitle());name.setStyle("-fx-font-weight:bold;-fx-font-size:14px;-fx-text-fill:"+INK+";");
        Label desc=new Label(t.getDescription().isBlank()?"No description":t.getDescription());
        desc.setStyle("-fx-text-fill:#8993A8;-fx-font-size:11px;");
        Label meta=new Label(label(t.getCategory())+"  •  "+(t.getDueDate()==null?"No due date":t.getDueDate().format(DF)));
        meta.setStyle("-fx-text-fill:#8993A8;-fx-font-size:10px;");info.getChildren().addAll(name,desc,meta);
        HBox.setHgrow(info,javafx.scene.layout.Priority.ALWAYS);
        Label badge=new Label(t.getPriority().toString());
        badge.setStyle("-fx-background-color:"+tint+";-fx-text-fill:"+color+";-fx-padding:5 9;-fx-background-radius:12;-fx-font-size:10px;-fx-font-weight:bold;");
        ComboBox<TaskStatus> status=new ComboBox<>(FXCollections.observableArrayList(TaskStatus.values()));
        status.setValue(t.getStatus());status.setOnAction(e->{t.setStatus(status.getValue());save(false);refresh();});
        Button delete=new Button("×");delete.setStyle("-fx-background-color:#FFF0F0;-fx-text-fill:#D45B65;-fx-font-size:17px;-fx-background-radius:8;");
        delete.setOnAction(e->{manager.delete(t);save(false);refresh();});
        row.getChildren().addAll(dot,info,badge,status,delete);
        VBox card=new VBox(row);card.setPadding(new Insets(14,16,14,16));
        card.setStyle("-fx-background-color:white;-fx-background-radius:13;-fx-border-color:"+(t.getPriority()==Priority.HIGH?"#F2B8BE":"#E8EBF2")+";-fx-border-radius:13;");
        return card;
    }

    private String label(TaskCategory c){return switch(c){case ACADEMIC->"Academic";case PERSONAL->"Personal";case OTHER->"Other";};}

    private void addTask(){
        Dialog<Task> d=new Dialog<>();d.setTitle("Create a task");d.initOwner(mainStage);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL,ButtonType.OK);
        TextField title=new TextField();title.setPromptText("e.g. Finish Java assignment");
        TextArea desc=new TextArea();desc.setPromptText("Description (optional)");desc.setPrefRowCount(2);
        ComboBox<TaskCategory> category=new ComboBox<>(FXCollections.observableArrayList(TaskCategory.values()));
        category.setValue(selectedCategory==null?TaskCategory.ACADEMIC:selectedCategory);
        ComboBox<com.taskplanner.Priority> priority=new ComboBox<>(FXCollections.observableArrayList(com.taskplanner.Priority.values()));
        priority.setValue(com.taskplanner.Priority.MEDIUM);
        DatePicker due=new DatePicker(LocalDate.now());
        CheckBox remind=new CheckBox("Set reminder");
        DatePicker remindDate=new DatePicker(LocalDate.now());
        ComboBox<String> time=new ComboBox<>(FXCollections.observableArrayList("08:00 AM","09:00 AM","12:00 PM","03:00 PM","06:00 PM","08:00 PM"));
        time.setValue("09:00 AM");remindDate.disableProperty().bind(remind.selectedProperty().not());time.disableProperty().bind(remind.selectedProperty().not());
        GridPane grid=new GridPane();grid.setHgap(12);grid.setVgap(10);grid.setPadding(new Insets(15));
        grid.addRow(0,new Label("Title"),title);grid.addRow(1,new Label("Description"),desc);
        grid.addRow(2,new Label("Category"),category);grid.addRow(3,new Label("Priority"),priority);
        grid.addRow(4,new Label("Due date"),due);grid.addRow(5,new Label("Reminder"),new HBox(8,remind,remindDate,time));
        d.getDialogPane().setContent(grid);
        d.setResultConverter(button->{
            if(button!=ButtonType.OK)return null;
            try{
                LocalDateTime reminderAt=null;
                if(remind.isSelected()){
                    LocalTime parsed=LocalTime.parse(time.getValue(),DateTimeFormatter.ofPattern("hh:mm a",Locale.ENGLISH));
                    reminderAt=LocalDateTime.of(remindDate.getValue(),parsed);
                }
                return new Task(title.getText(),desc.getText(),category.getValue(),priority.getValue(),due.getValue(),reminderAt);
            }catch(Exception ex){alert(Alert.AlertType.ERROR,"Please enter a task title and valid reminder.");return null;}
        });
        Optional<Task> result=d.showAndWait();result.ifPresent(t->{manager.add(t);save(false);refresh();});
    }

    private void categoryWindow(TaskCategory category){
        Stage w=new Stage();w.initOwner(mainStage);w.setTitle(category==null?"All tasks":label(category)+" tasks");
        VBox list=new VBox(10);list.setPadding(new Insets(18));list.setStyle("-fx-background-color:"+BG+";");
        Label title=new Label(category==null?"All tasks":label(category)+" tasks");title.setStyle("-fx-font-size:22px;-fx-font-weight:bold;");
        Runnable update=()->{list.getChildren().clear();list.getChildren().add(title);
            List<Task> chosen=manager.sorted(category,"");
            if(chosen.isEmpty())list.getChildren().add(new Label("No tasks yet."));
            for(Task t:chosen)list.getChildren().add(taskCard(t));};
        Button add=primary("+ Add task");add.setOnAction(e->{addTask();update.run();});
        list.getChildren().add(add);update.run();
        ScrollPane scroll=new ScrollPane(list);scroll.setFitToWidth(true);w.setScene(new Scene(scroll,800,570));w.show();
    }

    private void calendarWindow(){
        Stage w=new Stage();w.initOwner(mainStage);w.setTitle("Task calendar");
        VBox box=new VBox(12);box.setPadding(new Insets(20));box.setStyle("-fx-background-color:"+BG+";");
        Label title=new Label("Calendar & upcoming tasks");title.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:"+INK+";");
        DatePicker picker=new DatePicker(LocalDate.now());VBox dayList=new VBox(9);
        Runnable update=()->{dayList.getChildren().clear();LocalDate day=picker.getValue();
            dayList.getChildren().add(new Label("Tasks due "+(day==null?"":day.format(DF))));
            List<Task> due=manager.sorted(null,"").stream().filter(t->day!=null&&day.equals(t.getDueDate())).collect(Collectors.toList());
            if(due.isEmpty())dayList.getChildren().add(new Label("No tasks due on this date."));
            for(Task t:due)dayList.getChildren().add(taskCard(t));};
        picker.valueProperty().addListener((o,a,b)->update.run());box.getChildren().addAll(title,new Label("Choose a date:"),picker,dayList);
        update.run();w.setScene(new Scene(box,720,560));w.show();
    }

    private void checkReminders(){
        LocalDateTime now=LocalDateTime.now();
        for(Task t:manager.getTasks()){
            LocalDateTime at=t.getReminderAt();
            if(at!=null&&!at.isAfter(now)&&t.getStatus()!=TaskStatus.COMPLETED&&reminded.add(t.getId())){
                Alert a=new Alert(Alert.AlertType.INFORMATION);a.initOwner(mainStage);a.setTitle("Task reminder");
                a.setHeaderText("⏰ Reminder: "+t.getTitle());
                a.setContentText("Priority: "+t.getPriority()+"\\nDue date: "+(t.getDueDate()==null?"Not set":t.getDueDate().format(DF)));
                a.show();
            }
        }
    }

    private void save(boolean message){
        try{FileHandler.save(manager.getTasks());if(message)alert(Alert.AlertType.INFORMATION,"Tasks saved successfully.");}
        catch(IOException ex){alert(Alert.AlertType.ERROR,"Could not save tasks: "+ex.getMessage());}
    }
    private void alert(Alert.AlertType type,String text){Alert a=new Alert(type);a.initOwner(mainStage);a.setHeaderText(null);a.setContentText(text);a.showAndWait();}
    @Override public void stop(){try{FileHandler.save(manager.getTasks());}catch(IOException ex){System.err.println(ex.getMessage());}}
    public static void main(String[] args){launch(args);}
}
