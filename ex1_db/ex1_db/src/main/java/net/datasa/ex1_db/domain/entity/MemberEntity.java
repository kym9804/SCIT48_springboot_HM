package net.datasa.ex1_db.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name="member")
public class MemberEntity {
    @Id
    @Column(name="id",nullable = false,length = 30)
    private String id;
    @Column(name="pw",nullable = false,length = 30)
    private String pw;
    @Column(name="name",nullable = false,length = 30)
    private String name;
    @Column(name="phone",nullable = false,length = 30)
	private String phone;
}
