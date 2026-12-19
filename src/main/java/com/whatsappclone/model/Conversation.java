package com.whatsappclone.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Conversation implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String type;
    private Date dateCreation;
}
