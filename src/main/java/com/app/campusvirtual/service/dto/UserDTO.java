package com.app.campusvirtual.service.dto;

import com.app.campusvirtual.domain.User;
import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class UserDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String login;

    private String imageUrl;

    public UserDTO() {}

    public UserDTO(User user) {
        this.id = user.getId();
        this.login = user.getLogin();
        this.imageUrl = user.getImageUrl();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        UserDTO userDTO = (UserDTO) o;
        if (userDTO.getId() == null || getId() == null) {
            return false;
        }

        return (
            Objects.equals(getId(), userDTO.getId()) &&
            Objects.equals(getLogin(), userDTO.getLogin()) &&
            Objects.equals(getImageUrl(), userDTO.getImageUrl())
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getLogin(), getImageUrl());
    }

    @Override
    public String toString() {
        return "UserDTO{" + "id='" + id + '\'' + ", login='" + login + '\'' + ", imageUrl='" + imageUrl + '\'' + "}";
    }
}
