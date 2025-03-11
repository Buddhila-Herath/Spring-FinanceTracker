package com.application.stringapp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

// This class represents the Category entity stored in MongoDB
@Data

@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "categories")
public class Category {
    @Id // Marks this field as the primary key
    private String id;
     @Indexed(unique = true)
    private String categoryName; // Name of the category
}
