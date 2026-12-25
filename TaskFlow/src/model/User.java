package model;

public record User(String username) {

    @Override
    public String toString() {
        return "User: " + username;
    }
}