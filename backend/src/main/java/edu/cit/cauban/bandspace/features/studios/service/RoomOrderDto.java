package edu.cit.cauban.bandspace.features.studios.service;

public class RoomOrderDto {
    private Long id;
    private int displayOrder;

    public RoomOrderDto() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
}
