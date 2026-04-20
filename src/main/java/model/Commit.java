package model;
import  java.util.Date;
public class Commit {
    private String id;
    private String message;
    private String author;
    private Date date;
    public Commit(String id,String message, String author,Date date){
        this.id=id;
        this.message=message;
        this.author=author;
        this.date=date;
    }
    public String getId() { return id; }
    public String getMessage() { return message; }
    public String getAuthor() { return author; }
    public Date getDate() { return date; }
}
