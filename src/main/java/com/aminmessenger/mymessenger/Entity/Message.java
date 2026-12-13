package com.aminmessenger.mymessenger.Entity;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name = "messages")
public class Message {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String content;

    private Date createdAt;

    @Column(name = "read_at")
    private Date readAt;

    @ManyToOne 
    @JoinColumn (name = "conversation_id")
    private Conversation conversation;

    @ManyToOne 
    @JoinColumn (name = "sender_id")
    private User sender;

    public Long getId(){
        return this.id;
    }

    public void setSender(User user){
        this.sender = user;
    }

    public User getSender(){
        return this.sender;
    }

    public void setContent(String text){
        this.content = text;
    }

    public String getContent(){
        return this.content;
    }

    public void setDate(Date date){
        this.createdAt = date;
    }

    public Date getCreatedAt(){
        return this.createdAt;
    }

    public void setReadAt(Date readAt){
        this.readAt = readAt;
    }

    public Date getReadAt(){
        return this.readAt;
    }

    public void setConversation(Conversation conversation){
        this.conversation = conversation;
    }

    public Long getConversationId(){
        return conversation.getId();
    }
    
    public Long getSenderId(){
        return sender.getId();
    }
}
