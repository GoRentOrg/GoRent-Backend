package com.gorent.gorent.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicle_images")
public class VehicleImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "image_id")
    private Long imageId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "image_path", length = 500, nullable = false)
    private String imagePath;

    @Column(name = "thumbnail", nullable = false)
    private Boolean thumbnail;

    public VehicleImage(Vehicle vehicle, String imagePath, Boolean thumbnail) {
        this.vehicle = vehicle;
        this.imagePath = imagePath;
        this.thumbnail = thumbnail;
    }

    public VehicleImage() {
    }

    public Long getImageId() { return imageId; }
    public void setImageId(Long imageId) { this.imageId = imageId; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public Boolean getThumbnail() { return thumbnail; }
    public void setThumbnail(Boolean thumbnail) { this.thumbnail = thumbnail; }
}