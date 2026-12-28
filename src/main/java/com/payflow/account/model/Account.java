package com.payflow.account.model;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Data
@Document("accounts")
public class Account {

    @Id
    private String id;
    private String userId;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal balance;

    private Instant createdAt;
}
