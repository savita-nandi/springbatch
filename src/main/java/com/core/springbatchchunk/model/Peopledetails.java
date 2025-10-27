package com.core.springbatchchunk.model;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Table(name="peopledetails")
public class Peopledetails {
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Integer id;
    private String firstname;
    private String lastname;
    private String emailid;
    private LocalDate dateofbirth;
    //private LocalDateTime createdatetime;

}
