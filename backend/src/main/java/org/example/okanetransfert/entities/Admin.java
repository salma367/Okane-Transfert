package org.example.okanetransfert.entities;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="admins")
public class Admin extends User {

    private Long adminId;

}
