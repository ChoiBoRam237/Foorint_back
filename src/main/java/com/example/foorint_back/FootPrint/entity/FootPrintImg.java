package com.example.foorint_back.FootPrint.entity;


import com.example.foorint_back.Common.entity.BaseTime;
import com.example.foorint_back.User.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FootPrintImg extends BaseTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_code")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "foot_print_code")
    private FootPrint footPrint;

    @Column(nullable = false)
    private String folderName;

    @Column(nullable = false)
    private String imgUrl;
}
