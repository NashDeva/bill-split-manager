package model;

public class Member {
    private int memberId;
    private String name;
    private String phone;
    private int isDeleted;

    public Member() {
    }

    public Member(int memberId, String name, String phone, int isDeleted) {
        this.memberId = memberId;
        this.name = name;
        this.phone = phone;
        this.isDeleted = isDeleted;
    }

    public Member(String name, String phone) {
        this.name = name;
        this.phone = phone;
        this.isDeleted = 0;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return memberId + " | " + name + " | " + phone;
    }
}