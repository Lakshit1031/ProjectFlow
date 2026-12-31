package com.hcl.people_service.model;

import jakarta.persistence.*;

@Entity
@Table(name = "account_avatars")
public class AccountAvatar {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Lob
    @Column(
            name = "image_data",
            nullable = false,
            columnDefinition = "MEDIUMBLOB"
    )
    private byte[] imageData;

    public AccountAvatar() {
    }

    public AccountAvatar(User user, byte[] imageData) {
        this.user = user;
        this.imageData = imageData;
    }

    public Long getUserId() {
        return userId;
    }

    public User getUser() {
        return user;
    }

    public byte[] getImageData() {
        return imageData;
    }

    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }
}